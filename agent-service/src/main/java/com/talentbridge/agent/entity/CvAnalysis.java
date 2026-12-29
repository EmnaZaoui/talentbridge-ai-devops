package com.talentbridge.agent.entity;

import jakarta.persistence.*;

@Entity
public class CvAnalysis {
    @Id
    private Long cvId;
    @Column(columnDefinition = "text")
    private String text;
    @Column(columnDefinition = "text")
    private String data;

    protected CvAnalysis() {}
    public CvAnalysis(Long cvId, String text, String data) {
        this.cvId = cvId;
        this.text = text;
        this.data = data;
    }

    public String getText() { return text; }
    public String getData() { return data; }
}