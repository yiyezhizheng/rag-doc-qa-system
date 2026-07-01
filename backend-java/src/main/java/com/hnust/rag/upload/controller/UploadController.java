package com.hnust.rag.upload.controller;

import com.hnust.rag.common.result.Result;
import com.hnust.rag.user.entity.AiSetting;
import com.hnust.rag.user.entity.User;
import com.hnust.rag.user.service.AiSettingService;
import com.hnust.rag.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @Autowired
    private UserService userService;

    @Autowired
    private AiSettingService aiSettingService;

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        if (file.isEmpty()) {
            return Result.failed("请选择要上传的文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif)$")) {
            return Result.failed("只支持 JPG、PNG、GIF 格式的图片");
        }
        
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.failed("图片大小不能超过 2MB");
        }
        
        try {
            Path uploadPath = Paths.get("./uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = userId + "_" + type + "_" + timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path filePath = uploadPath.resolve(newFilename);
            
            Files.copy(file.getInputStream(), filePath);
            
            String fileUrl = "/uploads/" + newFilename;
            
            if ("user".equals(type)) {
                User user = userService.getById(userId);
                user.setAvatar(fileUrl);
                userService.updateById(user);
            } else if ("ai".equals(type)) {
                AiSetting setting = aiSettingService.getByUserId(userId);
                if (setting.getId() == null) {
                    setting.setUserId(userId);
                }
                setting.setAiAvatar(fileUrl);
                aiSettingService.saveOrUpdate(setting);
            }
            
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            return Result.success(result);
            
        } catch (IOException e) {
            e.printStackTrace();
            return Result.failed("文件上传失败");
        }
    }
}