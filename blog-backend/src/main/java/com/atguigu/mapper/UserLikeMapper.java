package com.atguigu.mapper;

import com.atguigu.pojo.UserLike;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户点赞记录Mapper
 */
@Mapper
public interface UserLikeMapper extends BaseMapper<UserLike> {
}
