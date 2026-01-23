package com.atguigu.practice.service.impl;

import com.atguigu.mapper.UserMapper;
import com.atguigu.pojo.User;
import com.atguigu.practice.mapper.UserPracticeMapper;
import com.atguigu.practice.service.UserPracticeService;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserPracticeServiceImpl extends ServiceImpl<UserPracticeMapper, User>  implements UserPracticeService {
    @Autowired
    private UserPracticeMapper userPracticeMapper;
    @Autowired
    private JwtHelper jwtHelper;

    @Override
    public Result login(User user) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername,user.getUsername());
        User loginUser = userPracticeMapper.selectOne(queryWrapper);

        return null;
    }

    @Override
    public Result checkUserName(User user) {
        return null;
    }

    @Override
    public Result getUserInfo(String token) {
        return null;
    }

    @Override
    public Result regist(User user) {
        return null;
    }

    @Override
    public Result updateUserInfo(User user, String token) {
        return null;
    }

    @Override
    public Result changePassword(String oldPassword, String newPassword, String token) {
        return null;
    }

    @Override
    public Result getUserProfile(Integer uid) {
        return null;
    }

    @Override
    public Result getUserStatistics(String token) {
        return null;
    }
}
