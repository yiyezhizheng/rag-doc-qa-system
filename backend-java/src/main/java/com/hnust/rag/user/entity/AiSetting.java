package com.hnust.rag.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_setting")
public class AiSetting {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;           // 用户ID
    private String aiName;         // AI助手名称
    private String aiAvatar;       // AI助手头像URL
    private String aiDescription;  // AI助手描述
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}