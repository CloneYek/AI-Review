package com.xiaoyu.superreview.model;

import com.xiaoyu.superreview.model.enums.QuestionType;
import com.xiaoyu.superreview.model.enums.Difficulty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {
    private Long id;
    private Long knowledgeBaseId;
    private QuestionType type;
    private Difficulty difficulty;
    private String content;
    private String options; // JSON string for JSONB
    private String answer;
    private String explanation;
    private LocalDateTime createdAt;
}
