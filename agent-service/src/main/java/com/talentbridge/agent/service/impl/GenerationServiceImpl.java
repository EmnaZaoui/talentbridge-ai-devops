package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.client.*;
import com.talentbridge.agent.dto.AssistantDtos.*;
import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.agent.service.*;
import com.talentbridge.security.AuthenticatedUser;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class GenerationServiceImpl implements GenerationService {

    private final ChatClient chatClient;
    private final MatchingService matching;
    private final AssistantDataGateway data;
    private final PlatformGateway platform;

    public GenerationServiceImpl(ChatClient.Builder builder, MatchingService matching,
                                 AssistantDataGateway data, PlatformGateway platform) {
        this.chatClient = builder.build();
        this.matching = matching;
        this.data = data;
        this.platform = platform;
    }

    @Override
    public TextResponse jobDescription(JobDescriptionRequest r) {
        return generate("""
                Rédige une offre d'emploi claire et non discriminatoire : présentation, missions, profil.
                N'invente ni salaire, ni avantages, ni informations sur l'entreprise.
                """, "Poste : %s\nCompétences : %s\nExpérience : %d an(s)\nLieu : %s\nNotes : %s"
                .formatted(r.title(), String.join(", ", r.skills()), r.experienceYears(),
                        r.location(), r.notes()));
    }

    @Override
    public TextResponse interviewQuestions(AuthenticatedUser user, Long applicationId) {
        MatchReport report = matching.report(user, applicationId); // vérifie l'entreprise
        OfferData offer = platform.offer(data.application(applicationId).offerId());
        return generate("""
                Propose 8 questions d'entretien : techniques sur les compétences confirmées,
                vérification des compétences manquantes, et comportementales.
                Ne suppose rien sur le candidat au-delà des données. Aucune question discriminatoire.
                """, "Poste : %s\nConfirmées : %s\nNon trouvées : %s\nExpérience : %.1f an(s)"
                .formatted(offer.title(),
                        report.matched().stream().map(SkillMatch::skill).toList(),
                        report.missingRequired(), report.experienceYears()));
    }

    private TextResponse generate(String system, String input) {
        return new TextResponse(chatClient.prompt().system(system).user(input).call().content());
    }
}