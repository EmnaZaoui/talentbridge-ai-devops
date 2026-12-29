package com.talentbridge.agent.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;

public final class AssistantDtos {
    private AssistantDtos() {}

    public record OfferItem(Long id, String title, String location, String status) {}
    public record OfferPage(List<OfferItem> content, int totalPages) {}
    public record InterviewView(Instant scheduledAt, String type, String status) {}
    public record ApplicationView(Long id, Long offerId, String offerTitle, String candidateName,
                                  String status, Instant appliedAt, List<InterviewView> interviews) {}
    public record ApplicationViewPage(List<ApplicationView> content, int totalPages) {}
    public record Statistics(int totalApplications, Map<String, Long> byStatus, long scheduledInterviews,
                             double shortlistRate, double acceptanceRate) {}
    public record CandidateScore(Long applicationId, String candidateName, double score,
                                 List<String> missingRequired, String explanation) {}
    public record JobDescriptionRequest(@NotBlank String title, @NotEmpty List<String> skills,
                                        @Min(0) int experienceYears, String location,
                                        @Size(max = 500) String notes) {}
    public record TextResponse(String text) {}
}