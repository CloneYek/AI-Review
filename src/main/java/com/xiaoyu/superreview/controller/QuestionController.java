package com.xiaoyu.superreview.controller;

import com.xiaoyu.superreview.model.Question;
import com.xiaoyu.superreview.model.enums.Difficulty;
import com.xiaoyu.superreview.model.enums.QuestionType;
import com.xiaoyu.superreview.service.QuestionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge-bases/{kbId}/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/generate")
    public List<Question> generate(@PathVariable Long kbId, @RequestBody Map<String, Object> body) {
        int count = (int) body.getOrDefault("count", 5);
        String difficulty = (String) body.getOrDefault("difficulty", "MEDIUM");

        @SuppressWarnings("unchecked")
        List<String> typeStrs = (List<String>) body.getOrDefault("types",
                List.of("SINGLE_CHOICE", "MULTI_CHOICE", "SHORT_ANSWER"));
        List<QuestionType> types = typeStrs.stream().map(QuestionType::valueOf).toList();

        return questionService.generate(kbId, count, types, Difficulty.valueOf(difficulty));
    }

    @GetMapping
    public List<Question> list(@PathVariable Long kbId) {
        return questionService.listByKnowledgeBase(kbId);
    }

    @PostMapping("/{qid}/check")
    public Map<String, Object> check(@PathVariable Long kbId, @PathVariable Long qid,
                                      @RequestBody Map<String, String> body) {
        return questionService.checkAnswer(qid, body.get("answer"));
    }
}
