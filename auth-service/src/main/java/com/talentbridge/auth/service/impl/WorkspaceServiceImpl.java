package com.talentbridge.auth.service.impl;

import com.talentbridge.auth.client.CompanyClient;
import com.talentbridge.auth.dto.AuthDtos.*;
import com.talentbridge.auth.entity.*;
import com.talentbridge.auth.mapper.UserMapper;
import com.talentbridge.auth.repository.*;
import com.talentbridge.auth.security.JwtService;
import com.talentbridge.auth.service.WorkspaceService;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {

    private final AppUserRepository users;
    private final AppRoleRepository roles;
    private final CompanyClient companies;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final UserMapper mapper;

    public WorkspaceServiceImpl(AppUserRepository users, AppRoleRepository roles, CompanyClient companies,
                                PasswordEncoder encoder, JwtService jwtService, UserMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.companies = companies;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "workspaceFallback")
    public AuthResponse createWorkspace(String email, CompanyRequest request) {
        AppUser user = users.findByEmail(email).orElseThrow();
        if (user.getCompanyId() != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous avez déjà une entreprise");
        user.assignCompany(companies.create(request).id());
        users.save(user);
        return new AuthResponse(jwtService.generateToken(user), mapper.toResponse(user));
    }

    @Override
    public UserResponse addColleague(String email, ColleagueRequest r) {
        Long companyId = users.findByEmail(email).orElseThrow().getCompanyId();
        if (companyId == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Créez d'abord votre entreprise");
        String colleagueEmail = r.email().toLowerCase();
        if (users.existsByEmail(colleagueEmail))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        AppRole role = roles.findByName(RoleName.RECRUITER).orElseThrow();
        AppUser colleague = new AppUser(colleagueEmail, encoder.encode(r.password()), r.fullName(), r.phone(), role);
        colleague.assignCompany(companyId);
        return mapper.toResponse(users.save(colleague));
    }

    // Erreurs métier : on garde leur statut
    private AuthResponse workspaceFallback(String email, CompanyRequest request, ResponseStatusException e) {
        throw e;
    }

    private AuthResponse workspaceFallback(String email, CompanyRequest request, FeignException.FeignClientException e) {
        throw new ResponseStatusException(HttpStatus.valueOf(e.status()), "Création d'entreprise refusée (nom déjà pris ?)");
    }

    private AuthResponse workspaceFallback(String email, CompanyRequest request, Throwable cause) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "job-service indisponible, réessayez");
    }
}