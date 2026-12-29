package com.talentbridge.job.mapper;

import com.talentbridge.job.dto.JobOfferDtos.*;
import com.talentbridge.job.entity.JobOffer;

public interface JobOfferMapper {
    void apply(OfferRequest request, JobOffer offer);
    OfferResponse toResponse(JobOffer offer);
}