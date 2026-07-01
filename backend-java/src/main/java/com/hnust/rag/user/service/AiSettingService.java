package com.hnust.rag.user.service;

import com.hnust.rag.user.entity.AiSetting;

import java.util.Optional;

public interface AiSettingService {
    AiSetting getByUserId(Long userId);
    AiSetting saveOrUpdate(AiSetting setting);
    void deleteByUserId(Long userId);
}