package com.talentbridge.agent.entity;

import jakarta.persistence.*;

@Entity
public class MatchResult {
    @Id
    private Long applicationId;
    private Long offerId;
    private Long companyId;
    private double score;
    @Column(columnDefinition = "text")
    private String report;

    protected MatchResult() {}
    public MatchResult(Long applicationId, Long offerId, Long companyId, double score, String report) {
        this.applicationId = applicationId;
        this.offerId = offerId;
        this.companyId = companyId;
        this.score = score;
        this.report = report;
    }

    public Long getOfferId() { return offerId; }
    public String getReport() { return report; }
}