package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

/**
 * 用户评论点赞记录实体类
 */
@TableName(value ="blog_user_comment_like")
@Data
public class UserCommentLike {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer commentId;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
