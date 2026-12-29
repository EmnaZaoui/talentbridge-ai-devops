package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.dto.MatchingDtos.*;
import com.talentbridge.agent.service.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class WeightedScoringEngine implements ScoringEngine {

    // ingénieur et master : même niveau (bac+5)
    private static final Map<String, Integer> LEVELS = Map.of("NONE", 0, "BAC", 1, "BTS", 2,
            "LICENCE", 3, "ENGINEER", 4, "MASTER", 4, "DOCTORATE", 5);

    private final SkillMatcher matcher;

    public WeightedScoringEngine(SkillMatcher matcher) { this.matcher = matcher; }

    @Override
    public MatchReport evaluate(ApplicationData application, OfferData offer, CandidateData candidate,
                                AnalyzedCv cv, double similarity) {
        Set<String> declared = new HashSet<>();
        orEmpty(candidate.skills()).forEach(s -> declared.add(matcher.normalize(s)));

        List<SkillMatch> matched = new ArrayList<>();
        List<String> missingRequired = match(offer.requiredSkills(), true, declared, cv.text(), matched);
        List<String> missingPreferred = match(offer.preferredSkills(), false, declared, cv.text(), matched);

        double years = Math.max(profileYears(candidate), cvYears(cv));
        String level = bestLevel(candidate, cv.data());

        int wanted = LEVELS.getOrDefault(offer.educationLevel(), 0);
        ScoreBreakdown scores = new ScoreBreakdown(
                ratio(offer.requiredSkills(), missingRequired),
                ratio(offer.preferredSkills(), missingPreferred),
                offer.minExperienceYears() == 0 ? 100
                        : round(Math.min(1, years / offer.minExperienceYears()) * 100),
                wanted == 0 ? 100 : round(Math.min(1, LEVELS.get(level) / (double) wanted) * 100),
                round(Math.clamp(similarity, 0, 1) * 100));

        Weights w = offer.weights();
        double total = round((scores.requiredSkills() * w.requiredSkills()
                + scores.preferredSkills() * w.preferredSkills()
                + scores.experience() * w.experience()
                + scores.education() * w.education()
                + scores.semantic() * w.semantic()) / 100);

        List<String> detected = orEmpty(cv.data().skills()).stream()
                .filter(s -> matcher.findEvidence(s, cv.text()).isPresent()) // anti-hallucination
                .map(matcher::normalize).distinct().sorted().toList();

        String explanation = "Score %.1f/100. Compétences requises : %d sur %d. Expérience : %.1f an(s) pour %d demandé(s). Niveau : %s. Manquantes : %s."
                .formatted(total, offer.requiredSkills().size() - missingRequired.size(),
                        offer.requiredSkills().size(), years, offer.minExperienceYears(), level,
                        missingRequired.isEmpty() ? "aucune" : String.join(", ", missingRequired));

        return new MatchReport(application.id(), application.candidateName(), total, scores, matched,
                missingRequired, missingPreferred, detected, round(years), level, explanation);
    }

    private List<String> match(List<String> skills, boolean required, Set<String> declared,
                               String text, List<SkillMatch> matched) {
        List<String> missing = new ArrayList<>();
        for (String skill : orEmpty(skills)) {
            Optional<String> evidence = matcher.findEvidence(skill, text);
            if (evidence.isEmpty() && declared.contains(matcher.normalize(skill)))
                evidence = Optional.of("Déclarée dans le profil");
            evidence.ifPresentOrElse(e -> matched.add(new SkillMatch(skill, required, e)),
                    () -> missing.add(skill));
        }
        return missing;
    }

    private double profileYears(CandidateData candidate) {
        Set<YearMonth> months = new HashSet<>();
        orEmpty(candidate.experiences()).forEach(e -> addMonths(months, YearMonth.from(e.startDate()),
                e.endDate() == null ? YearMonth.now() : YearMonth.from(e.endDate())));
        return months.size() / 12.0;
    }

    private double cvYears(AnalyzedCv cv) {
        Set<YearMonth> months = new HashSet<>(); // les chevauchements ne comptent qu'une fois
        for (CvExperience e : orEmpty(cv.data().experiences())) {
            YearMonth start = parse(e.startDate());
            if (start == null || !cv.text().contains(String.valueOf(start.getYear()))) continue;
            YearMonth end = parse(e.endDate());
            addMonths(months, start, end == null ? YearMonth.now() : end);
        }
        return months.size() / 12.0;
    }

    private void addMonths(Set<YearMonth> months, YearMonth start, YearMonth end) {
        if (start.getYear() < 1960) return;
        YearMonth last = end.isAfter(YearMonth.now()) ? YearMonth.now() : end;
        for (YearMonth m = start; m.isBefore(last); m = m.plusMonths(1)) months.add(m);
    }

    private YearMonth parse(String value) {
        try {
            return value == null || value.isBlank() ? null : YearMonth.parse(value);
        } catch (DateTimeException e) {
            return null;
        }
    }

    private String bestLevel(CandidateData candidate, CvData data) {
        List<String> levels = new ArrayList<>();
        orEmpty(candidate.educations()).forEach(e -> levels.add(e.level()));
        levels.add(data.educationLevel());
        return levels.stream().filter(l -> l != null && LEVELS.containsKey(l))
                .max(Comparator.comparing(LEVELS::get)).orElse("NONE");
    }

    private double ratio(List<String> wanted, List<String> missing) {
        int total = orEmpty(wanted).size();
        return total == 0 ? 100 : round((total - missing.size()) * 100.0 / total);
    }

    private double round(double value) { return Math.round(value * 10) / 10.0; }

    private <T> List<T> orEmpty(List<T> list) { return list == null ? List.of() : list; }
}