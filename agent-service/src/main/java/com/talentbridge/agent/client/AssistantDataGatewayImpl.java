package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.AssistantDtos.*;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AssistantDataGatewayImpl implements AssistantDataGateway {

    private final OfferQueryClient offers;
    private final ApplicationQueryClient applications;

    public AssistantDataGatewayImpl(OfferQueryClient offers, ApplicationQueryClient applications) {
        this.offers = offers;
        this.applications = applications;
    }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "offersFallback")
    public List<OfferItem> myOffers() {
        return offers.mine(0, 50).content();
    }

    @Override
    @CircuitBreaker(name = "recruitmentService", fallbackMethod = "applicationsFallback")
    public List<ApplicationView> applications(Long offerId) {
        List<ApplicationView> all = new ArrayList<>();
        ApplicationViewPage page;
        int number = 0;
        do {
            page = applications.search(offerId, number++, 50);
            all.addAll(page.content());
        } while (number < page.totalPages());
        return all;
    }

    @Override
    @CircuitBreaker(name = "recruitmentService", fallbackMethod = "applicationFallback")
    public ApplicationView application(Long id) {
        return applications.one(id);
    }

    private List<OfferItem> offersFallback(Throwable e) { throw translate(e); }
    private List<ApplicationView> applicationsFallback(Long id, Throwable e) { throw translate(e); }
    private ApplicationView applicationFallback(Long id, Throwable e) { throw translate(e); }

    private ResponseStatusException translate(Throwable e) {
        if (e instanceof FeignException.FeignClientException client)
            return new ResponseStatusException(HttpStatus.valueOf(client.status()), "Donnée inaccessible");
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service momentanément indisponible");
    }
}