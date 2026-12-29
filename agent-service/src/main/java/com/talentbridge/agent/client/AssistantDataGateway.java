package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.AssistantDtos.*;
import java.util.List;

public interface AssistantDataGateway {
    List<OfferItem> myOffers();
    List<ApplicationView> applications(Long offerId);
    ApplicationView application(Long id);
}