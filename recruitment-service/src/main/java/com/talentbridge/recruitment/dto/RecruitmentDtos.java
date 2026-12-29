package com.talentbridge.recruitment.dto;

import com.talentbridge.recruitment.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;

public final class RecruitmentDtos {
    private RecruitmentDtos() {}

    public record ProfileRequest(@NotBlank String fullName, String phone, String location, String headline,
                                 @Size(max = 3000) String summary, Set<@NotBlank String> skills,
                                 List<@Valid Experience> experiences, List<@Valid Education> educations,
                                 List<@Valid Certification> certifications, List<@Valid Project> projects) {}

    public record ProfileResponse(Long userId, String email, String fullName, String phone, String location,
                                  String headline, String summary, List<String> skills,
                                  List<Experience> experiences, List<Education> educations,
                                  List<Certification> certifications, List<Project> projects) {}

    public record CvResponse(Long id, String fileName, String contentType, long size, Instant uploadedAt) {}

    public record ApplyRequest(@NotNull Long offerId, @NotNull Long cvId, @Size(max = 3000) String coverLetter) {}
    public record StatusRequest(@NotNull ApplicationStatus status, @Size(max = 255) String note) {}
    public record CommentRequest(@NotBlank @Size(max = 2000) String content) {}
    public record InterviewRequest(@NotNull @Future Instant scheduledAt, @NotNull InterviewType type,
                                   @NotBlank String locationOrLink) {}
    public record InterviewUpdate(@NotNull InterviewStatus status, @Size(max = 2000) String notes) {}

    public record HistoryResponse(ApplicationStatus status, String note, Instant changedAt) {}
    public record CommentResponse(Long id, Long authorId, String content, Instant createdAt) {}
    public record InterviewResponse(Long id, Instant scheduledAt, InterviewType type, String locationOrLink,
                                    InterviewStatus status, String notes) {}

    public record ApplicationResponse(Long id, Long offerId, String offerTitle, OfferSummary offer,
                                      Long candidateId, String candidateName, String candidateEmail,
                                      Long cvId, String coverLetter, ApplicationStatus status, Instant appliedAt,
                                      List<HistoryResponse> history, List<InterviewResponse> interviews,
                                      List<CommentResponse> comments) {}

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}