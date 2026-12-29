package com.talentbridge.job.controller;

import com.talentbridge.job.dto.*;
import com.talentbridge.job.service.CompanyService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs/companies")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAuthority('RECRUITER')")
    public ResponseEntity<CompanyResponse> create(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user, request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('RECRUITER')")
    public CompanyResponse mine(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.findById(companyOf(user));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('RECRUITER')")
    public CompanyResponse update(@AuthenticationPrincipal AuthenticatedUser user,
                                  @Valid @RequestBody CompanyRequest request) {
        return service.update(companyOf(user), request);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<CompanyResponse> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','RECRUITER')")
    public CompanyResponse one(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user,
                               Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"));
        if (!admin && !id.equals(user.companyId())) throw new AccessDeniedException("Autre entreprise");
        return service.findById(id);
    }

    private Long companyOf(AuthenticatedUser user) {
        if (user.companyId() == null) throw new AccessDeniedException("Aucune entreprise associée");
        return user.companyId();
    }
}