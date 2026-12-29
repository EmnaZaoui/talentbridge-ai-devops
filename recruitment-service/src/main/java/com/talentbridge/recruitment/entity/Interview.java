package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Interview {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant scheduledAt;
    @Enumerated(EnumType.STRING)
    private InterviewType type;
    private String locationOrLink;
    @Enumerated(EnumType.STRING)
    private InterviewStatus status = InterviewStatus.SCHEDULED;
    @Column(length = 2000)
    private String notes;

    protected Interview() {}
    public Interview(Instant scheduledAt, InterviewType type, String locationOrLink) {
        this.scheduledAt = scheduledAt;
        this.type = type;
        this.locationOrLink = locationOrLink;
    }

    public void update(InterviewStatus status, String notes) { this.status = status; this.notes = notes; }

    public Long getId() { return id; }
    public Instant getScheduledAt() { return scheduledAt; }
    public InterviewType getType() { return type; }
    public String getLocationOrLink() { return locationOrLink; }
    public InterviewStatus getStatus() { return status; }
    public String getNotes() { return notes; }
}