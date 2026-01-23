package com.atguigu.controller;

import com.atguigu.pojo.Tag;
import com.atguigu.service.TagService;
import com.atguigu.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签控制器
 * 负责标签的管理和查询
 */
@RestController
@RequestMapping("tag")
@CrossOrigin
public class TagController {

    @Autowired
    private TagService tagService;

    // ==================== 前台接口 ====================

    /**
     * 查询所有标签列表
     * GET /tag/list
     */
    @GetMapping("list")
    public Result getAllTags() {
        return tagService.getAllTags();
    }

    /**
     * 查询热门标签
     * GET /tag/hot?limit=20
     */
    @GetMapping("hot")
    public Result getHotTags(@RequestParam(defaultValue = "20") Integer limit) {
        return tagService.getHotTags(limit);
    }

    /**
     * 查询标签详情（含文章数量）
     * GET /tag/detail/{tid}
     */
    @GetMapping("detail/{tid}")
    public Result getTagDetail(@PathVariable Integer tid) {
        return tagService.getTagDetail(tid);
    }

    /**
     * 标签云数据
     * GET /tag/cloud
     */
    @GetMapping("cloud")
    public Result getTagCloud() {
        return tagService.getTagCloud();
    }

    // ==================== 后台管理接口（需要管理员权限） ====================

    /**
     * 添加标签
     * POST /tag/add
     */
    @PostMapping("add")
    public Result addTag(
            @RequestBody Tag tag,
            @RequestHeader String token
    ) {
        return tagService.addTag(tag, token);
    }

    /**
     * 更新标签
     * PUT /tag/update
     */
    @PutMapping("update")
    public Result updateTag(
            @RequestBody Tag tag,
            @RequestHeader String token
    ) {
        return tagService.updateTag(tag, token);
    }

    /**
     * 删除标签（逻辑删除）
     * DELETE /tag/delete/{tid}
     */
    @DeleteMapping("delete/{tid}")
    public Result deleteTag(
            @PathVariable Integer tid,
            @RequestHeader String token
    ) {
        return tagService.deleteTag(tid, token);
    }

    /**
     * 批量添加标签
     * POST /tag/batchAdd
     */
    @PostMapping("batchAdd")
    public Result batchAddTags(
            @RequestBody List<Tag> tags,
            @RequestHeader String token
    ) {
        return tagService.batchAddTags(tags, token);
    }
}
