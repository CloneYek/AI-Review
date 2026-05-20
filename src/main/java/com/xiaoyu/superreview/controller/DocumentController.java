package com.xiaoyu.superreview.controller;

import com.xiaoyu.superreview.service.DocumentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/knowledge-bases/{kbId}/documents")
public class DocumentController {

    private final DocumentService docService;

    public DocumentController(DocumentService docService) {
        this.docService = docService;
    }

    @PostMapping
    public Map<String, Object> upload(@PathVariable Long kbId, @RequestParam("file") MultipartFile file) {
        docService.upload(kbId, file);
        return Map.of("success", true, "filename", file.getOriginalFilename());
    }

    @GetMapping
    public Map<String, Object> list(@PathVariable Long kbId) {
        return Map.of("documents", docService.listDocuments(kbId));
    }

    @DeleteMapping("/{filename}")
    public Map<String, Object> delete(@PathVariable Long kbId, @PathVariable String filename) {
        docService.deleteDocument(kbId, filename);
        return Map.of("success", true);
    }
}
