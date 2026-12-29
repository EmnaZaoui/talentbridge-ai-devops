package com.talentbridge.agent.tools;

import com.talentbridge.agent.client.AssistantDataGateway;
import com.talentbridge.agent.dto.AssistantDtos.*;
import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.agent.service.MatchingService;
import java.util.List;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class CandidateTools implements AssistantTool {

    private final AssistantDataGateway data;
    private final MatchingService matching;

    public CandidateTools(AssistantDataGateway data, MatchingService matching) {
        this.data = data;
        this.matching = matching;
    }

    @Tool(description = "Liste les candidatures reçues pour une offre")
    public List<ApplicationView> listApplications(@ToolParam(description = "Identifiant de l'offre") Long offerId) {
        return data.applications(offerId);
    }

    @Tool(description = "Donne le résumé d'une candidature : candidat, offre, statut et entretiens")
    public ApplicationView getApplication(@ToolParam(description = "Identifiant de la candidature") Long id) {
        return data.application(id);
    }

    @Tool(description = "Classement des candidats d'une offre par score de matching. Liste vide : analyse non lancée")
    public List<CandidateScore> rankCandidates(@ToolParam(description = "Identifiant de l'offre") Long offerId,
                                               ToolContext context) {
        return matching.ranking(ToolUsers.from(context), offerId).stream().limit(10).map(this::brief).toList();
    }

    @Tool(description = "Explique le score d'une candidature avec les preuves et les compétences manquantes")
    public MatchReport explainMatch(@ToolParam(description = "Identifiant de la candidature") Long applicationId,
                                    ToolContext context) {
        return matching.report(ToolUsers.from(context), applicationId);
    }

    @Tool(description = "Compare au moins deux candidatures d'une même offre")
    public List<CandidateScore> compareCandidates(
            @ToolParam(description = "Identifiants des candidatures") List<Long> applicationIds,
            ToolContext context) {
        return matching.compare(ToolUsers.from(context), applicationIds).stream().map(this::brief).toList();
    }

    @Tool(description = "Cherche dans les CV déjà analysés de l'entreprise les profils proches d'une offre")
    public List<SimilarCandidate> findSuitableCandidates(
            @ToolParam(description = "Identifiant de l'offre") Long offerId, ToolContext context) {
        return matching.talentPool(ToolUsers.from(context), offerId, 5);
    }

    private CandidateScore brief(MatchReport r) {
        return new CandidateScore(r.applicationId(), r.candidateName(), r.totalScore(),
                r.missingRequired(), r.explanation());
    }
}