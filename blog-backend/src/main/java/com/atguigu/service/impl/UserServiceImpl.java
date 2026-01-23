package com.atguigu.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.atguigu.mapper.ArticleMapper;
import com.atguigu.mapper.CommentMapper;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.MD5Util;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.atguigu.pojo.User;
import com.atguigu.pojo.Article;
import com.atguigu.pojo.Comment;
import com.atguigu.service.UserService;
import com.atguigu.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtHelper jwtHelper;
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;



    @Override
    public Result login(User user) {

        String username = user.getUsername();
        String failKey = "login:fail:" + username;
        String lockKey = "login:lock:" + username;

        // 1. 检查锁定（直接查Redis，不用前置检查）
        if (stringRedisTemplate.hasKey(lockKey)) {
            return Result.build(null, ResultCodeEnum.ACCOUNT_LOCKED);
        }

        // 2. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User loginUser = userMapper.selectOne(wrapper);

        if (loginUser == null) {
            return Result.build(null, ResultCodeEnum.USERNAME_ERROR);
        }

        // 3. 验证密码
        if (!MD5Util.encrypt(user.getUserPwd()).equals(loginUser.getUserPwd())) {
            // 密码错误：计数器+1
            Long failCount = stringRedisTemplate.opsForValue().increment(failKey);
            if (failCount == 1) {
                stringRedisTemplate.expire(failKey, 15, TimeUnit.MINUTES);
            }

            // 达到3次，锁定
            if (failCount >= 3) {
                stringRedisTemplate.opsForValue().set(lockKey, "LOCKED", 15, TimeUnit.MINUTES);
                stringRedisTemplate.delete(failKey);
                return Result.build(null, ResultCodeEnum.ACCOUNT_LOCKED);
            }

            return Result.build(null, ResultCodeEnum.PASSWORD_ERROR);
        }

        // 4. 登录成功，清计数器
        stringRedisTemplate.delete(failKey);

        // 5. 生成token
        String token = jwtHelper.createToken(Long.valueOf(loginUser.getUid()));
        Map<String,Object> data = new HashMap<>();
        data.put("token", token);
        return Result.ok(data);


    }


    @Override
    //根据token获取用户信息
    public Result getUserInfo(String token) {
        // 判断token是否在有效期
        boolean expiration = jwtHelper.isExpiration(token);//调用jwt工具类的方法,带入token
        if (expiration) {
            // expiration=true 登陆过期
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        // 根据token解析userId
        int userId = jwtHelper.getUserId(token).intValue();//long 转 int
        User user = userMapper.selectById(userId);
        //用户不存在
        if (user == null) {
            return Result.build(null, ResultCodeEnum.USER_NOT_FOUND);
        }
        user.setUserPwd("");

        Map<String, Object> data = new HashMap<>();
        data.put("loginUser", user);
        return Result.ok(data);
    }

    @Override
    public Result checkUserName(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        Long count = userMapper.selectCount(wrapper);
        if (count == 0) {
            return Result.ok(null);
        }
        //数量>0,用户名已存在
        return Result.build(null, ResultCodeEnum.USERNAME_USED);
    }

    @Override
    public Result regist(User user) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, user.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            return Result.build(null, ResultCodeEnum.USERNAME_USED);
        }
        user.setUserPwd(MD5Util.encrypt(user.getUserPwd()));
        // 设置默认头像和昵称
        if (user.getNickName() == null || user.getNickName().isEmpty()) {
            user.setNickName(user.getUsername());
        }
        if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
            user.setAvatar("/default-avatar.png");
        }
        userMapper.insert(user);
        return Result.ok(null);
    }
    
    @Override
    public Result updateUserInfo(User user, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询原用户信息
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            return Result.build(null, ResultCodeEnum.USER_NOT_FOUND);
        }
        
        // 设置用户ID和版本号
        user.setUid(userId);
        user.setVersion(existUser.getVersion());
        // 不允许修改用户名和密码,指定为null
        user.setUsername(null);
        user.setUserPwd(null);
        
        userMapper.updateById(user);
        return Result.ok(null);
    }
    
    @Override
    public Result changePassword(String oldPassword, String newPassword, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.build(null, ResultCodeEnum.USER_NOT_FOUND);
        }
        
        // 验证旧密码是否匹配,匹配后才可更新密码
        if (!MD5Util.encrypt(oldPassword).equals(user.getUserPwd())) {
            return Result.build(null, ResultCodeEnum.OLD_PASSWORD_ERROR);
        }
        
        // 更新密码
        User updateUser = new User();
        updateUser.setUid(userId);
        updateUser.setUserPwd(MD5Util.encrypt(newPassword));
        if (newPassword.equals(oldPassword)) {
            return Result.build(null, ResultCodeEnum.NEW_PASSWORD_ERROR);
        }
        updateUser.setVersion(user.getVersion());

        //执行更新,版本+1
        userMapper.updateById(updateUser);
        
        return Result.ok(null);
    }
    
    @Override
    public Result getUserProfile(Integer uid) {
        // 查询用户基本信息
        User user = userMapper.selectById(uid);
        if (user == null) {
            return Result.build(null, ResultCodeEnum.USER_NOT_FOUND);
        }
        user.setUserPwd("");
        
        // 统计文章数
        LambdaQueryWrapper<Article> articleWrapper = new LambdaQueryWrapper<>();
        articleWrapper.eq(Article::getAuthorId, uid);
        // 只统计已发布的文章Status=1
        articleWrapper.eq(Article::getStatus, 1);
        Long articleCount = articleMapper.selectCount(articleWrapper);
        
        // 统计评论数
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getUserId, uid);
        Long commentCount = commentMapper.selectCount(commentWrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("articleCount", articleCount);
        data.put("commentCount", commentCount);
        
        return Result.ok(data);
    }
    
    @Override
    public Result getUserStatistics(String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 统计文章数
        LambdaQueryWrapper<Article> articleWrapper = new LambdaQueryWrapper<>();
        articleWrapper.eq(Article::getAuthorId, userId);//添加查询条件authorId=userId
        Long articleCount = articleMapper.selectCount(articleWrapper);
        
        // 统计已发布文章数
        LambdaQueryWrapper<Article> publishedWrapper = new LambdaQueryWrapper<>();
        publishedWrapper.eq(Article::getAuthorId, userId);
        publishedWrapper.eq(Article::getStatus, 1);
        Long publishedCount = articleMapper.selectCount(publishedWrapper);
        
        // 统计草稿数
        LambdaQueryWrapper<Article> draftWrapper = new LambdaQueryWrapper<>();
        draftWrapper.eq(Article::getAuthorId, userId);
        draftWrapper.eq(Article::getStatus, 0);
        Long draftCount = articleMapper.selectCount(draftWrapper);
        
        // 统计评论数
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getUserId, userId);
        Long commentCount = commentMapper.selectCount(commentWrapper);
        
        // 统计总浏览量和点赞数
        LambdaQueryWrapper<Article> statsWrapper = new LambdaQueryWrapper<>();
        statsWrapper.eq(Article::getAuthorId, userId);
        statsWrapper.select(Article::getViewCount, Article::getLikeCount);
        //文章列表
        var articles = articleMapper.selectList(statsWrapper);
        //**将文章列表转换成流,将每个文章对象映射成long,不为空取值,并求和
        long totalViews = articles.stream().mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0).sum();
        long totalLikes = articles.stream().mapToLong(a -> a.getLikeCount() != null ? a.getLikeCount() : 0).sum();
        
        Map<String, Object> data = new HashMap<>();
        data.put("articleCount", articleCount);
        data.put("publishedCount", publishedCount);
        data.put("draftCount", draftCount);
        data.put("commentCount", commentCount);
        data.put("totalViews", totalViews);
        data.put("totalLikes", totalLikes);
        
        return Result.ok(data);
    }
}
