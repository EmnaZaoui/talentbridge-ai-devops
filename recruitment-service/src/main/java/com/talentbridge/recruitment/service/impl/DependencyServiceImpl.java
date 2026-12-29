package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.client.JobClient;
import com.talentbridge.recruitment.dto.JobStatusResponse;
import com.talentbridge.recruitment.service.DependencyService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

@Service
public class DependencyServiceImpl implements DependencyService {

    private final JobClient jobClient;

    public DependencyServiceImpl(JobClient jobClient) {
        this.jobClient = jobClient;
    }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "jobFallback")
    public JobStatusResponse checkJobService() {
        return jobClient.getStatus();
    }

    private JobStatusResponse jobFallback(Throwable cause) {
        return new JobStatusResponse("job-service", "UNAVAILABLE");
    }
}