package com.atguigu.mapper;

import com.atguigu.pojo.Comment;
import com.atguigu.pojo.vo.CommentVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper接口
 */
public interface CommentMapper extends BaseMapper<Comment> {
    
    /**
     * 分页查询一级评论（含用户信息）
     */
    Page<CommentVo> selectCommentListPage(
            Page<CommentVo> page,
            @Param("articleId") Integer articleId
    );
    
    /**
     * 查询子评论
     */
    List<CommentVo> selectRepliesByParentId(@Param("parentId") Integer parentId);
    
    /**
     * 查询我的评论
     */
    Page<CommentVo> selectMyComments(
            Page<CommentVo> page,
            @Param("userId") Integer userId
    );
    
    /**
     * 查询最新评论
     */
    List<CommentVo> selectRecentComments(@Param("limit") Integer limit);
    
    /**
     * 查询待审核评论
     */
    Page<CommentVo> selectPendingComments(Page<CommentVo> page);
}
