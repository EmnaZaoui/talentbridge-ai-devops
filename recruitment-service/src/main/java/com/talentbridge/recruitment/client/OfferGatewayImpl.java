package com.talentbridge.recruitment.client;

import com.talentbridge.recruitment.dto.OfferSummary;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OfferGatewayImpl implements OfferGateway {

    private final JobClient client;

    public OfferGatewayImpl(JobClient client) { this.client = client; }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "requireFallback")
    public OfferSummary require(Long offerId) {
        return client.getOffer(offerId);
    }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "displayFallback")
    public OfferSummary findForDisplay(Long offerId) {
        return client.getOffer(offerId);
    }

    private OfferSummary requireFallback(Long offerId, FeignException.NotFound e) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable");
    }

    private OfferSummary requireFallback(Long offerId, Throwable e) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "job-service indisponible");
    }

    private OfferSummary displayFallback(Long offerId, Throwable e) {
        return new OfferSummary(offerId, null, null, null, null, "UNAVAILABLE");
    }
}