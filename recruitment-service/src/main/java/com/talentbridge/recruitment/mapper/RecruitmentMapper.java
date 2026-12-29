package com.talentbridge.recruitment.mapper;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.*;

public interface RecruitmentMapper {
    ProfileResponse toProfile(CandidateProfile profile);
    CvResponse toCv(CvDocument cv);
    ApplicationResponse toApplication(JobApplication application, boolean recruiterView);
}