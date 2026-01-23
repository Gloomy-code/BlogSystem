package com.atguigu.controller;

import com.atguigu.pojo.User;
import com.atguigu.service.UserService;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 负责用户认证、注册、个人信息管理等功能
 */
@RestController
@RequestMapping("user")
@CrossOrigin
public class UserController {
    
    @Autowired
    private JwtHelper jwtHelper;
    
    @Autowired
    private UserService userService;

    // ==================== 认证相关 ====================

    /**
     * 用户登录
     * POST /user/login
     */
    @PostMapping("login")
    public Result login(@RequestBody User user) {
        return userService.login(user);
    }

    /**
     * 注册用户名检查
     * POST /user/checkUserName
     */
    @PostMapping("checkUserName")
    public Result checkUserName(String username) {
        return userService.checkUserName(username);
    }

    /**
     * 用户注册
     * POST /user/regist
     */
    @PostMapping("regist")
    public Result regist(@RequestBody User user) {
        return userService.regist(user);
    }

    /**
     * 验证登录状态
     * GET /user/checkLogin
     */
    @GetMapping("checkLogin")
    public Result checkLogin(@RequestHeader String token) {
        boolean expiration = jwtHelper.isExpiration(token);
        if (expiration) {
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        return Result.ok(null);
    }

    // ==================== 用户信息管理 ====================

    /**
     * 根据token获取用户信息
     * GET /user/getUserInfo
     */
    @GetMapping("getUserInfo")
    public Result getUserInfo(@RequestHeader String token) {
        return userService.getUserInfo(token);
    }

    /**
     * 更新用户信息
     * PUT /user/update
     */
    @PutMapping("update")
    public Result updateUserInfo(
            @RequestBody User user,
            @RequestHeader String token
    ) {
        return userService.updateUserInfo(user, token);
    }

    /**
     * 修改密码
     * PUT /user/changePassword
     */
    @PutMapping("changePassword")
    public Result changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestHeader String token
    ) {
        return userService.changePassword(oldPassword, newPassword, token);
    }

    /**
     * 查询用户公开信息（个人主页）
     * GET /user/profile/{uid}
     */
    @GetMapping("profile/{uid}")
    public Result getUserProfile(@PathVariable Integer uid) {
        return userService.getUserProfile(uid);
    }

    /**
     * 获取用户统计信息
     * GET /user/statistics
     */
    @GetMapping("statistics")
    public Result getUserStatistics(@RequestHeader String token) {
        return userService.getUserStatistics(token);
    }
}
