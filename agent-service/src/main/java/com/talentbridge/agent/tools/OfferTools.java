package com.talentbridge.agent.tools;

import com.talentbridge.agent.client.*;
import com.talentbridge.agent.dto.AssistantDtos.OfferItem;
import com.talentbridge.agent.dto.MatchingDtos.OfferData;
import java.util.List;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class OfferTools implements AssistantTool {

    private final AssistantDataGateway data;
    private final PlatformGateway platform;

    public OfferTools(AssistantDataGateway data, PlatformGateway platform) {
        this.data = data;
        this.platform = platform;
    }

    @Tool(description = "Liste les offres d'emploi de l'entreprise de l'utilisateur, avec leur id et statut")
    public List<OfferItem> listMyOffers() {
        return data.myOffers();
    }

    @Tool(description = "Donne le détail d'une offre : description, compétences, expérience et critères")
    public OfferData getOfferDetails(@ToolParam(description = "Identifiant de l'offre") Long offerId,
                                     ToolContext context) {
        OfferData offer = platform.offer(offerId);
        if (!offer.companyId().equals(ToolUsers.from(context).companyId()))
            throw new IllegalArgumentException("Offre introuvable");
        return offer;
    }
}