package com.atguigu.practice.controller;

import com.atguigu.pojo.User;
import com.atguigu.practice.service.UserPracticeService;
import com.atguigu.utils.JwtHelper;
import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("userPractice")
@CrossOrigin
public class UserPracticeController {
    @Autowired
    private UserPracticeService userPracticeService;

    @Autowired
    private JwtHelper jwtHelper;
    @PostMapping("login")
    public Result login(@RequestBody User user) {
        return UserPracticeService.login(user);
    }

    @PostMapping("checkUserName")
    public Result checkUserName(@RequestBody User user) {
        return UserPracticeService.checkUserName(user);
    }

    @PostMapping("regist")
    public Result regist(@RequestBody User user) {
        return UserPracticeService.regist(user);
    }

    @GetMapping("checkLogin")
    public Result checkLogin(@RequestHeader String token ){
        boolean expiration=jwtHelper.isExpiration(token);
        if(expiration){
            return Result.build(null, ResultCodeEnum.NOTLOGIN);
        }
        return Result.ok(null);
    }

    @GetMapping("getUserInfo")
    public Result getUserInfo(@RequestHeader String token){
        return UserPracticeService.getUserInfo(token);
    }

    @PutMapping("update")
    public Result updateUserInfo(@RequestBody User user,@RequestHeader String token){
        return UserPracticeService.updateUserInfo(user,token);
    }

    @PutMapping("changePassword")
    public Result changePassword(@RequestParam String oldPassword,@RequestParam String newPassword,@RequestHeader String token){
        return UserPracticeService.changePassword(oldPassword,newPassword,token);
    }

    @GetMapping("profile/{uid}")
    public Result getUserInfo(@PathVariable Integer uid){
        return UserPracticeService.getUserProfile(uid);
    }

    @GetMapping("statistics")
    public Result getUserStatistics(@RequestHeader String token){
        return UserPracticeService.getUserStatistics(token);
    }
}
