package com.talentbridge.job.controller;

import com.talentbridge.job.dto.ServiceStatusResponse;
import com.talentbridge.job.service.StatusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class StatusController {

    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping("/status")
    public ResponseEntity<ServiceStatusResponse> status() {
        return ResponseEntity.ok(statusService.getStatus());
    }
}