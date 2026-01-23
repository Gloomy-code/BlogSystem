package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import lombok.Data;

/**
 * @TableName blog_tag
 */
@TableName(value ="blog_tag")
@Data
public class Tag {
    @TableId(value = "tid", type = IdType.AUTO)
    private Integer tid;

    private String tagName;

    private String tagColor;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer isDeleted;
}