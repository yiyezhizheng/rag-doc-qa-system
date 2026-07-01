package com.hnust.rag.document.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnust.rag.ai.service.AiService;
import com.hnust.rag.common.exception.BusinessException;
import com.hnust.rag.common.utils.FileUtils;
import com.hnust.rag.document.entity.Document;
import com.hnust.rag.document.mapper.DocumentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentService extends ServiceImpl<DocumentMapper, Document> {
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private AiService aiService;

    // 获取用户文档列表
    public List<Document> getUserDocuments(Long userId) {
        return lambdaQuery()
                .eq(Document::getUserId, userId)
                .orderByDesc(Document::getCreateTime)
                .list();
    }

    // 上传文档
    public Document uploadDocument(Long userId, MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String fileType = FileUtils.getFileExtension(originalFilename);

        // 保存文件到本地
        String filePath = FileUtils.saveFile(file, uploadDir);

        // 保存文档记录
        Document document = new Document();
        document.setUserId(userId);
        document.setFilename(originalFilename);
        document.setFileSize(file.getSize());
        document.setFileType(fileType);
        document.setFilePath(filePath);
        document.setStatus("processing");
        document.setCreateTime(LocalDateTime.now());

        save(document);

        // 异步调用Python服务处理文档
        new Thread(() -> {
            try {
                boolean success = aiService.processDocument(filePath, document.getId(), originalFilename);
                if (success) {
                    // 更新状态为已处理
                    lambdaUpdate()
                            .set(Document::getStatus, "processed")
                            .eq(Document::getId, document.getId())
                            .update();
                } else {
                    lambdaUpdate()
                            .set(Document::getStatus, "failed")
                            .eq(Document::getId, document.getId())
                            .update();
                }
            } catch (Exception e) {
                lambdaUpdate()
                        .set(Document::getStatus, "failed")
                        .eq(Document::getId, document.getId())
                        .update();
            }
        }).start();

        return document;
    }

    // 删除文档
    public void deleteDocument(Long userId, Long docId) {
        Document document = getById(docId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        if (!document.getUserId().equals(userId)) {
            throw new BusinessException("无权删除他人文档");
        }

        // 删除本地文件
        FileUtils.deleteFile(document.getFilePath());

        // 删除数据库记录
        removeById(docId);

        // 删除向量数据库中的向量
        aiService.deleteDocument(docId);
    }
}