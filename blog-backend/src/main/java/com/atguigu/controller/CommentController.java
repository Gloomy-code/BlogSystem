package com.atguigu.controller;

import com.atguigu.pojo.Comment;
import com.atguigu.service.CommentService;
import com.atguigu.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 * 负责文章评论的增删改查、点赞等功能
 */
@RestController
@RequestMapping("comment")
@CrossOrigin
public class CommentController {

    @Autowired
    private CommentService commentService;

    // ==================== 前台接口 ====================

    /**
     * 查询文章评论列表（分页）
     * GET /comment/list/{articleId}?pageNum=1&pageSize=20
     */
    @GetMapping("list/{articleId}")
    public Result getCommentList(
            @PathVariable Integer articleId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return commentService.getCommentList(articleId, pageNum, pageSize);
    }

    /**
     * 发表评论
     * POST /comment/add
     */
    @PostMapping("add")
    public Result addComment(
            @RequestBody Comment comment,
            @RequestHeader String token
    ) {
        return commentService.addComment(comment, token);
    }

    /**
     * 删除评论（逻辑删除）
     * DELETE /comment/delete/{coid}
     */
    @DeleteMapping("delete/{coid}")
    public Result deleteComment(
            @PathVariable Integer coid,
            @RequestHeader String token
    ) {
        return commentService.deleteComment(coid, token);
    }

    /**
     * 评论点赞（简单累加，无需登录）
     * POST /comment/like/{coid}
     */
    @PostMapping("like/{coid}")
    public Result likeComment(@PathVariable Integer coid) {
        return commentService.likeComment(coid);
    }
    
    /**
     * 评论点赞/取消点赞（需要登录，持久化）
     * POST /comment/toggleLike/{coid}
     */
    @PostMapping("toggleLike/{coid}")
    public Result toggleLikeComment(
            @PathVariable Integer coid,
            @RequestHeader String token
    ) {
        return commentService.toggleLikeComment(coid, token);
    }
    
    /**
     * 检查用户是否已点赞评论
     * GET /comment/checkLike/{coid}
     */
    @GetMapping("checkLike/{coid}")
    public Result checkCommentLikeStatus(
            @PathVariable Integer coid,
            @RequestHeader(required = false) String token
    ) {
        return commentService.checkCommentLikeStatus(coid, token);
    }

    /**
     * 查询我的评论
     * GET /comment/myComments?pageNum=1&pageSize=10
     */
    @GetMapping("myComments")
    public Result getMyComments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader String token
    ) {
        return commentService.getMyComments(pageNum, pageSize, token);
    }

    /**
     * 查询最新评论（侧边栏展示）
     * GET /comment/recent?limit=10
     */
    @GetMapping("recent")
    public Result getRecentComments(@RequestParam(defaultValue = "10") Integer limit) {
        return commentService.getRecentComments(limit);
    }

    // ==================== 后台管理接口（需要管理员权限） ====================

    /**
     * 审核评论
     * PUT /comment/audit/{coid}
     */
    @PutMapping("audit/{coid}")
    public Result auditComment(
            @PathVariable Integer coid,
            @RequestParam Integer status,
            @RequestHeader String token
    ) {
        return commentService.auditComment(coid, status, token);
    }

    /**
     * 管理员删除评论
     * DELETE /comment/adminDelete/{coid}
     */
    @DeleteMapping("adminDelete/{coid}")
    public Result adminDeleteComment(
            @PathVariable Integer coid,
            @RequestHeader String token
    ) {
        return commentService.adminDeleteComment(coid, token);
    }

    /**
     * 查询待审核评论列表
     * GET /comment/pending?pageNum=1&pageSize=20
     */
    @GetMapping("pending")
    public Result getPendingComments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestHeader String token
    ) {
        return commentService.getPendingComments(pageNum, pageSize, token);
    }
}
