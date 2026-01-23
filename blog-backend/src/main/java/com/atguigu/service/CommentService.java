package com.atguigu.service;

import com.atguigu.pojo.Comment;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 评论服务接口
 */
public interface CommentService extends IService<Comment> {
    
    /**
     * 查询文章评论列表
     */
    Result getCommentList(Integer articleId, Integer pageNum, Integer pageSize);
    
    /**
     * 发表评论
     */
    Result addComment(Comment comment, String token);
    
    /**
     * 删除评论
     */
    Result deleteComment(Integer coid, String token);
    
    /**
     * 评论点赞（简单累加，无需登录）
     */
    Result likeComment(Integer coid);
    
    /**
     * 评论点赞/取消点赞（需要登录，持久化）
     */
    Result toggleLikeComment(Integer coid, String token);
    
    /**
     * 检查用户是否已点赞评论
     */
    Result checkCommentLikeStatus(Integer coid, String token);
    
    /**
     * 查询我的评论
     */
    Result getMyComments(Integer pageNum, Integer pageSize, String token);
    
    /**
     * 查询最新评论
     */
    Result getRecentComments(Integer limit);
    
    /**
     * 审核评论
     */
    Result auditComment(Integer coid, Integer status, String token);
    
    /**
     * 管理员删除评论
     */
    Result adminDeleteComment(Integer coid, String token);
    
    /**
     * 查询待审核评论
     */
    Result getPendingComments(Integer pageNum, Integer pageSize, String token);
}
