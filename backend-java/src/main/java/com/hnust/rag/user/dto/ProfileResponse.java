package com.hnust.rag.user.dto;

import lombok.Data;

@Data
public class ProfileResponse {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    
    // AI设置
    private String aiName;
    private String aiAvatar;
    private String aiDescription;
}