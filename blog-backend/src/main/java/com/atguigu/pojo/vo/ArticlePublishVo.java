package com.atguigu.pojo.vo;

import com.atguigu.pojo.Article;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 文章发布VO类
 * 用于接收前端发布/更新文章的参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticlePublishVo extends Article {
    
    /**
     * 标签ID列表
     */
    private List<Integer> tagIds;
}
