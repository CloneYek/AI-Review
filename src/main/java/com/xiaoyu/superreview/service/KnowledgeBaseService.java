package com.xiaoyu.superreview.service;

import com.xiaoyu.superreview.model.KnowledgeBase;
import com.xiaoyu.superreview.repository.KnowledgeBaseRepository;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeBaseService {

    private final KnowledgeBaseRepository kbRepo;
    private final VectorStore vectorStore;

    public KnowledgeBaseService(KnowledgeBaseRepository kbRepo, VectorStore vectorStore) {
        this.kbRepo = kbRepo;
        this.vectorStore = vectorStore;
    }

    public List<KnowledgeBase> list() {
        return kbRepo.findAll();
    }

    public KnowledgeBase get(Long id) {
        return kbRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge base not found: " + id));
    }

    public KnowledgeBase create(KnowledgeBase kb) {
        return kbRepo.save(kb);
    }

    public KnowledgeBase update(Long id, KnowledgeBase kb) {
        KnowledgeBase existing = get(id);
        existing.setName(kb.getName());
        existing.setDescription(kb.getDescription());
        return kbRepo.save(existing);
    }

    public void delete(Long id) {
        get(id);
        // Delete vector data associated with this knowledge base
        vectorStore.delete("knowledge_base_id == '" + id + "'");
        kbRepo.deleteById(id);
    }
}
