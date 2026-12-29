package com.talentbridge.recruitment.controller;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.ApplicationStatus;
import com.talentbridge.recruitment.service.RecruiterApplicationService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruitment/company/applications")
@PreAuthorize("hasAuthority('RECRUITER')")
public class RecruiterController {

    private final RecruiterApplicationService service;

    public RecruiterController(RecruiterApplicationService service) { this.service = service; }

    @GetMapping
    public PageResponse<ApplicationResponse> search(@AuthenticationPrincipal AuthenticatedUser user,
                                                    @RequestParam(required = false) Long offerId,
                                                    @RequestParam(required = false) ApplicationStatus status,
                                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.search(user, offerId, status, page, size);
    }

    @GetMapping("/{id}")
    public ApplicationResponse one(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.one(user, id);
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse status(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                      @Valid @RequestBody StatusRequest request) {
        return service.changeStatus(user, id, request);
    }

    @PostMapping("/{id}/comments")
    public ApplicationResponse comment(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                       @Valid @RequestBody CommentRequest request) {
        return service.comment(user, id, request);
    }

    @PostMapping("/{id}/interviews")
    public ApplicationResponse schedule(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                        @Valid @RequestBody InterviewRequest request) {
        return service.schedule(user, id, request);
    }

    @PatchMapping("/{id}/interviews/{interviewId}")
    public ApplicationResponse interview(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                         @PathVariable Long interviewId, @Valid @RequestBody InterviewUpdate request) {
        return service.updateInterview(user, id, interviewId, request);
    }

    @GetMapping("/{id}/candidate")
    public ProfileResponse candidate(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.candidate(user, id);
    }

    @GetMapping("/{id}/cv")
    public ResponseEntity<Resource> cv(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return FileResponses.attachment(service.cv(user, id));
    }
}