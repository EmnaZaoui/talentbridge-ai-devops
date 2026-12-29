package com.talentbridge.agent.repository;

import com.talentbridge.agent.dto.MatchingDtos.SimilarCandidate;
import java.util.List;

public interface EmbeddingStore {
    void save(Long applicationId, Long companyId, String candidateName, float[] embedding);
    double similarity(Long applicationId, float[] query);
    List<SimilarCandidate> search(Long companyId, float[] query, int limit);
}