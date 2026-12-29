package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class StatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
    private Long changedBy;
    private String note;
    private Instant changedAt = Instant.now();

    protected StatusHistory() {}
    public StatusHistory(ApplicationStatus status, Long changedBy, String note) {
        this.status = status;
        this.changedBy = changedBy;
        this.note = note;
    }

    public ApplicationStatus getStatus() { return status; }
    public String getNote() { return note; }
    public Instant getChangedAt() { return changedAt; }
}