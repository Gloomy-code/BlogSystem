package com.atguigu.service.impl;

import com.atguigu.mapper.ArticleMapper;
import com.atguigu.mapper.UserCommentLikeMapper;
import com.atguigu.pojo.Article;
import com.atguigu.pojo.UserCommentLike;
import com.atguigu.pojo.vo.CommentVo;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.atguigu.pojo.Comment;
import com.atguigu.service.CommentService;
import com.atguigu.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论服务实现类
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>
        implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private UserCommentLikeMapper userCommentLikeMapper;
    
    @Autowired
    private JwtHelper jwtHelper;

    @Override
    public Result getCommentList(Integer articleId, Integer pageNum, Integer pageSize) {
        // 查询一级评论（分页）
        Page<CommentVo> page = new Page<>(pageNum, pageSize);
        Page<CommentVo> resultPage = commentMapper.selectCommentListPage(page, articleId);
        
        // 为每个一级评论查询子评论
        for (CommentVo commentVo : resultPage.getRecords()) {
            List<CommentVo> replies = commentMapper.selectRepliesByParentId(commentVo.getCoid());
            commentVo.setReplies(replies);
            // 计算过去的小时数
            if (commentVo.getCreateTime() != null) {
                long pastHours = (System.currentTimeMillis() - commentVo.getCreateTime().getTime()) / (1000 * 60 * 60);
                commentVo.setPastHours(pastHours);
            }
            // 为子评论计算时间
            if (replies != null) {
                for (CommentVo reply : replies) {
                    if (reply.getCreateTime() != null) {
                        long pastHours = (System.currentTimeMillis() - reply.getCreateTime().getTime()) / (1000 * 60 * 60);
                        reply.setPastHours(pastHours);
                    }
                }
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }

    @Override
    @Transactional
    public Result addComment(Comment comment, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 设置评论属性
        comment.setUserId(userId);
        comment.setLikeCount(0);
        comment.setStatus(1); // 默认审核通过
        if (comment.getParentId() == null) {
            comment.setParentId(0);
        }
        
        // 保存评论
        commentMapper.insert(comment);
        
        // 更新文章评论数
        Article article = articleMapper.selectById(comment.getArticleId());
        if (article != null) {
            Article updateArticle = new Article();
            updateArticle.setAid(article.getAid());
            updateArticle.setCommentCount(article.getCommentCount() + 1);
            updateArticle.setVersion(article.getVersion());
            articleMapper.updateById(updateArticle);
        }
        
        return Result.ok(null);
    }

    @Override
    @Transactional
    public Result deleteComment(Integer coid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询评论
        Comment comment = commentMapper.selectById(coid);
        if (comment == null) {
            return Result.build(null, ResultCodeEnum.COMMENT_NOT_FOUND);
        }
        
        // 验证是否为评论作者
        if (!comment.getUserId().equals(userId)) {
            return Result.build(null, ResultCodeEnum.COMMENT_ACCESS_DENIED);
        }
        
        // 删除评论
        commentMapper.deleteById(coid);
        
        // 更新文章评论数
        Article article = articleMapper.selectById(comment.getArticleId());
        if (article != null && article.getCommentCount() > 0) {
            Article updateArticle = new Article();
            updateArticle.setAid(article.getAid());
            updateArticle.setCommentCount(article.getCommentCount() - 1);
            updateArticle.setVersion(article.getVersion());
            articleMapper.updateById(updateArticle);
        }
        
        return Result.ok(null);
    }

    @Override
    public Result likeComment(Integer coid) {
        Comment comment = commentMapper.selectById(coid);
        if (comment == null) {
            return Result.build(null, ResultCodeEnum.COMMENT_NOT_FOUND);
        }
        
        Comment updateComment = new Comment();
        updateComment.setCoid(coid);
        updateComment.setLikeCount(comment.getLikeCount() + 1);
        updateComment.setVersion(comment.getVersion());
        commentMapper.updateById(updateComment);
        
        return Result.ok(null);
    }
    
    @Override
    @Transactional
    public Result toggleLikeComment(Integer coid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询评论是否存在
        Comment comment = commentMapper.selectById(coid);
        if (comment == null) {
            return Result.build(null, ResultCodeEnum.COMMENT_NOT_FOUND);
        }
        
        // 查询是否已点赞
        LambdaQueryWrapper<UserCommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCommentLike::getUserId, userId).eq(UserCommentLike::getCommentId, coid);
        UserCommentLike existLike = userCommentLikeMapper.selectOne(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        
        if (existLike != null) {
            // 已点赞，取消点赞
            userCommentLikeMapper.deleteById(existLike.getId());
            // 减少点赞数
            Comment updateComment = new Comment();
            updateComment.setCoid(coid);
            updateComment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            updateComment.setVersion(comment.getVersion());
            commentMapper.updateById(updateComment);
            
            data.put("liked", false);
            data.put("likeCount", Math.max(0, comment.getLikeCount() - 1));
        } else {
            // 未点赞，添加点赞
            UserCommentLike userCommentLike = new UserCommentLike();
            userCommentLike.setUserId(userId);
            userCommentLike.setCommentId(coid);
            userCommentLikeMapper.insert(userCommentLike);
            // 增加点赞数
            Comment updateComment = new Comment();
            updateComment.setCoid(coid);
            updateComment.setLikeCount(comment.getLikeCount() + 1);
            updateComment.setVersion(comment.getVersion());
            commentMapper.updateById(updateComment);
            
            data.put("liked", true);
            data.put("likeCount", comment.getLikeCount() + 1);
        }
        
        return Result.ok(data);
    }
    
    @Override
    public Result checkCommentLikeStatus(Integer coid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            Map<String, Object> data = new HashMap<>();
            data.put("liked", false);
            return Result.ok(data);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        // 查询是否已点赞
        LambdaQueryWrapper<UserCommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCommentLike::getUserId, userId).eq(UserCommentLike::getCommentId, coid);
        Long count = userCommentLikeMapper.selectCount(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("liked", count > 0);
        return Result.ok(data);
    }

    @Override
    public Result getMyComments(Integer pageNum, Integer pageSize, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        int userId = jwtHelper.getUserId(token).intValue();
        
        Page<CommentVo> page = new Page<>(pageNum, pageSize);
        Page<CommentVo> resultPage = commentMapper.selectMyComments(page, userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }

    @Override
    public Result getRecentComments(Integer limit) {
        List<CommentVo> recentComments = commentMapper.selectRecentComments(limit);
        return Result.ok(recentComments);
    }

    @Override
    public Result auditComment(Integer coid, Integer status, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        Comment comment = commentMapper.selectById(coid);
        if (comment == null) {
            return Result.build(null, ResultCodeEnum.COMMENT_NOT_FOUND);
        }
        
        Comment updateComment = new Comment();
        updateComment.setCoid(coid);
        updateComment.setStatus(status);
        updateComment.setVersion(comment.getVersion());
        commentMapper.updateById(updateComment);
        
        return Result.ok(null);
    }

    @Override
    @Transactional
    public Result adminDeleteComment(Integer coid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        Comment comment = commentMapper.selectById(coid);
        if (comment == null) {
            return Result.build(null, ResultCodeEnum.COMMENT_NOT_FOUND);
        }
        
        // 删除评论
        commentMapper.deleteById(coid);
        
        // 更新文章评论数
        Article article = articleMapper.selectById(comment.getArticleId());
        if (article != null && article.getCommentCount() > 0) {
            Article updateArticle = new Article();
            updateArticle.setAid(article.getAid());
            updateArticle.setCommentCount(article.getCommentCount() - 1);
            updateArticle.setVersion(article.getVersion());
            articleMapper.updateById(updateArticle);
        }
        
        return Result.ok(null);
    }

    @Override
    public Result getPendingComments(Integer pageNum, Integer pageSize, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        Page<CommentVo> page = new Page<>(pageNum, pageSize);
        Page<CommentVo> resultPage = commentMapper.selectPendingComments(page);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", resultPage.getRecords());
        data.put("total", resultPage.getTotal());
        
        return Result.ok(data);
    }
}
