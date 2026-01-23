package com.atguigu.pojo.vo;

import lombok.Data;

/**
 * 文章查询VO类
 * 用于前端传递查询条件
 */
@Data
public class ArticleQueryVo {
    
    /**
     * 搜索关键字 (标题/内容)
     */
    private String keyWords;
    
    /**
     * 分类ID (0表示全部)
     */
    private Integer categoryId = 0;
    
    /**
     * 标签ID (0表示全部)
     */
    private Integer tagId = 0;
    
    /**
     * 发布状态: 0-草稿, 1-已发布, 2-已下架 (null表示全部)
     */
    private Integer status;
    
    /**
     * 作者ID (用于查询自己的文章)
     */
    private Integer authorId;
    
    /**
     * 当前页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
    
    /**
     * 排序方式: create_time, view_count, like_count
     */
    private String orderBy = "create_time";
    
    /**
     * 排序方向: asc, desc
     */
    private String orderDirection = "desc";
}
