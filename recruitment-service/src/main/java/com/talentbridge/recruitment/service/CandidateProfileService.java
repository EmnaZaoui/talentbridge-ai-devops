package com.talentbridge.recruitment.service;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.security.AuthenticatedUser;

public interface CandidateProfileService {
    ProfileResponse get(AuthenticatedUser user);
    ProfileResponse save(AuthenticatedUser user, ProfileRequest request);
}