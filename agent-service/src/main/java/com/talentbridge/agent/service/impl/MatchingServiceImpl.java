package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.client.PlatformGateway;
import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.agent.entity.*;
import com.talentbridge.agent.repository.*;
import com.talentbridge.agent.service.*;
import com.talentbridge.security.AuthenticatedUser;
import java.util.*;
import org.slf4j.*;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class MatchingServiceImpl implements MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingServiceImpl.class);

    private final PlatformGateway platform;
    private final TextExtractor extractor;
    private final CvStructurer structurer;
    private final ScoringEngine scoring;
    private final EmbeddingModel embeddings;
    private final EmbeddingStore store;
    private final CvAnalysisRepository analyses;
    private final MatchResultRepository results;
    private final JsonMapper json;

    public MatchingServiceImpl(PlatformGateway platform, TextExtractor extractor, CvStructurer structurer,
                               ScoringEngine scoring, EmbeddingModel embeddings, EmbeddingStore store,
                               CvAnalysisRepository analyses, MatchResultRepository results, JsonMapper json) {
        this.platform = platform;
        this.extractor = extractor;
        this.structurer = structurer;
        this.scoring = scoring;
        this.embeddings = embeddings;
        this.store = store;
        this.analyses = analyses;
        this.results = results;
        this.json = json;
    }

    @Override
    public AnalysisResponse analyze(AuthenticatedUser user, Long offerId) {
        OfferData offer = ownedOffer(user, offerId);
        float[] offerVector = embed(offerText(offer));
        List<String> failures = new ArrayList<>();

        for (ApplicationData application : platform.applications(offerId)) {
            try {
                Dossier dossier = platform.dossier(application.id());
                AnalyzedCv cv = analyzeCv(application.cvId(), dossier.cv());
                store.save(application.id(), user.companyId(), application.candidateName(), embed(cv.text()));
                MatchReport report = scoring.evaluate(application, offer, dossier.candidate(), cv,
                        store.similarity(application.id(), offerVector));
                results.save(new MatchResult(application.id(), offerId, user.companyId(),
                        report.totalScore(), json.writeValueAsString(report)));
            } catch (RuntimeException e) { // un CV défectueux ne bloque pas les autres
                log.warn("Analyse impossible pour la candidature {}", application.id(), e);
                failures.add("Candidature " + application.id() + " non analysée");
            }
        }
        return new AnalysisResponse(ranking(user, offerId), failures);
    }

    @Override
    public List<MatchReport> ranking(AuthenticatedUser user, Long offerId) {
        return results.findByOfferIdAndCompanyIdOrderByScoreDesc(offerId, user.companyId())
                .stream().map(this::read).toList();
    }

    @Override
    public MatchReport report(AuthenticatedUser user, Long applicationId) {
        return read(owned(user, applicationId));
    }

    @Override
    public List<MatchReport> compare(AuthenticatedUser user, List<Long> ids) {
        List<MatchResult> selected = ids.stream().distinct().map(id -> owned(user, id)).toList();
        if (selected.size() < 2 || selected.stream().map(MatchResult::getOfferId).distinct().count() != 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Choisissez au moins deux candidatures de la même offre");
        return selected.stream().map(this::read)
                .sorted(Comparator.comparingDouble(MatchReport::totalScore).reversed()).toList();
    }

    @Override
    public List<SimilarCandidate> talentPool(AuthenticatedUser user, Long offerId, int limit) {
        float[] query = embed(offerText(ownedOffer(user, offerId)));
        return store.search(user.companyId(), query, Math.clamp(limit, 1, 20));
    }

    // L'extraction IA est mise en cache : un CV n'est structuré qu'une fois
    private AnalyzedCv analyzeCv(Long cvId, byte[] file) {
        Optional<CvAnalysis> cached = analyses.findById(cvId);
        if (cached.isPresent())
            return new AnalyzedCv(cached.get().getText(),
                    json.readValue(cached.get().getData(), CvData.class));
        String text = extractor.extract(file);
        CvData data = structurer.structure(text);
        analyses.save(new CvAnalysis(cvId, text, json.writeValueAsString(data)));
        return new AnalyzedCv(text, data);
    }

    private OfferData ownedOffer(AuthenticatedUser user, Long offerId) {
        OfferData offer = platform.offer(offerId);
        // une offre publiée est visible de tous : on vérifie donc le propriétaire
        if (!offer.companyId().equals(user.companyId()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable");
        return offer;
    }

    private MatchResult owned(AuthenticatedUser user, Long applicationId) {
        return results.findByApplicationIdAndCompanyId(applicationId, user.companyId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Analyse introuvable"));
    }

    private float[] embed(String text) {
        return embeddings.embed(text.substring(0, Math.min(text.length(), 6_000)));
    }

    private String offerText(OfferData o) {
        return String.join("\n", o.title(), o.description(),
                Objects.toString(o.responsibilities(), ""),
                "Compétences : " + String.join(", ", o.requiredSkills()),
                String.join(", ", o.preferredSkills()));
    }

    private MatchReport read(MatchResult result) {
        return json.readValue(result.getReport(), MatchReport.class);
    }
}