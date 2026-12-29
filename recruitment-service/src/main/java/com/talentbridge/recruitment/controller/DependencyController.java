package com.talentbridge.recruitment.controller;

import com.talentbridge.recruitment.dto.JobStatusResponse;
import com.talentbridge.recruitment.service.DependencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruitment")
public class DependencyController {

    private final DependencyService dependencyService;

    public DependencyController(DependencyService dependencyService) {
        this.dependencyService = dependencyService;
    }

    @GetMapping("/status/dependencies")
    public ResponseEntity<JobStatusResponse> dependencies() {
        return ResponseEntity.ok(dependencyService.checkJobService());
    }
}