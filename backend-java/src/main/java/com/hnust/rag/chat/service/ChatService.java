package com.hnust.rag.chat.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnust.rag.ai.service.AiService;
import com.hnust.rag.chat.entity.ChatMessage;
import com.hnust.rag.chat.entity.ChatSession;
import com.hnust.rag.chat.mapper.ChatMessageMapper;
import com.hnust.rag.chat.mapper.ChatSessionMapper;
import com.hnust.rag.common.exception.BusinessException;
import com.hnust.rag.document.entity.Document;
import com.hnust.rag.document.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService extends ServiceImpl<ChatSessionMapper, ChatSession> {
    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AiService aiService;

    // 创建对话会话
    public ChatSession createSession(Long userId, Long docId) {
        Document document = documentService.getById(docId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        if (!document.getUserId().equals(userId)) {
            throw new BusinessException("无权访问他人文档");
        }

        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setDocId(docId);
        session.setSessionName(document.getFilename());
        session.setCreateTime(LocalDateTime.now());

        save(session);
        return session;
    }

    // 获取会话消息列表
    public List<ChatMessage> getSessionMessages(Long userId, Long sessionId) {
        ChatSession session = getById(sessionId);
        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        if (!session.getUserId().equals(userId)) {
            throw new BusinessException("无权访问他人会话");
        }

        return chatMessageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getCreateTime)
        );
    }

    // 发送问题并获取答案
    public ChatMessage sendQuestion(Long userId, Long sessionId, String question) {
        ChatSession session = getById(sessionId);
        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        if (!session.getUserId().equals(userId)) {
            throw new BusinessException("无权访问他人会话");
        }

        // 保存用户问题
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(sessionId);
        userMessage.setRole("user");
        userMessage.setContent(question);
        userMessage.setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(userMessage);

        // 调用AI服务获取答案
        String answer = aiService.chat(session.getDocId(), question);

        // 保存AI回答
        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setSessionId(sessionId);
        aiMessage.setRole("assistant");
        aiMessage.setContent(answer);
        aiMessage.setCreateTime(LocalDateTime.now());
        chatMessageMapper.insert(aiMessage);

        return aiMessage;
    }
}