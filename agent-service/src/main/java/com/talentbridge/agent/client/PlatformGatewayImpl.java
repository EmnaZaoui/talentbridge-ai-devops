package com.talentbridge.agent.client;

import com.talentbridge.agent.dto.MatchingDtos.*;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PlatformGatewayImpl implements PlatformGateway {

    private final JobClient jobs;
    private final RecruitmentClient recruitment;

    public PlatformGatewayImpl(JobClient jobs, RecruitmentClient recruitment) {
        this.jobs = jobs;
        this.recruitment = recruitment;
    }

    @Override
    @CircuitBreaker(name = "jobService", fallbackMethod = "offerFallback")
    public OfferData offer(Long offerId) {
        return jobs.offer(offerId);
    }

    @Override
    @CircuitBreaker(name = "recruitmentService", fallbackMethod = "applicationsFallback")
    public List<ApplicationData> applications(Long offerId) {
        List<ApplicationData> all = new ArrayList<>();
        ApplicationPage page;
        int number = 0;
        do {
            page = recruitment.applications(offerId, number++, 50);
            all.addAll(page.content());
        } while (number < page.totalPages());
        return all;
    }

    @Override
    @CircuitBreaker(name = "recruitmentService", fallbackMethod = "dossierFallback")
    public Dossier dossier(Long applicationId) {
        return new Dossier(recruitment.candidate(applicationId), recruitment.cv(applicationId).getBody());
    }

    private OfferData offerFallback(Long id, Throwable e) { throw translate(e); }
    private List<ApplicationData> applicationsFallback(Long id, Throwable e) { throw translate(e); }
    private Dossier dossierFallback(Long id, Throwable e) { throw translate(e); }

    private ResponseStatusException translate(Throwable e) {
        if (e instanceof FeignException.FeignClientException client)
            return new ResponseStatusException(HttpStatus.valueOf(client.status()), "Requête refusée");
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service momentanément indisponible");
    }
}