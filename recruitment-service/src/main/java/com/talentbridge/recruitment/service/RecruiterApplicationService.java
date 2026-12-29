// RecruiterApplicationService.java
package com.talentbridge.recruitment.service;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.ApplicationStatus;
import com.talentbridge.security.AuthenticatedUser;

public interface RecruiterApplicationService {
    PageResponse<ApplicationResponse> search(AuthenticatedUser user, Long offerId, ApplicationStatus status,
                                             int page, int size);
    ApplicationResponse one(AuthenticatedUser user, Long id);
    ApplicationResponse changeStatus(AuthenticatedUser user, Long id, StatusRequest request);
    ApplicationResponse comment(AuthenticatedUser user, Long id, CommentRequest request);
    ApplicationResponse schedule(AuthenticatedUser user, Long id, InterviewRequest request);
    ApplicationResponse updateInterview(AuthenticatedUser user, Long id, Long interviewId, InterviewUpdate request);
    ProfileResponse candidate(AuthenticatedUser user, Long id);
    CvService.CvFile cv(AuthenticatedUser user, Long id);
}