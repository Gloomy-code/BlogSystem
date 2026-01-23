package com.atguigu.pojo.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 评论VO类
 * 用于返回评论信息(含用户信息和子评论)
 */
@Data
public class CommentVo {
    
    /**
     * 评论ID
     */
    private Integer coid;
    
    /**
     * 文章ID
     */
    private Integer articleId;
    
    /**
     * 评论用户ID
     */
    private Integer userId;
    
    /**
     * 用户昵称
     */
    private String userName;
    
    /**
     * 用户头像
     */
    private String userAvatar;
    
    /**
     * 父评论ID
     */
    private Integer parentId;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 评论时间
     */
    private Date createTime;
    
    /**
     * 距离评论时间的小时数
     */
    private Long pastHours;
    
    /**
     * 子评论列表 (回复)
     */
    private List<CommentVo> replies;
}
