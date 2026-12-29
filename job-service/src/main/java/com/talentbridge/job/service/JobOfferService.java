package com.talentbridge.job.service;

import com.talentbridge.job.dto.JobOfferDtos.*;
import com.talentbridge.job.entity.OfferStatus;
import com.talentbridge.security.AuthenticatedUser;

public interface JobOfferService {
    OfferResponse create(AuthenticatedUser user, OfferRequest request);
    OfferResponse update(AuthenticatedUser user, Long id, OfferRequest request);
    OfferResponse updateWeights(AuthenticatedUser user, Long id, WeightsRequest request);
    OfferResponse publish(AuthenticatedUser user, Long id);
    OfferResponse archive(AuthenticatedUser user, Long id);
    OfferResponse restore(AuthenticatedUser user, Long id);
    void delete(AuthenticatedUser user, Long id);
    OfferResponse findVisible(AuthenticatedUser user, boolean admin, Long id);
    PageResponse<OfferResponse> search(OfferFilter filter, int page, int size);
    PageResponse<OfferResponse> findMine(AuthenticatedUser user, OfferStatus status, int page, int size);
}