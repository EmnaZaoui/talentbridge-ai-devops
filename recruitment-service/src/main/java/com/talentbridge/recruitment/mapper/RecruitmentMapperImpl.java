package com.talentbridge.recruitment.mapper;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.*;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RecruitmentMapperImpl implements RecruitmentMapper {

    @Override
    public ProfileResponse toProfile(CandidateProfile p) {
        return new ProfileResponse(p.getUserId(), p.getEmail(), p.getFullName(), p.getPhone(), p.getLocation(),
                p.getHeadline(), p.getSummary(), p.getSkills().stream().sorted().toList(),
                List.copyOf(p.getExperiences()), List.copyOf(p.getEducations()),
                List.copyOf(p.getCertifications()), List.copyOf(p.getProjects()));
    }

    @Override
    public CvResponse toCv(CvDocument c) {
        return new CvResponse(c.getId(), c.getOriginalName(), c.getContentType(), c.getSize(), c.getUploadedAt());
    }

    @Override
    public ApplicationResponse toApplication(JobApplication a, boolean recruiter) {
        var history = a.getHistory().stream().map(h -> new HistoryResponse(h.getStatus(),
                recruiter ? h.getNote() : null, h.getChangedAt())).toList();
        var interviews = a.getInterviews().stream().map(i -> new InterviewResponse(i.getId(), i.getScheduledAt(),
                i.getType(), i.getLocationOrLink(), i.getStatus(), recruiter ? i.getNotes() : null)).toList();
        List<CommentResponse> comments = recruiter
                ? a.getComments().stream().map(c -> new CommentResponse(c.getId(), c.getAuthorId(),
                c.getContent(), c.getCreatedAt())).toList()
                : List.of();
        CandidateProfile c = a.getCandidate();
        return new ApplicationResponse(a.getId(), a.getOfferId(), a.getOfferTitle(), a.getOffer(), c.getUserId(),
                c.getFullName(), c.getEmail(), a.getCv().getId(), a.getCoverLetter(), a.getStatus(),
                a.getAppliedAt(), history, interviews, comments);
    }
}