package com.talentbridge.recruitment.client;

import com.talentbridge.recruitment.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "job-service", configuration = FeignAuthConfig.class)
public interface JobClient {
    @GetMapping("/api/jobs/status")
    JobStatusResponse getStatus();

    @GetMapping("/api/jobs/offers/{id}")
    OfferSummary getOffer(@PathVariable("id") Long id);
}