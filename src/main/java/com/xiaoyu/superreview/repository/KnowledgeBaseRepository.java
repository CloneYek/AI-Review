package com.xiaoyu.superreview.repository;

import com.xiaoyu.superreview.model.KnowledgeBase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class KnowledgeBaseRepository {

    private final JdbcTemplate jdbc;

    public KnowledgeBaseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<KnowledgeBase> rowMapper = (rs, rowNum) -> {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setId(rs.getLong("id"));
        kb.setName(rs.getString("name"));
        kb.setDescription(rs.getString("description"));
        kb.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        kb.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return kb;
    };

    public List<KnowledgeBase> findAll() {
        return jdbc.query("SELECT * FROM knowledge_bases ORDER BY updated_at DESC", rowMapper);
    }

    public Optional<KnowledgeBase> findById(Long id) {
        List<KnowledgeBase> result = jdbc.query(
                "SELECT * FROM knowledge_bases WHERE id = ?", rowMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public KnowledgeBase save(KnowledgeBase kb) {
        if (kb.getId() == null) {
            return insert(kb);
        } else {
            return update(kb);
        }
    }

    private KnowledgeBase insert(KnowledgeBase kb) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO knowledge_bases (name, description) VALUES (?, ?)",
                    new String[]{"id"});
            ps.setString(1, kb.getName());
            ps.setString(2, kb.getDescription());
            return ps;
        }, keyHolder);
        kb.setId(keyHolder.getKey().longValue());
        return findById(kb.getId()).orElse(kb);
    }

    private KnowledgeBase update(KnowledgeBase kb) {
        jdbc.update("UPDATE knowledge_bases SET name = ?, description = ?, updated_at = NOW() WHERE id = ?",
                kb.getName(), kb.getDescription(), kb.getId());
        return findById(kb.getId()).orElse(kb);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM knowledge_bases WHERE id = ?", id);
    }
}
