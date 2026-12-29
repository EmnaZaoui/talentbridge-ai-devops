package com.talentbridge.agent.controller;

import com.talentbridge.agent.dto.*;
import com.talentbridge.agent.service.AssistantService;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/chat")
@PreAuthorize("hasAuthority('RECRUITER')")
public class AssistantController {

    private final AssistantService service;

    public AssistantController(AssistantService service) { this.service = service; }

    @PostMapping
    public ChatResponse chat(@AuthenticationPrincipal AuthenticatedUser user,
                             @Valid @RequestBody ChatRequest request) {
        return service.ask(user, request);
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> reset(@AuthenticationPrincipal AuthenticatedUser user,
                                      @PathVariable String conversationId) {
        service.reset(user, conversationId);
        return ResponseEntity.noContent().build();
    }
}