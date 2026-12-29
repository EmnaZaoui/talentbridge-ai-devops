package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.AssistantDtos.OfferPage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "job-service", contextId = "offerQuery", configuration = FeignAuthConfig.class)
public interface OfferQueryClient {
    @GetMapping("/api/jobs/offers/mine")
    OfferPage mine(@RequestParam("page") int page, @RequestParam("size") int size);
}