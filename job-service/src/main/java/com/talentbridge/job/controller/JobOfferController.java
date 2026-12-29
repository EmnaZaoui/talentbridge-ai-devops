package com.talentbridge.job.controller;

import com.talentbridge.job.dto.JobOfferDtos.*;
import com.talentbridge.job.entity.OfferStatus;
import com.talentbridge.job.service.JobOfferService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs/offers")
public class JobOfferController {

    private static final String RECRUITER = "hasAuthority('RECRUITER')";

    private final JobOfferService service;

    public JobOfferController(JobOfferService service) { this.service = service; }

    @GetMapping
    public PageResponse<OfferResponse> search(@ParameterObject OfferFilter filter,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return service.search(filter, page, size);
    }

    @GetMapping("/mine")
    @PreAuthorize(RECRUITER)
    public PageResponse<OfferResponse> mine(@AuthenticationPrincipal AuthenticatedUser user,
                                            @RequestParam(required = false) OfferStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return service.findMine(user, status, page, size);
    }

    @GetMapping("/{id}")
    public OfferResponse one(@AuthenticationPrincipal AuthenticatedUser user, Authentication auth,
                             @PathVariable Long id) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"));
        return service.findVisible(user, admin, id);
    }

    @PostMapping
    @PreAuthorize(RECRUITER)
    public ResponseEntity<OfferResponse> create(@AuthenticationPrincipal AuthenticatedUser user,
                                                @Valid @RequestBody OfferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize(RECRUITER)
    public OfferResponse update(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                @Valid @RequestBody OfferRequest request) {
        return service.update(user, id, request);
    }

    @PutMapping("/{id}/criteria")
    @PreAuthorize(RECRUITER)
    public OfferResponse criteria(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                  @Valid @RequestBody WeightsRequest request) {
        return service.updateWeights(user, id, request);
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize(RECRUITER)
    public OfferResponse publish(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.publish(user, id);
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize(RECRUITER)
    public OfferResponse archive(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.archive(user, id);
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize(RECRUITER)
    public OfferResponse restore(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.restore(user, id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(RECRUITER)
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        service.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}