package com.xiaoyu.superreview.controller;

import com.xiaoyu.superreview.model.WrongAnswer;
import com.xiaoyu.superreview.service.WrongAnswerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wrong-answers")
public class WrongAnswerController {

    private final WrongAnswerService waService;

    public WrongAnswerController(WrongAnswerService waService) {
        this.waService = waService;
    }

    @GetMapping
    public List<WrongAnswer> list() {
        return waService.listToReview();
    }

    @PostMapping("/{id}/review")
    public Map<String, Object> review(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return waService.review(id, body.get("answer"));
    }

    @PutMapping("/{id}/mastered")
    public Map<String, Object> markMastered(@PathVariable Long id) {
        waService.markMastered(id);
        return Map.of("success", true);
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return waService.stats();
    }
}
