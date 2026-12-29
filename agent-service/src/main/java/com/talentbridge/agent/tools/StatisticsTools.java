package com.talentbridge.agent.tools;

import com.talentbridge.agent.client.AssistantDataGateway;
import com.talentbridge.agent.dto.AssistantDtos.Statistics;
import com.talentbridge.agent.service.StatisticsService;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class StatisticsTools implements AssistantTool {

    private final AssistantDataGateway data;
    private final StatisticsService statistics;

    public StatisticsTools(AssistantDataGateway data, StatisticsService statistics) {
        this.data = data;
        this.statistics = statistics;
    }

    @Tool(description = "Statistiques de recrutement de l'entreprise : totaux, statuts, entretiens et taux")
    public Statistics recruitmentStatistics(
            @ToolParam(required = false, description = "Id d'une offre, vide pour toute l'entreprise") Long offerId) {
        return statistics.compute(data.applications(offerId));
    }

    @Tool(description = "Calcule exactement le pourcentage d'une partie par rapport à un total")
    public double percentage(@ToolParam(description = "Partie") double part,
                             @ToolParam(description = "Total") double total) {
        return statistics.percentage(part, total);
    }
}