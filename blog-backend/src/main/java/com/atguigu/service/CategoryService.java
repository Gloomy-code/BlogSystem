package com.atguigu.service;

import com.atguigu.pojo.Category;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 分类服务接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 查询所有分类
     */
    Result findAllCategories();

    /**
     * 查询分类详情
     */
    Result getCategoryDetail(Integer cid);
    
    /**
     * 查询分类统计信息
     */
    Result getCategoryStatistics();
    
    /**
     * 添加分类
     */
    Result addCategory(Category category, String token);
    
    /**
     * 更新分类
     */
    Result updateCategory(Category category, String token);
    
    /**
     * 删除分类
     */
    Result deleteCategory(Integer cid, String token);
    
    /**
     * 更新分类排序
     */
    Result updateSort(Integer cid, Integer sortOrder, String token);
}
