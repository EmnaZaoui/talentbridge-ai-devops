package com.talentbridge.job.service.impl;

import com.talentbridge.job.dto.JobOfferDtos.*;
import com.talentbridge.job.entity.*;
import com.talentbridge.job.mapper.JobOfferMapper;
import com.talentbridge.job.repository.*;
import com.talentbridge.job.service.JobOfferService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class JobOfferServiceImpl implements JobOfferService {

    private final JobOfferRepository offers;
    private final CompanyRepository companies;
    private final JobOfferMapper mapper;

    public JobOfferServiceImpl(JobOfferRepository offers, CompanyRepository companies, JobOfferMapper mapper) {
        this.offers = offers;
        this.companies = companies;
        this.mapper = mapper;
    }

    @Override
    public OfferResponse create(AuthenticatedUser user, OfferRequest request) {
        Company company = companies.findById(companyOf(user))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Entreprise introuvable"));
        JobOffer offer = new JobOffer(company);
        mapper.apply(request, offer);
        return mapper.toResponse(offers.save(offer));
    }

    @Override
    public OfferResponse update(AuthenticatedUser user, Long id, OfferRequest request) {
        JobOffer offer = editable(user, id);
        mapper.apply(request, offer);
        return mapper.toResponse(offer);
    }

    @Override
    public OfferResponse updateWeights(AuthenticatedUser user, Long id, WeightsRequest r) {
        MatchingWeights weights = new MatchingWeights(r.requiredSkills(), r.preferredSkills(),
                r.experience(), r.education(), r.semantic());
        if (weights.total() != 100)
            throw error(HttpStatus.BAD_REQUEST, "La somme des poids doit être égale à 100");
        JobOffer offer = editable(user, id);
        offer.setWeights(weights);
        return mapper.toResponse(offer);
    }

    @Override
    public OfferResponse publish(AuthenticatedUser user, Long id) {
        JobOffer offer = owned(user, id);
        if (offer.getStatus() != OfferStatus.DRAFT)
            throw error(HttpStatus.CONFLICT, "Seul un brouillon peut être publié");
        offer.publish();
        return mapper.toResponse(offer);
    }

    @Override
    public OfferResponse archive(AuthenticatedUser user, Long id) {
        JobOffer offer = editable(user, id);
        offer.archive();
        return mapper.toResponse(offer);
    }

    @Override
    public void delete(AuthenticatedUser user, Long id) {
        JobOffer offer = owned(user, id);
        if (offer.getStatus() != OfferStatus.DRAFT)
            throw error(HttpStatus.CONFLICT, "Une offre publiée doit être archivée, pas supprimée");
        offers.delete(offer);
    }

    @Override
    @Transactional(readOnly = true)
    public OfferResponse findVisible(AuthenticatedUser user, boolean admin, Long id) {
        return offers.findById(id)
                .filter(o -> admin || o.getStatus() == OfferStatus.PUBLISHED
                        || o.getCompany().getId().equals(user.companyId()))
                .map(mapper::toResponse)
                .orElseThrow(this::notFound);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OfferResponse> search(OfferFilter filter, int page, int size) {
        return page(published(filter), page, size, "publishedAt");
    }

    @Override
    public OfferResponse restore(AuthenticatedUser user, Long id) {
        JobOffer offer = owned(user, id);
        if (offer.getStatus() != OfferStatus.ARCHIVED)
            throw error(HttpStatus.CONFLICT, "Seule une offre archivée peut être restaurée");
        offer.restore();
        return mapper.toResponse(offer);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OfferResponse> findMine(AuthenticatedUser user, OfferStatus status, int page, int size) {
        Long companyId = companyOf(user);
        Specification<JobOffer> spec = (root, query, cb) -> {
            Predicate own = cb.equal(root.get("company").get("id"), companyId);
            return status == null ? own : cb.and(own, cb.equal(root.get("status"), status));
        };
        return page(spec, page, size, "createdAt");
    }

    private Specification<JobOffer> published(OfferFilter f) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), OfferStatus.PUBLISHED));
            if (hasText(f.keyword())) {
                String like = like(f.keyword());
                predicates.add(cb.or(cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (hasText(f.location()))
                predicates.add(cb.like(cb.lower(root.get("location")), like(f.location())));
            if (f.contractType() != null)
                predicates.add(cb.equal(root.get("contractType"), f.contractType()));
            if (f.maxExperience() != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("minExperienceYears"), f.maxExperience()));
            if (hasText(f.skill())) {
                String skill = f.skill().trim().toLowerCase(Locale.ROOT);
                predicates.add(cb.or(
                        cb.isMember(skill, root.<Set<String>>get("requiredSkills")),
                        cb.isMember(skill, root.<Set<String>>get("preferredSkills"))));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private PageResponse<OfferResponse> page(Specification<JobOffer> spec, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, sortBy));
        Page<JobOffer> result = offers.findAll(spec, pageable);
        return new PageResponse<>(result.getContent().stream().map(mapper::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    // Isolation : une offre d'une autre entreprise est "introuvable"
    private JobOffer owned(AuthenticatedUser user, Long id) {
        return offers.findByIdAndCompany_Id(id, companyOf(user)).orElseThrow(this::notFound);
    }

    private JobOffer editable(AuthenticatedUser user, Long id) {
        JobOffer offer = owned(user, id);
        if (offer.getStatus() == OfferStatus.ARCHIVED)
            throw error(HttpStatus.CONFLICT, "Offre archivée : modification impossible");
        return offer;
    }

    private Long companyOf(AuthenticatedUser user) {
        if (user.companyId() == null) throw new AccessDeniedException("Aucune entreprise associée");
        return user.companyId();
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }

    private String like(String value) { return "%" + value.trim().toLowerCase(Locale.ROOT) + "%"; }

    private ResponseStatusException notFound() { return error(HttpStatus.NOT_FOUND, "Offre introuvable"); }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}