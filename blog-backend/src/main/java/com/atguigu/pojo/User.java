package com.atguigu.pojo;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import lombok.Data;

/**
 * @TableName blog_user
 */
@TableName(value ="blog_user")
@Data
public class User {
    @TableId(value = "uid", type = IdType.AUTO)
    private Integer uid;

    private String username;

    private String userPwd;

    private String nickName;

    private String email;

    private String avatar;

    private Integer gender;

    private String introduction;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer isDeleted;
}