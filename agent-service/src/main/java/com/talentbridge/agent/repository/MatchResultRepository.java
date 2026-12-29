package com.talentbridge.agent.repository;

import com.talentbridge.agent.entity.MatchResult;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    List<MatchResult> findByOfferIdAndCompanyIdOrderByScoreDesc(Long offerId, Long companyId);
    Optional<MatchResult> findByApplicationIdAndCompanyId(Long applicationId, Long companyId);
}