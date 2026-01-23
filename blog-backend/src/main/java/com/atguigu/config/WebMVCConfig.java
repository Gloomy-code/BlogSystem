package com.atguigu.config;

import com.atguigu.interceptors.LoginProtectedInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

// 拦截器配置类
@Configuration
public class WebMVCConfig implements WebMvcConfigurer {
    
    @Autowired
    private LoginProtectedInterceptor loginProtectedInterceptor;
    
    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加登录保护拦截器，拦截需要登录的路径
        registry.addInterceptor(loginProtectedInterceptor)
                .addPathPatterns("/user/update", "/user/changePassword", "/user/statistics", "/user/profile/**")
                .addPathPatterns("/article/publish", "/article/draft", "/article/update", "/article/delete/**", "/article/myArticles", "/article/top/**", "/article/toggleLike/**")
                .addPathPatterns("/category/add", "/category/update", "/category/delete/**", "/category/sort")
                .addPathPatterns("/tag/add", "/tag/update", "/tag/delete/**", "/tag/batchAdd")
                .addPathPatterns("/comment/add", "/comment/delete/**", "/comment/audit/**", "/comment/adminDelete/**", "/comment/pending")
                .addPathPatterns("/upload/**")
                .excludePathPatterns("/user/login", "/user/checkUserName", "/user/regist", "/user/checkLogin");
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，使用绝对路径
        String absolutePath = Paths.get(uploadPath).toAbsolutePath().toString().replace("\\", "/");
        if (!absolutePath.endsWith("/")) {
            absolutePath += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath);
    }
}
