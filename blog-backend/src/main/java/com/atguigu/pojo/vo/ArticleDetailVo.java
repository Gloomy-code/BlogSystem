package com.atguigu.pojo.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 文章详情VO类
 * 用于返回给前端的文章详细信息(含关联数据)
 */
@Data
public class ArticleDetailVo {
    
    /**
     * 文章ID
     */
    private Integer aid;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 文章摘要
     */
    private String summary;
    
    /**
     * 文章内容
     */
    private String content;
    
    /**
     * 封面图片
     */
    private String coverImage;
    
    /**
     * 分类ID
     */
    private Integer categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 作者ID
     */
    private Integer authorId;
    
    /**
     * 作者昵称
     */
    private String authorName;
    
    /**
     * 作者头像
     */
    private String authorAvatar;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 评论数
     */
    private Integer commentCount;
    
    /**
     * 是否置顶
     */
    private Integer isTop;
    
    /**
     * 发布状态
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新时间
     */
    private Date updateTime;
    
    /**
     * 发布时间
     */
    private Date publishTime;
    
    /**
     * 距离发布时间的小时数
     */
    private Long pastHours;
    
    /**
     * 标签列表
     */
    private List<TagVo> tags;
}
