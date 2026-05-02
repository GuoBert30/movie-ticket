package com.movie.service.impl;

import com.movie.entity.Users;
import com.movie.exception.BusinessException;
import com.movie.mapper.UsersMapper;
import com.movie.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${file.upload.max-size:5242880}")
    private long maxFileSize;

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );

    @Autowired
    private UsersMapper usersMapper;

    @Override
    public String uploadAvatar(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }

        if (file.getSize() > maxFileSize) {
            throw new BusinessException("文件大小不能超过5MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessException("只支持jpg、png、gif、webp格式的图片");
        }

        try {
            byte[] imageBytes = file.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            
            String imageType = contentType.split("/")[1];
            if ("jpeg".equals(imageType)) {
                imageType = "jpg";
            }
            
            String avatarData = "data:" + contentType + ";base64," + base64Image;

            Users user = usersMapper.selectById(userId);
            if (user != null) {
                user.setAvatar(avatarData);
                user.setUpdatedTime(LocalDateTime.now());
                usersMapper.updateById(user);
            }

            return avatarData;
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }
}
