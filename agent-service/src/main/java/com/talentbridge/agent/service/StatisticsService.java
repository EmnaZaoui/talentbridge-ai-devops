package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.AssistantDtos.*;
import java.util.List;

public interface StatisticsService {
    Statistics compute(List<ApplicationView> applications);
    double percentage(double part, double total);
}