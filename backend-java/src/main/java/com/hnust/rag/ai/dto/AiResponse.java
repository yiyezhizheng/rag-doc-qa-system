package com.hnust.rag.ai.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiResponse {
    private boolean success;
    private String message;
    private int chunk_count;
    private String answer;
    private List<SourceDocument> sources;

    @Data
    public static class SourceDocument {
        private String content;
        private float score;
    }
}