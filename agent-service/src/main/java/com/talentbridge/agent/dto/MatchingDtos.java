package com.talentbridge.agent.dto;

import java.time.LocalDate;
import java.util.List;

public final class MatchingDtos {
    private MatchingDtos() {}

    // Données reçues des autres services
    public record Weights(int requiredSkills, int preferredSkills, int experience, int education, int semantic) {}
    public record OfferData(Long id, Long companyId, String title, String description, String responsibilities,
                            String educationLevel, int minExperienceYears, List<String> requiredSkills,
                            List<String> preferredSkills, Weights weights) {}
    public record ApplicationData(Long id, Long cvId, String candidateName) {}
    public record ApplicationPage(List<ApplicationData> content, int totalPages) {}
    public record ProfileExperience(LocalDate startDate, LocalDate endDate) {}
    public record ProfileEducation(String level) {}
    public record CandidateData(List<String> skills, List<ProfileExperience> experiences,
                                List<ProfileEducation> educations) {}
    public record Dossier(CandidateData candidate, byte[] cv) {}

    // Extraction IA (dates au format AAAA-MM)
    public record CvExperience(String title, String company, String startDate, String endDate) {}
    public record CvData(List<String> skills, List<CvExperience> experiences, String educationLevel) {}
    public record AnalyzedCv(String text, CvData data) {}

    // Résultats
    public record SkillMatch(String skill, boolean required, String evidence) {}
    public record ScoreBreakdown(double requiredSkills, double preferredSkills, double experience,
                                 double education, double semantic) {}
    public record MatchReport(Long applicationId, String candidateName, double totalScore,
                              ScoreBreakdown breakdown, List<SkillMatch> matched,
                              List<String> missingRequired, List<String> missingPreferred,
                              List<String> detectedSkills, double experienceYears, String educationLevel,
                              String explanation) {}
    public record AnalysisResponse(List<MatchReport> ranking, List<String> failures) {}
    public record SimilarCandidate(Long applicationId, String candidateName, double similarity) {}
}