package com.atguigu.controller;

import com.atguigu.pojo.vo.ArticlePublishVo;
import com.atguigu.service.ArticleService;
import com.atguigu.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 文章控制器
 * 负责文章的增删改查、分页、搜索等功能
 */
@RestController
@RequestMapping("article")
@CrossOrigin
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    // ==================== 前台接口 ====================

    /**
     * 分页查询文章列表（首页）
     * GET /article/list?pageNum=1&pageSize=10&categoryId=1&isTop=1
     */
    @GetMapping("list")
    public Result getArticleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer isTop
    ) {
        return articleService.getArticleList(pageNum, pageSize, categoryId, isTop);
    }

    /**
     * 查询文章详情
     * GET /article/detail/{aid}
     */
    @GetMapping("detail/{aid}")
    public Result getArticleDetail(@PathVariable Integer aid) {
        return articleService.getArticleDetail(aid);
    }

    /**
     * 搜索文章
     * GET /article/search?keyword=Spring&pageNum=1&pageSize=10
     */
    @GetMapping("search")
    public Result searchArticle(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return articleService.searchArticle(keyword, pageNum, pageSize);
    }

    /**
     * 根据标签查询文章
     * GET /article/tag/{tid}?pageNum=1&pageSize=10
     */
    @GetMapping("tag/{tid}")
    public Result getArticleByTag(
            @PathVariable Integer tid,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return articleService.getArticleByTag(tid, pageNum, pageSize);
    }

    /**
     * 查询热门文章（按浏览量排序）
     * GET /article/hot?limit=10
     */
    @GetMapping("hot")
    public Result getHotArticles(@RequestParam(defaultValue = "10") Integer limit) {
        return articleService.getHotArticles(limit);
    }

    /**
     * 查询推荐文章（按点赞数）
     * GET /article/recommend?limit=5
     */
    @GetMapping("recommend")
    public Result getRecommendArticles(@RequestParam(defaultValue = "5") Integer limit) {
        return articleService.getRecommendArticles(limit);
    }

    /**
     * 文章点赞（未登录）
     * POST /article/like/{aid}
     */
    @PostMapping("like/{aid}")
    public Result likeArticle(@PathVariable Integer aid) {
        return articleService.likeArticle(aid);
    }
    
    /**
     * 文章点赞/取消点赞（需要登录，持久化）
     * POST /article/toggleLike/{aid}
     */
    @PostMapping("toggleLike/{aid}")
    public Result toggleLike(@PathVariable Integer aid, @RequestHeader String token) {
        return articleService.toggleLike(aid, token);
    }
    
    /**
     * 检查用户是否已点赞
     * GET /article/checkLike/{aid}
     */
    @GetMapping("checkLike/{aid}")
    public Result checkLikeStatus(@PathVariable Integer aid, @RequestHeader(required = false) String token) {
        return articleService.checkLikeStatus(aid, token);
    }

    // ==================== 后台管理接口（需要登录） ====================

    /**
     * 发布文章
     * POST /article/publish
     * 请求体: {title, summary, content, coverImage, categoryId, tagIds: [1,2]}
     */
    @PostMapping("publish")
    public Result publishArticle(
            @RequestBody ArticlePublishVo articleVo,
            @RequestHeader String token
    ) {
        return articleService.publishArticle(articleVo, articleVo.getTagIds(), token);
    }

    /**
     * 保存草稿
     * POST /article/draft
     */
    @PostMapping("draft")
    public Result saveDraft(
            @RequestBody ArticlePublishVo articleVo,
            @RequestHeader String token
    ) {
        return articleService.saveDraft(articleVo, articleVo.getTagIds(), token);
    }

    /**
     * 更新文章
     * PUT /article/update
     */
    @PutMapping("update")
    public Result updateArticle(
            @RequestBody ArticlePublishVo articleVo,
            @RequestHeader String token
    ) {
        return articleService.updateArticle(articleVo, articleVo.getTagIds(), token);
    }

    /**
     * 删除文章（逻辑删除）
     * DELETE /article/delete/{aid}
     */
    @DeleteMapping("delete/{aid}")
    public Result deleteArticle(
            @PathVariable Integer aid,
            @RequestHeader String token
    ) {
        return articleService.deleteArticle(aid, token);
    }

    /**
     * 查询我的文章列表
     * GET /article/myArticles?pageNum=1&pageSize=10&status=1
     */
    @GetMapping("myArticles")
    public Result getMyArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestHeader String token
    ) {
        return articleService.getMyArticles(pageNum, pageSize, status, token);
    }

    /**
     * 文章置顶/取消置顶
     * PUT /article/top/{aid}
     */
    @PutMapping("top/{aid}")
    public Result toggleTop(
            @PathVariable Integer aid,
            @RequestHeader String token
    ) {
        return articleService.toggleTop(aid, token);
    }
}
