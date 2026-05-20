package com.xiaoyu.superreview.repository;

import com.xiaoyu.superreview.model.Question;
import com.xiaoyu.superreview.model.enums.QuestionType;
import com.xiaoyu.superreview.model.enums.Difficulty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class QuestionRepository {

    private final JdbcTemplate jdbc;

    public QuestionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Question> rowMapper = (rs, rowNum) -> {
        Question q = new Question();
        q.setId(rs.getLong("id"));
        q.setKnowledgeBaseId(rs.getLong("knowledge_base_id"));
        q.setType(QuestionType.valueOf(rs.getString("type")));
        q.setDifficulty(Difficulty.valueOf(rs.getString("difficulty")));
        q.setContent(rs.getString("content"));
        q.setOptions(rs.getString("options"));
        q.setAnswer(rs.getString("answer"));
        q.setExplanation(rs.getString("explanation"));
        q.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return q;
    };

    public List<Question> findByKnowledgeBaseId(Long kbId) {
        return jdbc.query(
                "SELECT * FROM questions WHERE knowledge_base_id = ? ORDER BY created_at DESC", rowMapper, kbId);
    }

    public Optional<Question> findById(Long id) {
        List<Question> result = jdbc.query("SELECT * FROM questions WHERE id = ?", rowMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public Question save(Question q) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO questions (knowledge_base_id, type, difficulty, content, options, answer, explanation) " +
                    "VALUES (?, ?::varchar, ?::varchar, ?, ?::jsonb, ?, ?)",
                    new String[]{"id"});
            ps.setLong(1, q.getKnowledgeBaseId());
            ps.setString(2, q.getType().name());
            ps.setString(3, q.getDifficulty().name());
            ps.setString(4, q.getContent());
            ps.setString(5, q.getOptions());
            ps.setString(6, q.getAnswer());
            ps.setString(7, q.getExplanation());
            return ps;
        }, keyHolder);
        q.setId(keyHolder.getKey().longValue());
        return findById(q.getId()).orElse(q);
    }

    public void deleteByKnowledgeBaseId(Long kbId) {
        jdbc.update("DELETE FROM questions WHERE knowledge_base_id = ?", kbId);
    }
}
