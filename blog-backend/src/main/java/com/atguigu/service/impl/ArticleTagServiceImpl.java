package com.atguigu.service.impl;

import com.atguigu.mapper.ArticleTagMapper;
import com.atguigu.pojo.vo.TagVo;
import com.atguigu.service.ArticleTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文章-标签关联Service实现
 */
@Service
public class ArticleTagServiceImpl implements ArticleTagService {

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Override
    public List<TagVo> getTagsByArticleId(Integer articleId) {
        return articleTagMapper.selectTagsByArticleId(articleId);
    }

    @Override
    @Transactional
    public void saveArticleTags(Integer articleId, List<Integer> tagIds) {
        if (tagIds != null && !tagIds.isEmpty()) {
            articleTagMapper.batchInsert(articleId, tagIds);
        }
    }

    @Override
    @Transactional
    public void updateArticleTags(Integer articleId, List<Integer> tagIds) {
        // 先删除原有关联
        articleTagMapper.deleteByArticleId(articleId);
        // 再新增新的关联
        if (tagIds != null && !tagIds.isEmpty()) {
            articleTagMapper.batchInsert(articleId, tagIds);
        }
    }

    @Override
    @Transactional
    public void deleteByArticleId(Integer articleId) {
        articleTagMapper.deleteByArticleId(articleId);
    }

    @Override
    public Integer countByTagId(Integer tagId) {
        return articleTagMapper.countByTagId(tagId);
    }
}
