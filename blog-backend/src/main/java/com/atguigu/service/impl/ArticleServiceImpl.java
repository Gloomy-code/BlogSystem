package com.atguigu.service.impl;

import com.atguigu.mapper.ArticleTagMapper;
import com.atguigu.mapper.UserLikeMapper;
import com.atguigu.pojo.UserLike;
import com.atguigu.pojo.vo.ArticleDetailVo;
import com.atguigu.pojo.vo.TagVo;
import com.atguigu.service.ArticleTagService;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.atguigu.pojo.Article;
import com.atguigu.service.ArticleService;
import com.atguigu.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文章服务实现类
 */
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article>
        implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private ArticleTagMapper articleTagMapper;
    
    @Autowired
    private ArticleTagService articleTagService;
    
    @Autowired
    private JwtHelper jwtHelper;
    
    @Autowired
    private UserLikeMapper userLikeMapper;

    @Override
    public Result getArticleList(Integer pageNum, Integer pageSize, Integer categoryId, Integer isTop) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        Page<Map<String, Object>> resultPage = articleMapper.selectArticleListPage(page, categoryId, isTop);
        
        // 为每篇文章添加标签信息
        for (Map<String, Object> article : resultPage.getRecords()) {
            Integer aid = (Integer) article.get("aid");
            List<TagVo> tags = articleTagMapper.selectTagsByArticleId(aid);
            article.put("tags", tags);
            // 计算发布时间距离现在的小时数
            Date createTime = (Date) article.get("createTime");
            if (createTime != null) {
                long pastHours = (System.currentTimeMillis() - createTime.getTime()) / (1000 * 60 * 60);
                article.put("pastHours", pastHours);
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        
        return Result.ok(data);
    }

    @Override
    public Result getArticleDetail(Integer aid) {
        // 查询文章详情
        ArticleDetailVo articleDetail = articleMapper.selectArticleDetail(aid);
        if (articleDetail == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        // 查询文章标签
        List<TagVo> tags = articleTagMapper.selectTagsByArticleId(aid);
        articleDetail.setTags(tags);
        
        // 计算发布时间距离现在的小时数
        if (articleDetail.getPublishTime() != null) {
            long pastHours = (System.currentTimeMillis() - articleDetail.getPublishTime().getTime()) / (1000 * 60 * 60);
            articleDetail.setPastHours(pastHours);
        }
        
        // 增加浏览量
        Article article = articleMapper.selectById(aid);
        Article updateArticle = new Article();
        updateArticle.setAid(aid);
        updateArticle.setViewCount(article.getViewCount() + 1);
        updateArticle.setVersion(article.getVersion());
        articleMapper.updateById(updateArticle);
        
        Map<String, Object> data = new HashMap<>();
        data.put("article", articleDetail);
        
        return Result.ok(data);
    }

    //关键词搜索+分页展示+标签补全
    @Override
    public Result searchArticle(String keyword, Integer pageNum, Integer pageSize) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        Page<Map<String, Object>> resultPage = articleMapper.searchArticles(page, keyword);
        
        // 为每篇文章添加标签信息
        //Map<String, Object> article是临时变量,
        //resultPage.getRecords():遍历文章列表,返回的是一个List<Map<String, Object>>的集合
        for (Map<String, Object> article : resultPage.getRecords()) {
            Integer aid = (Integer) article.get("aid");//获取文章id
            List<TagVo> tags = articleTagMapper.selectTagsByArticleId(aid);//查询标签
            article.put("tags", tags);//添加标签到文章
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }

    @Override
    public Result getArticleByTag(Integer tid, Integer pageNum, Integer pageSize) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        Page<Map<String, Object>> resultPage = articleMapper.selectArticlesByTag(page, tid);
        
        // 为每篇文章添加标签信息
        for (Map<String, Object> article : resultPage.getRecords()) {
            Integer aid = (Integer) article.get("aid");
            List<TagVo> tags = articleTagMapper.selectTagsByArticleId(aid);
            article.put("tags", tags);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }

    @Override
    public Result getHotArticles(Integer limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
                .orderByDesc(Article::getViewCount)
                .last("LIMIT " + limit);
        List<Article> articles = articleMapper.selectList(wrapper);
        return Result.ok(articles);
    }

    @Override
    public Result getRecommendArticles(Integer limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
                .orderByDesc(Article::getLikeCount)
                .last("LIMIT " + limit);
        List<Article> articles = articleMapper.selectList(wrapper);
        return Result.ok(articles);
    }

    @Override
    public Result likeArticle(Integer aid) {
        Article article = articleMapper.selectById(aid);
        if (article == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        Article updateArticle = new Article();
        updateArticle.setAid(aid);
        updateArticle.setLikeCount(article.getLikeCount() + 1);
        updateArticle.setVersion(article.getVersion());
        articleMapper.updateById(updateArticle);
        
        return Result.ok(null);
    }

    @Override
    @Transactional
    public Result toggleLike(Integer aid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询文章是否存在
        Article article = articleMapper.selectById(aid);
        if (article == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        // 查询是否已点赞
        LambdaQueryWrapper<UserLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLike::getUserId, userId).eq(UserLike::getArticleId, aid);
        UserLike existLike = userLikeMapper.selectOne(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        
        if (existLike != null) {
            // 已点赞，取消点赞
            userLikeMapper.deleteById(existLike.getId());
            // 减少点赞数
            Article updateArticle = new Article();
            updateArticle.setAid(aid);
            updateArticle.setLikeCount(Math.max(0, article.getLikeCount() - 1));
            updateArticle.setVersion(article.getVersion());
            articleMapper.updateById(updateArticle);
            
            data.put("liked", false);
            data.put("likeCount", Math.max(0, article.getLikeCount() - 1));
        } else {
            // 未点赞，添加点赞
            UserLike userLike = new UserLike();
            userLike.setUserId(userId);
            userLike.setArticleId(aid);
            userLikeMapper.insert(userLike);
            // 增加点赞数
            Article updateArticle = new Article();
            updateArticle.setAid(aid);
            updateArticle.setLikeCount(article.getLikeCount() + 1);
            updateArticle.setVersion(article.getVersion());
            articleMapper.updateById(updateArticle);
            
            data.put("liked", true);
            data.put("likeCount", article.getLikeCount() + 1);
        }
        
        return Result.ok(data);
    }

    @Override
    public Result checkLikeStatus(Integer aid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            Map<String, Object> data = new HashMap<>();
            data.put("liked", false);
            return Result.ok(data);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询是否已点赞
        LambdaQueryWrapper<UserLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLike::getUserId, userId).eq(UserLike::getArticleId, aid);
        Long count = userLikeMapper.selectCount(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("liked", count > 0);
        return Result.ok(data);
    }

    @Override
    @Transactional
    public Result publishArticle(Article article, List<Integer> tagIds, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 设置文章属性
        article.setAuthorId(userId);
        article.setStatus(1); // 已发布
        article.setPublishTime(new Date());
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        
        // 保存文章
        articleMapper.insert(article);
        
        // 保存文章标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            articleTagService.saveArticleTags(article.getAid(), tagIds);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("aid", article.getAid());
        
        return Result.ok(data);
    }

    @Override
    @Transactional
    public Result saveDraft(Article article, List<Integer> tagIds, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 设置文章属性
        article.setAuthorId(userId);
        article.setStatus(0); // 草稿
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        
        // 保存文章
        articleMapper.insert(article);
        
        // 保存文章标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            articleTagService.saveArticleTags(article.getAid(), tagIds);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("aid", article.getAid());
        
        return Result.ok(data);
    }

    @Override
    @Transactional
    public Result updateArticle(Article article, List<Integer> tagIds, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询原文章
        Article existArticle = articleMapper.selectById(article.getAid());
        if (existArticle == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        // 验证是否为作者本人
        if (!existArticle.getAuthorId().equals(userId)) {
            return Result.build(null, ResultCodeEnum.ARTICLE_ACCESS_DENIED);
        }
        
        // 设置版本号
        article.setVersion(existArticle.getVersion());
        
        // 如果从草稿变为发布，设置发布时间
        if (existArticle.getStatus() == 0 && article.getStatus() != null && article.getStatus() == 1) {
            article.setPublishTime(new Date());
        }
        
        // 更新文章
        articleMapper.updateById(article);
        
        // 更新文章标签关联
        if (tagIds != null) {
            articleTagService.updateArticleTags(article.getAid(), tagIds);
        }
        
        return Result.ok(null);
    }

    @Override
    @Transactional
    public Result deleteArticle(Integer aid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询文章
        Article article = articleMapper.selectById(aid);
        if (article == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        // 验证是否为作者本人
        if (!article.getAuthorId().equals(userId)) {
            return Result.build(null, ResultCodeEnum.ARTICLE_ACCESS_DENIED);
        }
        
        // 删除文章（逻辑删除）
        articleMapper.deleteById(aid);
        
        // 删除文章标签关联
        articleTagService.deleteByArticleId(aid);
        
        return Result.ok(null);
    }

    @Override
    public Result getMyArticles(Integer pageNum, Integer pageSize, Integer status, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        Page<Article> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getAuthorId, userId);
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        wrapper.orderByDesc(Article::getCreateTime);
        
        Page<Article> resultPage = articleMapper.selectPage(page, wrapper);
        
        // 为每篇文章添加标签信息
        for (Article article : resultPage.getRecords()) {
            // 可以在这里添加标签信息如果需要
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }

    @Override
    public Result toggleTop(Integer aid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询文章
        Article article = articleMapper.selectById(aid);
        if (article == null) {
            return Result.build(null, ResultCodeEnum.ARTICLE_NOT_FOUND);
        }
        
        // 验证是否为作者本人
        if (!article.getAuthorId().equals(userId)) {
            return Result.build(null, ResultCodeEnum.ARTICLE_ACCESS_DENIED);
        }
        
        // 切换置顶状态
        Article updateArticle = new Article();
        updateArticle.setAid(aid);
        updateArticle.setIsTop(article.getIsTop() == 0 ? 1 : 0);
        updateArticle.setVersion(article.getVersion());
        articleMapper.updateById(updateArticle);
        
        return Result.ok(null);
    }
}
