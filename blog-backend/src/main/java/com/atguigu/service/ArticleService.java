package com.atguigu.service;

import com.atguigu.pojo.Article;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 文章服务接口
 */
public interface ArticleService extends IService<Article> {
    
    /**
     * 分页查询文章列表
     */
    Result getArticleList(Integer pageNum, Integer pageSize, Integer categoryId, Integer isTop);
    
    /**
     * 查询文章详情
     */
    Result getArticleDetail(Integer aid);
    
    /**
     * 搜索文章
     */
    Result searchArticle(String keyword, Integer pageNum, Integer pageSize);
    
    /**
     * 根据标签查询文章
     */
    Result getArticleByTag(Integer tid, Integer pageNum, Integer pageSize);
    
    /**
     * 查询热门文章
     */
    Result getHotArticles(Integer limit);
    
    /**
     * 查询推荐文章
     */
    Result getRecommendArticles(Integer limit);
    
    /**
     * 文章点赞
     */
    Result likeArticle(Integer aid);
    
    /**
     * 文章点赞/取消点赞（需要登录）
     */
    Result toggleLike(Integer aid, String token);
    
    /**
     * 检查用户是否已点赞
     */
    Result checkLikeStatus(Integer aid, String token);
    
    /**
     * 发布文章
     */
    Result publishArticle(Article article, List<Integer> tagIds, String token);
    
    /**
     * 保存草稿
     */
    Result saveDraft(Article article, List<Integer> tagIds, String token);
    
    /**
     * 更新文章
     */
    Result updateArticle(Article article, List<Integer> tagIds, String token);
    
    /**
     * 删除文章
     */
    Result deleteArticle(Integer aid, String token);
    
    /**
     * 查询我的文章
     */
    Result getMyArticles(Integer pageNum, Integer pageSize, Integer status, String token);
    
    /**
     * 切换文章置顶状态
     */
    Result toggleTop(Integer aid, String token);
}
