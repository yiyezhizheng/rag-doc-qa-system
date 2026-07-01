package com.hnust.rag.user.controller;

import com.hnust.rag.common.result.Result;
import com.hnust.rag.user.dto.ProfileResponse;
import com.hnust.rag.user.dto.UpdateAiSettingRequest;
import com.hnust.rag.user.dto.UpdateUserRequest;
import com.hnust.rag.user.entity.AiSetting;
import com.hnust.rag.user.entity.User;
import com.hnust.rag.user.service.AiSettingService;
import com.hnust.rag.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AiSettingService aiSettingService;

    @Value("${file.upload-dir:./uploads/}")
    private String uploadDir;

    @GetMapping("/profile")
    public Result<ProfileResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        AiSetting aiSetting = aiSettingService.getByUserId(userId);

        ProfileResponse response = new ProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar() != null ? user.getAvatar() : "https://api.dicebear.com/7.x/avataaars/svg?seed=" + user.getUsername());
        
        response.setAiName(aiSetting.getAiName());
        response.setAiAvatar(aiSetting.getAiAvatar());
        response.setAiDescription(aiSetting.getAiDescription());

        return Result.success(response);
    }

    @PutMapping("/profile")
    public Result<ProfileResponse> updateProfile(HttpServletRequest request, @RequestBody UpdateUserRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);

        if (updateRequest.getUsername() != null && !updateRequest.getUsername().isEmpty()) {
            user.setUsername(updateRequest.getUsername());
        }
        if (updateRequest.getEmail() != null && !updateRequest.getEmail().isEmpty()) {
            user.setEmail(updateRequest.getEmail());
        }
        if (updateRequest.getAvatar() != null) {
            user.setAvatar(updateRequest.getAvatar());
        }

        userService.updateById(user);
        
        AiSetting aiSetting = aiSettingService.getByUserId(userId);
        
        ProfileResponse response = new ProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setAvatar(user.getAvatar() != null ? user.getAvatar() : "https://api.dicebear.com/7.x/avataaars/svg?seed=" + user.getUsername());
        
        response.setAiName(aiSetting.getAiName());
        response.setAiAvatar(aiSetting.getAiAvatar());
        response.setAiDescription(aiSetting.getAiDescription());

        return Result.success(response);
    }

    @PutMapping("/ai-setting")
    public Result<AiSetting> updateAiSetting(HttpServletRequest request, @RequestBody UpdateAiSettingRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        
        AiSetting setting = new AiSetting();
        setting.setUserId(userId);
        setting.setAiName(updateRequest.getAiName());
        setting.setAiAvatar(updateRequest.getAiAvatar());
        setting.setAiDescription(updateRequest.getAiDescription());

        AiSetting saved = aiSettingService.saveOrUpdate(setting);
        return Result.success(saved);
    }

    @GetMapping("/ai-setting")
    public Result<AiSetting> getAiSetting(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        AiSetting setting = aiSettingService.getByUserId(userId);
        return Result.success(setting);
    }

    @PostMapping("/avatar/upload")
    public Result<Map<String, String>> uploadAvatar(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        
        Long userId = (Long) request.getAttribute("userId");
        
        // 验证文件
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
            // 确保上传目录存在
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 生成唯一文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = userId + "_" + type + "_" + timestamp + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path filePath = uploadPath.resolve(newFilename);
            
            // 保存文件
            Files.copy(file.getInputStream(), filePath);
            
            // 构建访问URL
            String fileUrl = "/uploads/" + newFilename;
            
            // 更新数据库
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