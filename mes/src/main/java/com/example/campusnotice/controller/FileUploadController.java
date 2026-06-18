package com.example.campusnotice.controller;

import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.entity.User;
import com.example.campusnotice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("${api.prefix}/upload")
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    @Value("${upload.path}")
    private String uploadPath;

    @Autowired
    private UserService userService;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp");
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(ErrorCode.BAD_REQUEST, "请选择文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error(ErrorCode.FILE_TOO_LARGE);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return Result.error(ErrorCode.BAD_REQUEST, "仅支持 JPG、PNG、GIF、BMP 格式的图片");
        }

        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String newFileName = UUID.randomUUID().toString() + "." + extension;
        File dest = new File(dir, newFileName);

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error(ErrorCode.FILE_UPLOAD_ERROR);
        }

        String url = "/uploads/" + newFileName;
        return Result.success(url);
    }


    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error(ErrorCode.BAD_REQUEST, "请选择文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error(ErrorCode.FILE_TOO_LARGE);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return Result.error(ErrorCode.BAD_REQUEST, "仅支持 JPG、PNG、GIF、BMP 格式的图片");
        }

        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String newFileName = UUID.randomUUID().toString() + "." + extension;
        File dest = new File(dir, newFileName);

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error(ErrorCode.FILE_UPLOAD_ERROR);
        }

        String url = "/uploads/" + newFileName;
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId != null) {
            User user = new User();
            user.setId(userId);
            user.setAvatar(url);
            userService.updateUser(user);
            try {
                if (redisTemplate != null) {
                    redisTemplate.delete("admin:user:list");
                }
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
        }

        return Result.success(url);
    }
}
