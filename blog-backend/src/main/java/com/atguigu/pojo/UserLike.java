package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 用户点赞记录实体类
 */
@TableName(value ="blog_user_like")
@Data
public class UserLike {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer articleId;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
