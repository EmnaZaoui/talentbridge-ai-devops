package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.AssistantDtos.*;
import com.talentbridge.security.AuthenticatedUser;

public interface GenerationService {
    TextResponse jobDescription(JobDescriptionRequest request);
    TextResponse interviewQuestions(AuthenticatedUser user, Long applicationId);
}