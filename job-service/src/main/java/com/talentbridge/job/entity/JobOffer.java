package com.talentbridge.job.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.BatchSize;

@Entity
public class JobOffer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Company company;

    @Column(nullable = false)
    private String title;
    @Column(nullable = false, length = 5000)
    private String description;
    @Column(length = 5000)
    private String responsibilities;
    private String location;

    @Enumerated(EnumType.STRING)
    private ContractType contractType;
    @Enumerated(EnumType.STRING)
    private EducationLevel educationLevel;
    private int minExperienceYears;

    @ElementCollection
    @BatchSize(size = 50)
    private Set<String> requiredSkills = new HashSet<>();

    @ElementCollection
    @BatchSize(size = 50)
    private Set<String> preferredSkills = new HashSet<>();

    @Embedded
    private MatchingWeights weights = MatchingWeights.defaults();

    @Enumerated(EnumType.STRING)
    private OfferStatus status = OfferStatus.DRAFT;

    private Instant createdAt = Instant.now();
    private Instant publishedAt;

    protected JobOffer() {}
    public JobOffer(Company company) { this.company = company; }

    public void publish() { status = OfferStatus.PUBLISHED; publishedAt = Instant.now(); }
    public void archive() { status = OfferStatus.ARCHIVED; }
    public void restore() {
        status = publishedAt == null ? OfferStatus.DRAFT : OfferStatus.PUBLISHED;
    }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setResponsibilities(String responsibilities) { this.responsibilities = responsibilities; }
    public void setLocation(String location) { this.location = location; }
    public void setContractType(ContractType contractType) { this.contractType = contractType; }
    public void setEducationLevel(EducationLevel educationLevel) { this.educationLevel = educationLevel; }
    public void setMinExperienceYears(int years) { this.minExperienceYears = years; }
    public void setWeights(MatchingWeights weights) { this.weights = weights; }

    public void replaceSkills(Set<String> required, Set<String> preferred) {
        requiredSkills.clear();
        requiredSkills.addAll(required);
        preferredSkills.clear();
        preferredSkills.addAll(preferred);
    }

    public Long getId() { return id; }
    public Company getCompany() { return company; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getResponsibilities() { return responsibilities; }
    public String getLocation() { return location; }
    public ContractType getContractType() { return contractType; }
    public EducationLevel getEducationLevel() { return educationLevel; }
    public int getMinExperienceYears() { return minExperienceYears; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
    public Set<String> getPreferredSkills() { return preferredSkills; }
    public MatchingWeights getWeights() { return weights; }
    public OfferStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
}