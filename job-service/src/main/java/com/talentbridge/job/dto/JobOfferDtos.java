package com.talentbridge.job.dto;

import com.talentbridge.job.entity.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class JobOfferDtos {
    private JobOfferDtos() {}

    public record OfferRequest(
            @NotBlank String title,
            @NotBlank @Size(max = 5000) String description,
            @Size(max = 5000) String responsibilities,
            @NotBlank String location,
            @NotNull ContractType contractType,
            @NotNull EducationLevel educationLevel,
            @Min(0) @Max(40) int minExperienceYears,
            @NotEmpty Set<@NotBlank String> requiredSkills,
            Set<@NotBlank String> preferredSkills) {}

    public record WeightsRequest(
            @Min(0) @Max(100) int requiredSkills,
            @Min(0) @Max(100) int preferredSkills,
            @Min(0) @Max(100) int experience,
            @Min(0) @Max(100) int education,
            @Min(0) @Max(100) int semantic) {}

    public record OfferFilter(String keyword, String location, ContractType contractType,
                              String skill, Integer maxExperience) {}

    public record OfferResponse(Long id, Long companyId, String companyName, String title, String description,
                                String responsibilities, String location, ContractType contractType,
                                EducationLevel educationLevel, int minExperienceYears,
                                List<String> requiredSkills, List<String> preferredSkills,
                                MatchingWeights weights, OfferStatus status,
                                Instant createdAt, Instant publishedAt) {}

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}