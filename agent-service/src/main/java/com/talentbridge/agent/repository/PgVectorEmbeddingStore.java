package com.talentbridge.agent.repository;

import com.talentbridge.agent.dto.MatchingDtos.SimilarCandidate;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PgVectorEmbeddingStore implements EmbeddingStore {

    private final JdbcTemplate jdbc;

    public PgVectorEmbeddingStore(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public void save(Long applicationId, Long companyId, String candidateName, float[] embedding) {
        jdbc.update("""
                INSERT INTO cv_embedding(application_id, company_id, candidate_name, embedding)
                VALUES (?, ?, ?, ?::vector)
                ON CONFLICT (application_id) DO UPDATE SET embedding = EXCLUDED.embedding,
                    candidate_name = EXCLUDED.candidate_name
                """, applicationId, companyId, candidateName, Arrays.toString(embedding));
    }

    @Override
    public double similarity(Long applicationId, float[] query) {
        return jdbc.queryForObject(
                "SELECT 1 - (embedding <=> ?::vector) FROM cv_embedding WHERE application_id = ?",
                Double.class, Arrays.toString(query), applicationId);
    }

    @Override
    public List<SimilarCandidate> search(Long companyId, float[] query, int limit) {
        String vector = Arrays.toString(query);
        return jdbc.query("""
                SELECT application_id, candidate_name, 1 - (embedding <=> ?::vector) AS similarity
                FROM cv_embedding WHERE company_id = ?
                ORDER BY embedding <=> ?::vector LIMIT ?
                """,
                (rs, row) -> new SimilarCandidate(rs.getLong(1), rs.getString(2), rs.getDouble(3)),
                vector, companyId, vector, limit);
    }
}