package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import lombok.Data;

/**
 * @TableName blog_comment
 */
@TableName(value ="blog_comment")
@Data
public class Comment {
    @TableId(value = "coid", type = IdType.AUTO)
    private Integer coid;

    private Integer articleId;

    private Integer userId;

    private Integer parentId;

    private String content;

    private Integer likeCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer isDeleted;
}