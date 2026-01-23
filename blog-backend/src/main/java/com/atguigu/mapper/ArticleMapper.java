package com.atguigu.mapper;

import com.atguigu.pojo.Article;
import com.atguigu.pojo.vo.ArticleDetailVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 文章Mapper接口
 */
public interface ArticleMapper extends BaseMapper<Article> {
    
    /**
     * 分页查询文章列表（含作者、分类信息）
     */
    Page<Map<String, Object>> selectArticleListPage(
            Page<Map<String, Object>> page,
            @Param("categoryId") Integer categoryId,
            @Param("isTop") Integer isTop
    );
    
    /**
     * 查询文章详情（含作者、分类信息）
     */
    ArticleDetailVo selectArticleDetail(@Param("aid") Integer aid);
    
    /**
     * 搜索文章
     */
    Page<Map<String, Object>> searchArticles(
            Page<Map<String, Object>> page,
            @Param("keyword") String keyword
    );
    
    /**
     * 根据标签查询文章
     */
    Page<Map<String, Object>> selectArticlesByTag(
            Page<Map<String, Object>> page,
            @Param("tagId") Integer tagId
    );
    
    /**
     * 统计分类下的文章数量
     */
    Integer countByCategoryId(@Param("categoryId") Integer categoryId);
}
