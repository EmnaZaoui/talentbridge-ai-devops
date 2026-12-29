package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.security.AuthenticatedUser;
import java.util.List;

public interface MatchingService {
    AnalysisResponse analyze(AuthenticatedUser user, Long offerId);
    List<MatchReport> ranking(AuthenticatedUser user, Long offerId);
    MatchReport report(AuthenticatedUser user, Long applicationId);
    List<MatchReport> compare(AuthenticatedUser user, List<Long> applicationIds);
    List<SimilarCandidate> talentPool(AuthenticatedUser user, Long offerId, int limit);
}