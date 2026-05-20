package com.xiaoyu.superreview.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WrongAnswer {
    private Long id;
    private Long questionId;
    private String userAnswer;
    private boolean isCorrect;
    private int reviewCount;
    private LocalDateTime nextReviewAt;
    private boolean mastered;
    private LocalDateTime createdAt;

    // Joined fields
    private Question question;
}
