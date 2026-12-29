package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class RecruiterComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long authorId;
    @Column(length = 2000)
    private String content;
    private Instant createdAt = Instant.now();

    protected RecruiterComment() {}
    public RecruiterComment(Long authorId, String content) { this.authorId = authorId; this.content = content; }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}