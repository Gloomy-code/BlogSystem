package com.atguigu.controller;

import com.atguigu.utils.Result;
import com.atguigu.utils.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("upload")
@CrossOrigin
public class UploadController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    /**
     * 上传头像
     * POST /upload/avatar
     */
    @PostMapping("avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.build(null, ResultCodeEnum.PARAM_ERROR);
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.build(null, ResultCodeEnum.FILE_TYPE_ERROR);
        }

        // 检查文件大小（最大2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.build(null, ResultCodeEnum.FILE_SIZE_ERROR);
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 创建上传目录（使用绝对路径）
            Path uploadDir = Paths.get(uploadPath, "avatars").toAbsolutePath();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 保存文件
            Path destPath = uploadDir.resolve(newFilename);
            file.transferTo(destPath.toFile());

            // 返回文件访问路径
            String fileUrl = "/uploads/avatars/" + newFilename;
            
            Map<String, Object> data = new HashMap<>();
            data.put("url", fileUrl);
            return Result.ok(data);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.build(null, ResultCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 上传文章封面图片
     * POST /upload/cover
     */
    @PostMapping("cover")
    public Result uploadCover(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.build(null, ResultCodeEnum.PARAM_ERROR);
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.build(null, ResultCodeEnum.FILE_TYPE_ERROR);
        }

        // 检查文件大小（最大5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.build(null, ResultCodeEnum.FILE_SIZE_ERROR);
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 创建上传目录（使用绝对路径）
            Path uploadDir = Paths.get(uploadPath, "covers").toAbsolutePath();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 保存文件
            Path destPath = uploadDir.resolve(newFilename);
            file.transferTo(destPath.toFile());

            // 返回文件访问路径
            String fileUrl = "/uploads/covers/" + newFilename;
            
            Map<String, Object> data = new HashMap<>();
            data.put("url", fileUrl);
            return Result.ok(data);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.build(null, ResultCodeEnum.SYSTEM_ERROR);
        }
    }
}
