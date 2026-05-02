package com.movie.controller;

import com.movie.common.Result;
import com.movie.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "文件上传", description = "文件上传相关接口")
@RestController
@RequestMapping("/v1/upload")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传头像", description = "上传用户头像图片")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Map<String, Object> principal = (Map<String, Object>) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String role = (String) principal.get("role");
        
        if ("ADMIN".equals(role)) {
            return Result.error("请使用用户账号登录");
        }
        
        Object userIdObj = principal.get("userId");
        Long userId = null;
        if (userIdObj instanceof Integer) {
            userId = ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            userId = (Long) userIdObj;
        }
        
        if (userId == null) {
            return Result.error("用户信息错误");
        }
        
        String avatarUrl = fileUploadService.uploadAvatar(file, userId);
        Map<String, String> result = new HashMap<>();
        result.put("url", avatarUrl);
        return Result.success(result);
    }
}
