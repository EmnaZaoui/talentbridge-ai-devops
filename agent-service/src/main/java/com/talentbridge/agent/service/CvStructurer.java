package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.MatchingDtos.CvData;

public interface CvStructurer {
    CvData structure(String cvText);
}