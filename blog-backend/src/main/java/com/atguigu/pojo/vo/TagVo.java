package com.atguigu.pojo.vo;

import lombok.Data;

/**
 * 标签VO类
 * 用于返回标签信息
 */
@Data
public class TagVo {
    
    /**
     * 标签ID
     */
    private Integer tid;
    
    /**
     * 标签名称
     */
    private String tagName;
    
    /**
     * 标签颜色
     */
    private String tagColor;
}
