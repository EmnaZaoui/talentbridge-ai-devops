package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.client.OfferGateway;
import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.*;
import com.talentbridge.recruitment.mapper.RecruitmentMapper;
import com.talentbridge.recruitment.repository.JobApplicationRepository;
import com.talentbridge.recruitment.service.*;
import com.talentbridge.security.AuthenticatedUser;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RecruiterApplicationServiceImpl implements RecruiterApplicationService {

    private final JobApplicationRepository applications;
    private final OfferGateway offers;
    private final CvStorage storage;
    private final RecruitmentMapper mapper;

    public RecruiterApplicationServiceImpl(JobApplicationRepository applications, OfferGateway offers,
                                           CvStorage storage, RecruitmentMapper mapper) {
        this.applications = applications;
        this.offers = offers;
        this.storage = storage;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> search(AuthenticatedUser user, Long offerId,
                                                    ApplicationStatus status, int page, int size) {
        Long companyId = companyOf(user);
        Specification<JobApplication> spec = (root, query, cb) -> {
            var predicate = cb.equal(root.get("companyId"), companyId);
            if (offerId != null) predicate = cb.and(predicate, cb.equal(root.get("offerId"), offerId));
            if (status != null) predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            return predicate;
        };
        Page<JobApplication> result = applications.findAll(spec, PageRequest.of(Math.max(page, 0),
                Math.clamp(size, 1, 50), Sort.by(Sort.Direction.DESC, "appliedAt")));
        var content = result.getContent().stream().map(this::view).toList();
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse one(AuthenticatedUser user, Long id) {
        return view(owned(user, id));
    }

    @Override
    public ApplicationResponse changeStatus(AuthenticatedUser user, Long id, StatusRequest r) {
        JobApplication application = owned(user, id);
        if (!application.getStatus().canMoveTo(r.status()))
            throw error(HttpStatus.CONFLICT, "Transition interdite : " + application.getStatus() + " → " + r.status());
        application.moveTo(r.status(), user.userId(), r.note());
        return saved(application);
    }

    @Override
    public ApplicationResponse comment(AuthenticatedUser user, Long id, CommentRequest r) {
        JobApplication application = owned(user, id);
        application.getComments().add(new RecruiterComment(user.userId(), r.content()));
        return saved(application);
    }

    @Override
    public ApplicationResponse schedule(AuthenticatedUser user, Long id, InterviewRequest r) {
        JobApplication application = owned(user, id);
        if (application.getStatus() == ApplicationStatus.SHORTLISTED)
            application.moveTo(ApplicationStatus.INTERVIEW, user.userId(), "Entretien planifié");
        else if (application.getStatus() != ApplicationStatus.INTERVIEW)
            throw error(HttpStatus.CONFLICT, "Le candidat doit être présélectionné");
        application.getInterviews().add(new Interview(r.scheduledAt(), r.type(), r.locationOrLink()));
        return saved(application);
    }

    @Override
    public ApplicationResponse updateInterview(AuthenticatedUser user, Long id, Long interviewId, InterviewUpdate r) {
        JobApplication application = owned(user, id);
        application.getInterviews().stream().filter(i -> i.getId().equals(interviewId)).findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Entretien introuvable"))
                .update(r.status(), r.notes());
        return saved(application);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse candidate(AuthenticatedUser user, Long id) {
        return mapper.toProfile(owned(user, id).getCandidate());
    }

    @Override
    @Transactional(readOnly = true)
    public CvService.CvFile cv(AuthenticatedUser user, Long id) {
        CvDocument cv = owned(user, id).getCv();
        return new CvService.CvFile(cv.getOriginalName(), cv.getContentType(), storage.load(cv.getStoredName()));
    }

    private ApplicationResponse saved(JobApplication application) {
        applications.flush(); // génère les identifiants avant la réponse
        return view(application);
    }

    private ApplicationResponse view(JobApplication application) {
        application.setOffer(offers.findForDisplay(application.getOfferId()));
        return mapper.toApplication(application, true);
    }

    private JobApplication owned(AuthenticatedUser user, Long id) {
        return applications.findByIdAndCompanyId(id, companyOf(user))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private Long companyOf(AuthenticatedUser user) {
        if (user.companyId() == null) throw new AccessDeniedException("Aucune entreprise associée");
        return user.companyId();
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}