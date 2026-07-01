package com.hnust.rag.ai.service;

import com.hnust.rag.ai.dto.AiResponse;
import com.hnust.rag.ai.dto.ChatRequest;
import com.hnust.rag.ai.dto.DocumentProcessRequest;
import com.hnust.rag.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiService {
    @Value("${ai.python.url}")
    private String aiBaseUrl;

    private final RestTemplate restTemplate;

    public AiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // 处理文档
    public boolean processDocument(String filePath, Long docId, String filename) {
        DocumentProcessRequest request = new DocumentProcessRequest();
        request.setFile_path(filePath);
        request.setDoc_id(docId);
        request.setFilename(filename);

        try {
            AiResponse response = restTemplate.postForObject(
                    aiBaseUrl + "/process",
                    request,
                    AiResponse.class
            );
            return response != null && response.isSuccess();
        } catch (Exception e) {
            throw new BusinessException("调用AI服务处理文档失败: " + e.getMessage());
        }
    }

    // 问答
    public String chat(Long docId, String question) {
        ChatRequest request = new ChatRequest();
        request.setDoc_id(docId);
        request.setQuestion(question);

        try {
            AiResponse response = restTemplate.postForObject(
                    aiBaseUrl + "/chat",
                    request,
                    AiResponse.class
            );
            if (response != null && response.isSuccess()) {
                return response.getAnswer();
            } else {
                return "抱歉，我遇到了一些问题，请稍后再试";
            }
        } catch (Exception e) {
            return "抱歉，AI服务暂时不可用，请稍后再试";
        }
    }

    // 删除文档向量
    public void deleteDocument(Long docId) {
        // 调用Python服务删除向量
        try {
            restTemplate.delete(aiBaseUrl + "/document/" + docId);
        } catch (Exception e) {
            // 忽略删除失败，不影响主流程
        }
    }
}