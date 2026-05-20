package com.xiaoyu.superreview.controller;

import com.xiaoyu.superreview.model.KnowledgeBase;
import com.xiaoyu.superreview.service.KnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge-bases")
public class KnowledgeBaseController {

    private final KnowledgeBaseService kbService;

    public KnowledgeBaseController(KnowledgeBaseService kbService) {
        this.kbService = kbService;
    }

    @GetMapping
    public List<KnowledgeBase> list() {
        return kbService.list();
    }

    @GetMapping("/{id}")
    public KnowledgeBase get(@PathVariable Long id) {
        return kbService.get(id);
    }

    @PostMapping
    public KnowledgeBase create(@RequestBody KnowledgeBase kb) {
        return kbService.create(kb);
    }

    @PutMapping("/{id}")
    public KnowledgeBase update(@PathVariable Long id, @RequestBody KnowledgeBase kb) {
        return kbService.update(id, kb);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        kbService.delete(id);
    }
}
