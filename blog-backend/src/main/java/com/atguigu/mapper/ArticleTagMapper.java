package com.atguigu.mapper;

import com.atguigu.pojo.ArticleTag;
import com.atguigu.pojo.vo.TagVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章-标签关联Mapper
 */
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {
    
    /**
     * 根据文章ID查询标签列表
     */
    List<TagVo> selectTagsByArticleId(@Param("articleId") Integer articleId);
    
    /**
     * 批量插入文章标签关联
     */
    int batchInsert(@Param("articleId") Integer articleId, @Param("tagIds") List<Integer> tagIds);
    
    /**
     * 根据文章ID删除所有标签关联
     */
    int deleteByArticleId(@Param("articleId") Integer articleId);
    
    /**
     * 统计标签使用次数
     */
    Integer countByTagId(@Param("tagId") Integer tagId);
}
