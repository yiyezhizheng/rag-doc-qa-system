package com.hnust.rag.user.service.impl;

import com.hnust.rag.user.entity.AiSetting;
import com.hnust.rag.user.mapper.AiSettingMapper;
import com.hnust.rag.user.service.AiSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AiSettingServiceImpl implements AiSettingService {

    @Autowired
    private AiSettingMapper aiSettingMapper;

    @Override
    public AiSetting getByUserId(Long userId) {
        return aiSettingMapper.findByUserId(userId).orElseGet(() -> {
            // 返回默认设置
            AiSetting defaultSetting = new AiSetting();
            defaultSetting.setAiName("智能助手");
            defaultSetting.setAiAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=ai");
            defaultSetting.setAiDescription("我是您的智能文档问答助手");
            return defaultSetting;
        });
    }

    @Override
    public AiSetting saveOrUpdate(AiSetting setting) {
        AiSetting existing = aiSettingMapper.findByUserId(setting.getUserId()).orElse(null);
        
        if (existing != null) {
            // 更新现有记录
            existing.setAiName(setting.getAiName());
            existing.setAiAvatar(setting.getAiAvatar());
            existing.setAiDescription(setting.getAiDescription());
            existing.setUpdateTime(LocalDateTime.now());
            aiSettingMapper.updateById(existing);
            return existing;
        } else {
            // 创建新记录
            setting.setCreateTime(LocalDateTime.now());
            setting.setUpdateTime(LocalDateTime.now());
            aiSettingMapper.insert(setting);
            return setting;
        }
    }

    @Override
    public void deleteByUserId(Long userId) {
        aiSettingMapper.deleteByMap(java.util.Map.of("user_id", userId));
    }
}