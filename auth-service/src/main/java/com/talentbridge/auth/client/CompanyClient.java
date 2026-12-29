package com.talentbridge.auth.client;

import com.talentbridge.auth.dto.AuthDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "job-service", configuration = FeignAuthConfig.class)
public interface CompanyClient {
    @PostMapping("/api/jobs/companies")
    CompanyResponse create(@RequestBody CompanyRequest request);
}