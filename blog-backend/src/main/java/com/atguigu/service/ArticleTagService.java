package com.atguigu.service;

import com.atguigu.pojo.vo.TagVo;

import java.util.List;

/**
 * 文章-标签关联Service
 */
public interface ArticleTagService {
    
    /**
     * 根据文章ID查询标签列表
     */
    List<TagVo> getTagsByArticleId(Integer articleId);
    
    /**
     * 保存文章标签关联
     */
    void saveArticleTags(Integer articleId, List<Integer> tagIds);
    
    /**
     * 更新文章标签关联（先删后增）
     */
    void updateArticleTags(Integer articleId, List<Integer> tagIds);
    
    /**
     * 删除文章的所有标签关联
     */
    void deleteByArticleId(Integer articleId);
    
    /**
     * 统计标签使用次数
     */
    Integer countByTagId(Integer tagId);
}
