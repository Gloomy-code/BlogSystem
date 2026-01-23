package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import lombok.Data;

/**
 * @TableName blog_category
 */
@TableName(value ="blog_category")
@Data
public class Category {
    @TableId(value = "cid", type = IdType.AUTO)
    private Integer cid;

    private String categoryName;

    private String description;

    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer isDeleted;
}