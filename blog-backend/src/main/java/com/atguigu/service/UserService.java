package com.atguigu.service;

import com.atguigu.pojo.User;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户服务接口
 */

public interface UserService extends IService<User> {
    
    /**
     * 用户登录
     */
    Result login(User user);

    /**
     * 根据token获取用户信息
     */
    Result getUserInfo(String token);

    /**
     * 检查用户名是否存在
     */
    Result checkUserName(String username);

    /**
     * 用户注册
     */
    Result regist(User user);
    
    /**
     * 更新用户信息
     */
    Result updateUserInfo(User user, String token);
    
    /**
     * 修改密码
     */
    Result changePassword(String oldPassword, String newPassword, String token);
    
    /**
     * 获取用户公开信息（个人主页）
     */
    Result getUserProfile(Integer uid);
    
    /**
     * 获取用户统计信息
     */
    Result getUserStatistics(String token);
}
