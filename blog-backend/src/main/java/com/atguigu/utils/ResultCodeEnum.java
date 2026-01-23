package com.atguigu.utils;

/**
 * 统一返回结果状态信息类
 * 提供枚举的类
 */
public enum ResultCodeEnum {

    SUCCESS(200, "success"),
    
    // 用户相关错误码 5xx
    USERNAME_ERROR(501, "usernameError"),
    PASSWORD_ERROR(503, "passwordError"),
    NOTLOGIN(504, "notLogin"),
    USERNAME_USED(505, "userNameUsed"),
    OLD_PASSWORD_ERROR(506, "oldPasswordError"),
    USER_NOT_FOUND(507, "userNotFound"),
    NEW_PASSWORD_ERROR(508, "newPasswordError"),

    ACCOUNT_LOCKED(509, "accountLocked,try again in 15 minutes"),

    // 文章相关错误码 6xx
    ARTICLE_NOT_FOUND(601, "articleNotFound"),
    ARTICLE_ACCESS_DENIED(602, "articleAccessDenied"),
    
    // 分类相关错误码 7xx
    CATEGORY_NOT_FOUND(701, "categoryNotFound"),
    CATEGORY_NAME_USED(702, "categoryNameUsed"),
    CATEGORY_HAS_ARTICLES(703, "categoryHasArticles"),
    
    // 标签相关错误码 8xx
    TAG_NOT_FOUND(801, "tagNotFound"),
    TAG_NAME_USED(802, "tagNameUsed"),
    TAG_HAS_ARTICLES(803, "tagHasArticles"),
    
    // 评论相关错误码 9xx
    COMMENT_NOT_FOUND(901, "commentNotFound"),
    COMMENT_ACCESS_DENIED(902, "commentAccessDenied"),
    
    // 通用错误码
    PARAM_ERROR(400, "paramError"),
    SYSTEM_ERROR(401, "systemError"),
    
    // 文件上传错误码 10xx
    FILE_TYPE_ERROR(1001, "fileTypeError"),
    FILE_SIZE_ERROR(1002, "fileSizeError");


    private Integer code;
    private String message;
    
    private ResultCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
