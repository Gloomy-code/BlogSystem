package com.atguigu.service.impl;

import com.atguigu.mapper.TagMapper;
import com.atguigu.service.ArticleTagService;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.atguigu.pojo.Tag;
import com.atguigu.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 标签服务实现类
 */
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag>
        implements TagService {

    @Autowired
    private TagMapper tagMapper;
    
    @Autowired
    private ArticleTagService articleTagService;
    
    @Autowired
    private JwtHelper jwtHelper;

    @Override
    public Result getAllTags() {
        List<Tag> tags = list();
        return Result.ok(tags);
    }

    @Override
    public Result getHotTags(Integer limit) {
        // 查询使用次数最多的标签
        List<Map<String, Object>> hotTags = tagMapper.selectHotTags(limit);
        return Result.ok(hotTags);
    }

    @Override
    public Result getTagDetail(Integer tid) {
        Tag tag = tagMapper.selectById(tid);
        if (tag == null) {
            return Result.build(null, ResultCodeEnum.TAG_NOT_FOUND);
        }
        
        // 统计标签使用次数
        Integer articleCount = articleTagService.countByTagId(tid);
        
        Map<String, Object> data = new HashMap<>();
        data.put("tag", tag);
        data.put("articleCount", articleCount);
        
        return Result.ok(data);
    }

    @Override
    public Result getTagCloud() {
        // 查询所有标签及其使用次数
        List<Map<String, Object>> tagCloud = tagMapper.selectTagCloud();
        return Result.ok(tagCloud);
    }

    @Override
    public Result addTag(Tag tag, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 检查标签名是否重复
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getTagName, tag.getTagName());
        Long count = tagMapper.selectCount(wrapper);
        if (count > 0) {
            return Result.build(null, ResultCodeEnum.TAG_NAME_USED);
        }
        
        // 设置默认颜色
        if (tag.getTagColor() == null || tag.getTagColor().isEmpty()) {
            tag.setTagColor("#409EFF");
        }
        
        tagMapper.insert(tag);
        return Result.ok(null);
    }

    @Override
    public Result updateTag(Tag tag, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 查询原标签
        Tag existTag = tagMapper.selectById(tag.getTid());
        if (existTag == null) {
            return Result.build(null, ResultCodeEnum.TAG_NOT_FOUND);
        }
        
        // 检查标签名是否重复（排除自己）
        if (tag.getTagName() != null) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getTagName, tag.getTagName())
                    .ne(Tag::getTid, tag.getTid());
            Long count = tagMapper.selectCount(wrapper);
            if (count > 0) {
                return Result.build(null, ResultCodeEnum.TAG_NAME_USED);
            }
        }
        
        tag.setVersion(existTag.getVersion());
        tagMapper.updateById(tag);
        return Result.ok(null);
    }

    @Override
    public Result deleteTag(Integer tid, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        // 查询标签
        Tag tag = tagMapper.selectById(tid);
        if (tag == null) {
            return Result.build(null, ResultCodeEnum.TAG_NOT_FOUND);
        }
        
        // 检查该标签是否有文章使用
        Integer articleCount = articleTagService.countByTagId(tid);
        if (articleCount > 0) {
            return Result.build(null, ResultCodeEnum.TAG_HAS_ARTICLES);
        }
        
        tagMapper.deleteById(tid);
        return Result.ok(null);
    }

    @Override
    @Transactional
    public Result batchAddTags(List<Tag> tags, String token) {
        // 验证token
        if (jwtHelper.isExpiration(token)) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        
        List<Tag> successTags = new ArrayList<>();
        for (Tag tag : tags) {
            // 检查标签名是否重复
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getTagName, tag.getTagName());
            Long count = tagMapper.selectCount(wrapper);
            if (count == 0) {
                if (tag.getTagColor() == null || tag.getTagColor().isEmpty()) {
                    tag.setTagColor("#409EFF");
                }
                tagMapper.insert(tag);
                successTags.add(tag);
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("successCount", successTags.size());
        data.put("tags", successTags);
        
        return Result.ok(data);
    }
}
