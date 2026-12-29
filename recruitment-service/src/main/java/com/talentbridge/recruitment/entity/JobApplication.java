package com.talentbridge.recruitment.entity;

import com.talentbridge.recruitment.dto.OfferSummary;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"candidate_id", "offer_id"}))
public class JobApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "candidate_id")
    private CandidateProfile candidate;
    @ManyToOne(optional = false)
    private CvDocument cv;
    @Column(name = "offer_id", nullable = false)
    private Long offerId;
    @Column(nullable = false)
    private Long companyId;
    private String offerTitle;
    @Column(length = 3000)
    private String coverLetter;
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    private Instant appliedAt = Instant.now();

    @OneToMany(cascade = CascadeType.ALL) @JoinColumn(name = "application_id") @OrderBy("id")
    private List<StatusHistory> history = new ArrayList<>();
    @OneToMany(cascade = CascadeType.ALL) @JoinColumn(name = "application_id") @OrderBy("id")
    private List<RecruiterComment> comments = new ArrayList<>();
    @OneToMany(cascade = CascadeType.ALL) @JoinColumn(name = "application_id") @OrderBy("id")
    private List<Interview> interviews = new ArrayList<>();

    @Transient
    private OfferSummary offer;

    protected JobApplication() {}
    public JobApplication(CandidateProfile candidate, CvDocument cv, OfferSummary offer, String coverLetter) {
        this.candidate = candidate;
        this.cv = cv;
        this.offerId = offer.id();
        this.companyId = offer.companyId();
        this.offerTitle = offer.title();
        this.offer = offer;
        this.coverLetter = coverLetter;
        this.history.add(new StatusHistory(status, candidate.getUserId(), null));
    }

    public void moveTo(ApplicationStatus next, Long author, String note) {
        status = next;
        history.add(new StatusHistory(next, author, note));
    }

    public Long getId() { return id; }
    public CandidateProfile getCandidate() { return candidate; }
    public CvDocument getCv() { return cv; }
    public Long getOfferId() { return offerId; }
    public String getOfferTitle() { return offerTitle; }
    public String getCoverLetter() { return coverLetter; }
    public ApplicationStatus getStatus() { return status; }
    public Instant getAppliedAt() { return appliedAt; }
    public List<StatusHistory> getHistory() { return history; }
    public List<RecruiterComment> getComments() { return comments; }
    public List<Interview> getInterviews() { return interviews; }
    public OfferSummary getOffer() { return offer; }
    public void setOffer(OfferSummary offer) { this.offer = offer; }
}