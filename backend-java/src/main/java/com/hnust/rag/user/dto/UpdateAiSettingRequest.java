package com.hnust.rag.user.dto;

import lombok.Data;

@Data
public class UpdateAiSettingRequest {
    private String aiName;
    private String aiAvatar;
    private String aiDescription;
}