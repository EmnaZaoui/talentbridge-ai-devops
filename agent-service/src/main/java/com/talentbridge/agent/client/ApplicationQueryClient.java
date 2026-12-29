package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.AssistantDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "recruitment-service", contextId = "applicationQuery", configuration = FeignAuthConfig.class)
public interface ApplicationQueryClient {
    @GetMapping("/api/recruitment/company/applications")
    ApplicationViewPage search(@RequestParam(value = "offerId", required = false) Long offerId,
                               @RequestParam("page") int page, @RequestParam("size") int size);

    @GetMapping("/api/recruitment/company/applications/{id}")
    ApplicationView one(@PathVariable("id") Long id);
}