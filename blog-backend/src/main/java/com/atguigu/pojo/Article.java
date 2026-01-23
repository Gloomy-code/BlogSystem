package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import lombok.Data;

/**
 * @TableName blog_article
 */
@TableName(value ="blog_article")
@Data
public class Article {
    @TableId(value = "aid", type = IdType.AUTO)
    private Integer aid;

    private String title;

    private String summary;

    private String content;

    private String coverImage;

    private Integer categoryId;

    private Integer authorId;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    private Integer isTop;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    private Date publishTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer isDeleted;
}