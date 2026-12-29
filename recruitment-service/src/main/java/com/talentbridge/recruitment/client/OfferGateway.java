package com.talentbridge.recruitment.client;

import com.talentbridge.recruitment.dto.OfferSummary;

public interface OfferGateway {
    OfferSummary require(Long offerId);        // opération critique : échoue
    OfferSummary findForDisplay(Long offerId); // affichage : mode dégradé
}