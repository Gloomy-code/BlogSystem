package com.atguigu.mapper;

import com.atguigu.pojo.Tag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 标签Mapper
 */
public interface TagMapper extends BaseMapper<Tag> {
    
    /**
     * 查询热门标签（按使用次数排序）
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<Map<String, Object>> selectHotTags(@Param("limit") Integer limit);
    
    /**
     * 查询标签云（所有标签及其使用次数）
     * @return 标签云数据
     */
    List<Map<String, Object>> selectTagCloud();
}
