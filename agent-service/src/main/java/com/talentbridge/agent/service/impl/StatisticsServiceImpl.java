package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.dto.AssistantDtos.*;
import com.talentbridge.agent.service.StatisticsService;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Override
    public Statistics compute(List<ApplicationView> list) {
        Map<String, Long> byStatus = list.stream()
                .collect(Collectors.groupingBy(ApplicationView::status, TreeMap::new, Collectors.counting()));
        long interviews = list.stream().flatMap(a -> a.interviews().stream())
                .filter(i -> "SCHEDULED".equals(i.status())).count();
        // statut actuel : présélectionnés et au-delà (les rejetés sont exclus)
        long shortlisted = list.stream()
                .filter(a -> Set.of("SHORTLISTED", "INTERVIEW", "ACCEPTED").contains(a.status())).count();
        return new Statistics(list.size(), byStatus, interviews,
                percentage(shortlisted, list.size()),
                percentage(byStatus.getOrDefault("ACCEPTED", 0L), list.size()));
    }

    @Override
    public double percentage(double part, double total) {
        return total == 0 ? 0 : Math.round(part * 1000 / total) / 10.0;
    }
}