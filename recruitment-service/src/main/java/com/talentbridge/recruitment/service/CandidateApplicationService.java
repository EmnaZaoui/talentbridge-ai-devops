package com.talentbridge.recruitment.service;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.security.AuthenticatedUser;

public interface CandidateApplicationService {
    ApplicationResponse apply(AuthenticatedUser user, ApplyRequest request);
    PageResponse<ApplicationResponse> mine(AuthenticatedUser user, int page, int size);
    ApplicationResponse one(AuthenticatedUser user, Long id);
}