package com.hnust.rag.document.controller;

import com.hnust.rag.common.result.Result;
import com.hnust.rag.document.entity.Document;
import com.hnust.rag.document.service.DocumentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/doc")
public class DocumentController {
    @Autowired
    private DocumentService documentService;

    // 获取文档列表
    @GetMapping("/list")
    public Result<List<Document>> getDocumentList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Document> documents = documentService.getUserDocuments(userId);
        return Result.success(documents);
    }

    // 上传文档
    @PostMapping("/upload")
    public Result<Document> uploadDocument(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        Document document = documentService.uploadDocument(userId, file);
        return Result.success(document);
    }

    // 删除文档
    @DeleteMapping("/{id}")
    public Result<Void> deleteDocument(
            @PathVariable Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        documentService.deleteDocument(userId, id);
        return Result.success();
    }
}