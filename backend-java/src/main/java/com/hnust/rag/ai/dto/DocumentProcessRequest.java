package com.hnust.rag.ai.dto;

import lombok.Data;

@Data
public class DocumentProcessRequest {
    private String file_path;
    private Long doc_id;
    private String filename;
}