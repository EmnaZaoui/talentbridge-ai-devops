package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.MatchingDtos.*;

public interface ScoringEngine {
    MatchReport evaluate(ApplicationData application, OfferData offer, CandidateData candidate,
                         AnalyzedCv cv, double similarity);
}