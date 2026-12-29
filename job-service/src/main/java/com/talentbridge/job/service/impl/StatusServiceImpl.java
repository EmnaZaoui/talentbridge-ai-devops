package com.talentbridge.job.service.impl;

import com.talentbridge.job.dto.ServiceStatusResponse;
import com.talentbridge.job.service.StatusService;
import org.springframework.stereotype.Service;

@Service
public class StatusServiceImpl implements StatusService {
    @Override
    public ServiceStatusResponse getStatus() {
        return new ServiceStatusResponse("job-service", "UP");
    }
}