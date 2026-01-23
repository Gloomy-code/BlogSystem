package com.atguigu.mapper;

import com.atguigu.pojo.UserCommentLike;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户评论点赞记录Mapper
 */
@Mapper
public interface UserCommentLikeMapper extends BaseMapper<UserCommentLike> {
}
