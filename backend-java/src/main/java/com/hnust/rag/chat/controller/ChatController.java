package com.hnust.rag.chat.controller;

import com.hnust.rag.chat.entity.ChatMessage;
import com.hnust.rag.chat.entity.ChatSession;
import com.hnust.rag.chat.service.ChatService;
import com.hnust.rag.common.result.Result;
import com.hnust.rag.document.entity.Document;
import com.hnust.rag.document.service.DocumentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {
    @Autowired
    private ChatService chatService;

    @Autowired
    private DocumentService documentService;

    // 创建对话会话
    @PostMapping("/session")
    public Result<Map<String, Object>> createSession(
            @RequestBody CreateSessionRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        ChatSession session = chatService.createSession(userId, request.getDocId());
        Document document = documentService.getById(request.getDocId());

        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId());
        data.put("document", document);

        return Result.success(data);
    }

    // 获取会话消息
    @GetMapping("/session/{id}/messages")
    public Result<List<ChatMessage>> getSessionMessages(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        List<ChatMessage> messages = chatService.getSessionMessages(userId, id);
        return Result.success(messages);
    }

    // 发送问题
    @PostMapping("/ask")
    public Result<Map<String, Object>> askQuestion(
            @RequestBody AskRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        ChatMessage aiMessage = chatService.sendQuestion(userId, request.getSessionId(), request.getQuestion());

        Map<String, Object> data = new HashMap<>();
        data.put("answer", aiMessage.getContent());

        return Result.success(data);
    }

    @Data
    public static class CreateSessionRequest {
        private Long docId;
    }

    @Data
    public static class AskRequest {
        private Long sessionId;
        private String question;
    }
}