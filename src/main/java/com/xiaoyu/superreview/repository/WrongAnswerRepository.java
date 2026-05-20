package com.xiaoyu.superreview.repository;

import com.xiaoyu.superreview.model.Question;
import com.xiaoyu.superreview.model.WrongAnswer;
import com.xiaoyu.superreview.model.enums.QuestionType;
import com.xiaoyu.superreview.model.enums.Difficulty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class WrongAnswerRepository {

    private final JdbcTemplate jdbc;

    public WrongAnswerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<WrongAnswer> rowMapper = (rs, rowNum) -> {
        WrongAnswer wa = new WrongAnswer();
        wa.setId(rs.getLong("id"));
        wa.setQuestionId(rs.getLong("question_id"));
        wa.setUserAnswer(rs.getString("user_answer"));
        wa.setCorrect(rs.getBoolean("is_correct"));
        wa.setReviewCount(rs.getInt("review_count"));
        wa.setNextReviewAt(rs.getTimestamp("next_review_at").toLocalDateTime());
        wa.setMastered(rs.getBoolean("mastered"));
        wa.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return wa;
    };

    public List<WrongAnswer> findAll() {
        return jdbc.query("SELECT * FROM wrong_answers w ORDER BY w.next_review_at ASC", rowMapper);
    }

    public List<WrongAnswer> findNotMastered() {
        return jdbc.query(
                "SELECT * FROM wrong_answers WHERE mastered = false ORDER BY next_review_at ASC", rowMapper);
    }

    public Optional<WrongAnswer> findById(Long id) {
        List<WrongAnswer> result = jdbc.query("SELECT * FROM wrong_answers WHERE id = ?", rowMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public Optional<WrongAnswer> findByQuestionId(Long questionId) {
        List<WrongAnswer> result = jdbc.query(
                "SELECT * FROM wrong_answers WHERE question_id = ?", rowMapper, questionId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public WrongAnswer save(WrongAnswer wa) {
        if (wa.getId() == null) {
            return insert(wa);
        } else {
            return update(wa);
        }
    }

    private WrongAnswer insert(WrongAnswer wa) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO wrong_answers (question_id, user_answer, is_correct, review_count, next_review_at, mastered) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setLong(1, wa.getQuestionId());
            ps.setString(2, wa.getUserAnswer());
            ps.setBoolean(3, wa.isCorrect());
            ps.setInt(4, wa.getReviewCount());
            ps.setTimestamp(5, Timestamp.valueOf(wa.getNextReviewAt()));
            ps.setBoolean(6, wa.isMastered());
            return ps;
        }, keyHolder);
        wa.setId(keyHolder.getKey().longValue());
        return wa;
    }

    private WrongAnswer update(WrongAnswer wa) {
        jdbc.update(
                "UPDATE wrong_answers SET user_answer = ?, is_correct = ?, review_count = ?, " +
                "next_review_at = ?, mastered = ? WHERE id = ?",
                wa.getUserAnswer(), wa.isCorrect(), wa.getReviewCount(),
                Timestamp.valueOf(wa.getNextReviewAt()), wa.isMastered(), wa.getId());
        return wa;
    }

    public long count() {
        Long result = jdbc.queryForObject("SELECT COUNT(*) FROM wrong_answers", Long.class);
        return result != null ? result : 0;
    }

    public long countMastered() {
        Long result = jdbc.queryForObject("SELECT COUNT(*) FROM wrong_answers WHERE mastered = true", Long.class);
        return result != null ? result : 0;
    }

    public void deleteByQuestionId(Long questionId) {
        jdbc.update("DELETE FROM wrong_answers WHERE question_id = ?", questionId);
    }
}
