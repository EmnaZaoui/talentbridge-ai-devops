package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.MatchingDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "recruitment-service", configuration = FeignAuthConfig.class)
public interface RecruitmentClient {

    @GetMapping("/api/recruitment/company/applications")
    ApplicationPage applications(@RequestParam("offerId") Long offerId,
                                 @RequestParam("page") int page, @RequestParam("size") int size);

    @GetMapping("/api/recruitment/company/applications/{id}/candidate")
    CandidateData candidate(@PathVariable("id") Long id);

    @GetMapping("/api/recruitment/company/applications/{id}/cv")
    ResponseEntity<byte[]> cv(@PathVariable("id") Long id);
}