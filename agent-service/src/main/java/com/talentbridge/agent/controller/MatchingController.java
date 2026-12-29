package com.talentbridge.agent.controller;

import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.agent.service.MatchingService;
import com.talentbridge.security.AuthenticatedUser;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/matching")
@PreAuthorize("hasAuthority('RECRUITER')")
public class MatchingController {

    private final MatchingService service;

    public MatchingController(MatchingService service) { this.service = service; }

    @PostMapping("/offers/{offerId}/analyze")
    public AnalysisResponse analyze(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long offerId) {
        return service.analyze(user, offerId);
    }

    @GetMapping("/offers/{offerId}/ranking")
    public List<MatchReport> ranking(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long offerId) {
        return service.ranking(user, offerId);
    }

    @GetMapping("/applications/{id}")
    public MatchReport report(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return service.report(user, id);
    }

    @GetMapping("/compare")
    public List<MatchReport> compare(@AuthenticationPrincipal AuthenticatedUser user,
                                     @RequestParam List<Long> applicationIds) {
        return service.compare(user, applicationIds);
    }

    @GetMapping("/offers/{offerId}/talent-pool")
    public List<SimilarCandidate> talentPool(@AuthenticationPrincipal AuthenticatedUser user,
                                             @PathVariable Long offerId, @RequestParam(defaultValue = "5") int limit) {
        return service.talentPool(user, offerId, limit);
    }
}