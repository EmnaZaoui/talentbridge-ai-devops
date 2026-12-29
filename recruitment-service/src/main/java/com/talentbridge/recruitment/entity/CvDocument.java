package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class CvDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String originalName;
    private String storedName;
    private String contentType;
    private long size;
    private Instant uploadedAt = Instant.now();

    protected CvDocument() {}
    public CvDocument(Long userId, String originalName, String storedName, String contentType, long size) {
        this.userId = userId;
        this.originalName = originalName;
        this.storedName = storedName;
        this.contentType = contentType;
        this.size = size;
    }

    public Long getId() { return id; }
    public String getOriginalName() { return originalName; }
    public String getStoredName() { return storedName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public Instant getUploadedAt() { return uploadedAt; }
}