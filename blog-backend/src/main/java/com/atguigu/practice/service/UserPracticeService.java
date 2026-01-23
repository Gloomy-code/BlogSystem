package com.atguigu.practice.service;

import com.atguigu.pojo.User;
import com.atguigu.utils.Result;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.stereotype.Service;


public interface UserPracticeService extends IService<User> {
     Result login(User user);

     Result checkUserName(User user);

     Result getUserInfo(String token);

     Result regist(User user);

     Result updateUserInfo(User user, String token);

     Result changePassword(String oldPassword, String newPassword, String token);

     Result getUserProfile(Integer uid);

     Result getUserStatistics(String token);



}
