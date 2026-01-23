package com.atguigu.service.impl;

import com.atguigu.mapper.ArticleMapper;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.atguigu.pojo.Category;
import com.atguigu.service.CategoryService;
import com.atguigu.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category>
        implements CategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private JwtHelper jwtHelper;

    @Override
    public Result findAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortOrder);
        List<Category> categoryList = list(wrapper);
        return Result.ok(categoryList);
    }

    @Override
    public Result getCategoryDetail(Integer cid) {
        Category category = categoryMapper.selectById(cid);
        if (category == null) {
            return Result.build(null, ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        
        // 统计该分类下的文章数量
        Integer articleCount = articleMapper.countByCategoryId(cid);
        
        Map<String, Object> data = new HashMap<>();
        data.put("category", category);
        data.put("articleCount", articleCount);
        
        return Result.ok(data);
    }
    
    @Override
    public Result getCategoryStatistics() {
        // 查询所有分类
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortOrder);
        List<Category> categories = list(wrapper);
        
        // 统计每个分类的文章数量
        List<Map<String, Object>> result = new ArrayList<>();
        for (Category category : categories) {
            Map<String, Object> item = new HashMap<>();
            item.put("cid", category.getCid());
            item.put("categoryName", category.getCategoryName());
            item.put("description", category.getDescription());
            Integer articleCount = articleMapper.countByCategoryId(category.getCid());
            item.put("articleCount", articleCount);
            result.add(item);
        }
        
        return Result.ok(result);
    }
    
    @Override
    public Result addCategory(Category category, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 检查分类名是否重复
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getCategoryName, category.getCategoryName());
        Long count = categoryMapper.selectCount(wrapper);
        if (count > 0) {
            return Result.build(null, ResultCodeEnum.CATEGORY_NAME_USED);
        }
        
        categoryMapper.insert(category);
        return Result.ok(null);
    }
    
    @Override
    public Result updateCategory(Category category, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 查询原分类
        Category existCategory = categoryMapper.selectById(category.getCid());
        if (existCategory == null) {
            return Result.build(null, ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        
        // 检查分类名是否重复（排除自己）
        if (category.getCategoryName() != null) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getCategoryName, category.getCategoryName())
                    .ne(Category::getCid, category.getCid());
            Long count = categoryMapper.selectCount(wrapper);
            if (count > 0) {
                return Result.build(null, ResultCodeEnum.CATEGORY_NAME_USED);
            }
        }
        
        category.setVersion(existCategory.getVersion());
        categoryMapper.updateById(category);
        return Result.ok(null);
    }
    
    @Override
    public Result deleteCategory(Integer cid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 查询分类
        Category category = categoryMapper.selectById(cid);
        if (category == null) {
            return Result.build(null, ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        
        // 检查该分类下是否有文章
        Integer articleCount = articleMapper.countByCategoryId(cid);
        if (articleCount > 0) {
            return Result.build(null, ResultCodeEnum.CATEGORY_HAS_ARTICLES);
        }
        
        categoryMapper.deleteById(cid);
        return Result.ok(null);
    }
    
    @Override
    public Result updateSort(Integer cid, Integer sortOrder, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 查询分类
        Category category = categoryMapper.selectById(cid);
        if (category == null) {
            return Result.build(null, ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        
        Category updateCategory = new Category();
        updateCategory.setCid(cid);
        updateCategory.setSortOrder(sortOrder);
        updateCategory.setVersion(category.getVersion());
        categoryMapper.updateById(updateCategory);
        
        return Result.ok(null);
    }
}