package com.talentbridge.job.service.impl;

import com.talentbridge.job.dto.*;
import com.talentbridge.job.entity.Company;
import com.talentbridge.job.repository.CompanyRepository;
import com.talentbridge.job.service.CompanyService;
import com.talentbridge.security.AuthenticatedUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository repository;

    public CompanyServiceImpl(CompanyRepository repository) { this.repository = repository; }

    @Override
    public CompanyResponse create(AuthenticatedUser user, CompanyRequest r) {
        if (user.companyId() != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Entreprise déjà associée");
        // idempotent : permet de réessayer si auth-service a échoué après la création
        return repository.findByOwnerId(user.userId()).map(this::toResponse).orElseGet(() -> {
            Company company = new Company(user.userId());
            company.update(r.name(), r.description(), r.website(), r.location());
            return toResponse(repository.save(company));
        });
    }

    @Override
    public CompanyResponse findById(Long id) {
        return toResponse(get(id));
    }

    @Override
    public CompanyResponse update(Long id, CompanyRequest r) {
        Company company = get(id);
        company.update(r.name(), r.description(), r.website(), r.location());
        return toResponse(company);
    }

    @Override
    public List<CompanyResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    private Company get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable"));
    }

    private CompanyResponse toResponse(Company c) {
        return new CompanyResponse(c.getId(), c.getName(), c.getDescription(), c.getWebsite(), c.getLocation());
    }
}