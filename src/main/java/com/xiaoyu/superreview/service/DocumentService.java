package com.xiaoyu.superreview.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void upload(Long knowledgeBaseId, MultipartFile file) {
        String filename = file.getOriginalFilename();
        List<Document> documents = parseFile(file);
        List<Document> chunks = new TokenTextSplitter().apply(documents);

        // Tag chunks with knowledge base and file metadata
        for (Document chunk : chunks) {
            chunk.getMetadata().put("knowledge_base_id", knowledgeBaseId.toString());
            chunk.getMetadata().put("filename", filename);
        }

        vectorStore.add(chunks);
    }

    private List<Document> parseFile(MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            if (filename == null) {
                throw new RuntimeException("File name is null");
            }

            String ext = filename.toLowerCase();
            if (ext.endsWith(".md")) {
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(true)
                        .build();
                MarkdownDocumentReader reader = new MarkdownDocumentReader(
                        new InputStreamResource(file.getInputStream()), config);
                return reader.read();
            } else if (ext.endsWith(".pdf") || ext.endsWith(".doc") || ext.endsWith(".docx")) {
                TikaDocumentReader reader = new TikaDocumentReader(
                        new InputStreamResource(file.getInputStream()));
                return reader.read();
            } else {
                throw new RuntimeException("Unsupported file format: " + ext);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse file: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> listDocuments(Long knowledgeBaseId) {
        // Query vector_store for distinct filenames in this knowledge base
        // Simplified: we don't have a dedicated documents table, so this is best-effort
        return List.of();
    }

    public void deleteDocument(Long knowledgeBaseId, String filename) {
        vectorStore.delete("knowledge_base_id == '" + knowledgeBaseId +
                "' && filename == '" + filename + "'");
    }
}
