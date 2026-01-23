package com.atguigu.controller;

import com.atguigu.pojo.Category;
import com.atguigu.service.CategoryService;
import com.atguigu.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 分类控制器
 * 负责博客分类的管理和查询
 */
@RestController
@RequestMapping("category")
@CrossOrigin
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // ==================== 前台接口 ====================

    /**
     * 查询所有分类列表
     * GET /category/list
     */
    @GetMapping("list")
    public Result getAllCategories() {
        return categoryService.findAllCategories();
    }

    /**
     * 查询分类详情（含文章数量）
     * GET /category/detail/{cid}
     */
    @GetMapping("detail/{cid}")
    public Result getCategoryDetail(@PathVariable Integer cid) {
        return categoryService.getCategoryDetail(cid);
    }

    /**
     * 查询分类统计信息
     * GET /category/statistics
     */
    @GetMapping("statistics")
    public Result getCategoryStatistics() {
        return categoryService.getCategoryStatistics();
    }

    // ==================== 后台管理接口（需要管理员权限） ====================

    /**
     * 添加分类
     * POST /category/add
     */
    @PostMapping("add")
    public Result addCategory(
            @RequestBody Category category,
            @RequestHeader String token
    ) {
        return categoryService.addCategory(category, token);
    }

    /**
     * 更新分类
     * PUT /category/update
     */
    @PutMapping("update")
    public Result updateCategory(
            @RequestBody Category category,
            @RequestHeader String token
    ) {
        return categoryService.updateCategory(category, token);
    }

    /**
     * 删除分类（逻辑删除）
     * DELETE /category/delete/{cid}
     */
    @DeleteMapping("delete/{cid}")
    public Result deleteCategory(
            @PathVariable Integer cid,
            @RequestHeader String token
    ) {
        return categoryService.deleteCategory(cid, token);
    }

    /**
     * 调整分类排序
     * PUT /category/sort
     */
    @PutMapping("sort")
    public Result updateSort(
            @RequestParam Integer cid,
            @RequestParam Integer sortOrder,
            @RequestHeader String token
    ) {
        return categoryService.updateSort(cid, sortOrder, token);
    }
}
