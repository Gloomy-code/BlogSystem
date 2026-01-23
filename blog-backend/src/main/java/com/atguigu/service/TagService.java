package com.atguigu.service;

import com.atguigu.pojo.Tag;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 标签服务接口
 */
public interface TagService extends IService<Tag> {
    
    /**
     * 查询所有标签
     */
    Result getAllTags();
    
    /**
     * 查询热门标签
     */
    Result getHotTags(Integer limit);
    
    /**
     * 查询标签详情
     */
    Result getTagDetail(Integer tid);
    
    /**
     * 获取标签云数据
     */
    Result getTagCloud();
    
    /**
     * 添加标签
     */
    Result addTag(Tag tag, String token);
    
    /**
     * 更新标签
     */
    Result updateTag(Tag tag, String token);
    
    /**
     * 删除标签
     */
    Result deleteTag(Integer tid, String token);
    
    /**
     * 批量添加标签
     */
    Result batchAddTags(List<Tag> tags, String token);
}
