package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.client.OfferGateway;
import com.talentbridge.recruitment.dto.OfferSummary;
import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.*;
import com.talentbridge.recruitment.mapper.RecruitmentMapper;
import com.talentbridge.recruitment.repository.*;
import com.talentbridge.recruitment.service.CandidateApplicationService;
import com.talentbridge.security.AuthenticatedUser;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CandidateApplicationServiceImpl implements CandidateApplicationService {

    private final JobApplicationRepository applications;
    private final CandidateProfileRepository profiles;
    private final CvDocumentRepository cvs;
    private final OfferGateway offers;
    private final RecruitmentMapper mapper;

    public CandidateApplicationServiceImpl(JobApplicationRepository applications,
                                           CandidateProfileRepository profiles, CvDocumentRepository cvs,
                                           OfferGateway offers, RecruitmentMapper mapper) {
        this.applications = applications;
        this.profiles = profiles;
        this.cvs = cvs;
        this.offers = offers;
        this.mapper = mapper;
    }

    @Override
    public ApplicationResponse apply(AuthenticatedUser user, ApplyRequest r) {
        CandidateProfile profile = profiles.findByUserId(user.userId())
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Créez d'abord votre profil"));
        CvDocument cv = cvs.findByIdAndUserId(r.cvId(), user.userId())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "CV introuvable"));
        if (applications.existsByCandidate_UserIdAndOfferId(user.userId(), r.offerId()))
            throw error(HttpStatus.CONFLICT, "Vous avez déjà postulé à cette offre");
        OfferSummary offer = offers.require(r.offerId());
        if (!"PUBLISHED".equals(offer.status()))
            throw error(HttpStatus.CONFLICT, "Cette offre n'est pas ouverte");
        JobApplication application = applications.save(new JobApplication(profile, cv, offer, r.coverLetter()));
        return mapper.toApplication(application, false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> mine(AuthenticatedUser user, int page, int size) {
        Page<JobApplication> result = applications.findByCandidate_UserId(user.userId(), PageRequest.of(
                Math.max(page, 0), Math.clamp(size, 1, 50), Sort.by(Sort.Direction.DESC, "appliedAt")));
        var content = result.getContent().stream().map(this::view).toList();
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse one(AuthenticatedUser user, Long id) {
        return applications.findByIdAndCandidate_UserId(id, user.userId()).map(this::view)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private ApplicationResponse view(JobApplication application) {
        application.setOffer(offers.findForDisplay(application.getOfferId()));
        return mapper.toApplication(application, false);
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}