package com.xiaoyu.superreview.service;

import com.xiaoyu.superreview.model.Question;
import com.xiaoyu.superreview.model.WrongAnswer;
import com.xiaoyu.superreview.repository.QuestionRepository;
import com.xiaoyu.superreview.repository.WrongAnswerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class WrongAnswerService {

    // Review intervals: 1 day, 3 days, 7 days, 15 days, then mastered
    private static final long[] INTERVALS = {1, 3, 7, 15};

    private final WrongAnswerRepository waRepo;
    private final QuestionRepository questionRepo;

    public WrongAnswerService(WrongAnswerRepository waRepo, QuestionRepository questionRepo) {
        this.waRepo = waRepo;
        this.questionRepo = questionRepo;
    }

    public void recordWrongAnswer(Long questionId, String userAnswer) {
        var existing = waRepo.findByQuestionId(questionId);
        if (existing.isPresent()) {
            WrongAnswer wa = existing.get();
            wa.setUserAnswer(userAnswer);
            wa.setCorrect(false);
            wa.setReviewCount(wa.getReviewCount() + 1);
            long nextInterval = wa.getReviewCount() < INTERVALS.length
                    ? INTERVALS[wa.getReviewCount()]
                    : INTERVALS[INTERVALS.length - 1];
            wa.setNextReviewAt(LocalDateTime.now().plusDays(nextInterval));
            waRepo.save(wa);
        } else {
            WrongAnswer wa = new WrongAnswer();
            wa.setQuestionId(questionId);
            wa.setUserAnswer(userAnswer);
            wa.setCorrect(false);
            wa.setReviewCount(1);
            wa.setNextReviewAt(LocalDateTime.now().plusDays(INTERVALS[0]));
            wa.setMastered(false);
            waRepo.save(wa);
        }
    }

    public List<WrongAnswer> listToReview() {
        List<WrongAnswer> list = waRepo.findNotMastered();
        // Enrich with question data
        for (WrongAnswer wa : list) {
            questionRepo.findById(wa.getQuestionId()).ifPresent(wa::setQuestion);
        }
        return list;
    }

    public Map<String, Object> review(Long id, String userAnswer) {
        WrongAnswer wa = waRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Wrong answer not found: " + id));

        Question question = questionRepo.findById(wa.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        boolean isCorrect = judgeAnswer(question, userAnswer);

        if (isCorrect) {
            // Advance to next interval
            int nextReviewCount = wa.getReviewCount() + 1;
            wa.setReviewCount(nextReviewCount);
            if (nextReviewCount >= INTERVALS.length) {
                wa.setMastered(true);
            } else {
                wa.setNextReviewAt(LocalDateTime.now().plusDays(INTERVALS[nextReviewCount]));
            }
        } else {
            // Reset to first interval
            wa.setReviewCount(1);
            wa.setNextReviewAt(LocalDateTime.now().plusDays(INTERVALS[0]));
        }
        wa.setUserAnswer(userAnswer);
        waRepo.save(wa);

        return Map.of(
                "correct", isCorrect,
                "correctAnswer", question.getAnswer(),
                "explanation", question.getExplanation() != null ? question.getExplanation() : "",
                "mastered", wa.isMastered()
        );
    }

    private boolean judgeAnswer(Question question, String userAnswer) {
        return switch (question.getType()) {
            case SINGLE_CHOICE, MULTI_CHOICE -> {
                String expected = question.getAnswer().trim().toUpperCase();
                String actual = userAnswer.trim().toUpperCase();
                yield expected.equals(actual);
            }
            case SHORT_ANSWER -> {
                String expected = question.getAnswer().trim().toLowerCase();
                String actual = userAnswer.trim().toLowerCase();
                yield expected.contains(actual) || actual.contains(expected);
            }
        };
    }

    public void markMastered(Long id) {
        WrongAnswer wa = waRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Wrong answer not found: " + id));
        wa.setMastered(true);
        waRepo.save(wa);
    }

    public Map<String, Long> stats() {
        return Map.of(
                "total", waRepo.count(),
                "mastered", waRepo.countMastered(),
                "toReview", waRepo.count() - waRepo.countMastered()
        );
    }
}
