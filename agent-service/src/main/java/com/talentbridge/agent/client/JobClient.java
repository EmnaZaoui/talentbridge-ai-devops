package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.MatchingDtos.OfferData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "job-service", configuration = FeignAuthConfig.class)
public interface JobClient {
    @GetMapping("/api/jobs/offers/{id}")
    OfferData offer(@PathVariable("id") Long id);
}