package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.MatchingDtos.*;
import java.util.List;

public interface PlatformGateway {
    OfferData offer(Long offerId);
    List<ApplicationData> applications(Long offerId);
    Dossier dossier(Long applicationId);
}