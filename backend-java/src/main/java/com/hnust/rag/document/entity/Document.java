package com.hnust.rag.document.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("doc_document")
public class Document {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String filename;
    private Long fileSize;
    private String fileType;
    private String filePath;
    private String status; // processing/processed/failed
    private LocalDateTime createTime;
}