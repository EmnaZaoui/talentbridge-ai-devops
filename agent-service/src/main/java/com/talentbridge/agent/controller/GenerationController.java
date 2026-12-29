package com.talentbridge.agent.controller;

import com.talentbridge.agent.dto.AssistantDtos.*;
import com.talentbridge.agent.service.GenerationService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/generate")
@PreAuthorize("hasAuthority('RECRUITER')")
public class GenerationController {

    private final GenerationService service;

    public GenerationController(GenerationService service) { this.service = service; }

    @PostMapping("/job-description")
    public TextResponse jobDescription(@Valid @RequestBody JobDescriptionRequest request) {
        return service.jobDescription(request);
    }

    @PostMapping("/interview-questions/{applicationId}")
    public TextResponse questions(@AuthenticationPrincipal AuthenticatedUser user,
                                  @PathVariable Long applicationId) {
        return service.interviewQuestions(user, applicationId);
    }
}