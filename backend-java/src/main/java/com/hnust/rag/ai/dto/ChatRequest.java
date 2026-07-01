package com.hnust.rag.ai.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private Long doc_id;
    private String question;
}