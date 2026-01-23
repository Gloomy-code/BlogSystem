package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 文章-标签关联实体类
 * @TableName blog_article_tag
 */
@Data
@TableName("blog_article_tag")
public class ArticleTag {
    
    /**
     * 关联ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 文章ID
     */
    private Integer articleId;
    
    /**
     * 标签ID
     */
    private Integer tagId;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
