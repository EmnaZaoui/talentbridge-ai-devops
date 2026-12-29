package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class CandidateProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private Long userId;
    @Column(nullable = false)
    private String email;
    private String fullName;
    private String phone;
    private String location;
    private String headline;
    @Column(length = 3000)
    private String summary;

    @ElementCollection private Set<String> skills = new HashSet<>();
    @ElementCollection private List<Experience> experiences = new ArrayList<>();
    @ElementCollection private List<Education> educations = new ArrayList<>();
    @ElementCollection private List<Certification> certifications = new ArrayList<>();
    @ElementCollection private List<Project> projects = new ArrayList<>();

    protected CandidateProfile() {}
    public CandidateProfile(Long userId, String email) { this.userId = userId; this.email = email; }

    public void updateIdentity(String fullName, String phone, String location, String headline, String summary) {
        this.fullName = fullName;
        this.phone = phone;
        this.location = location;
        this.headline = headline;
        this.summary = summary;
    }

    public void replaceDetails(Set<String> skills, List<Experience> experiences, List<Education> educations,
                               List<Certification> certifications, List<Project> projects) {
        replace(this.skills, skills);
        replace(this.experiences, experiences);
        replace(this.educations, educations);
        replace(this.certifications, certifications);
        replace(this.projects, projects);
    }

    private <T> void replace(Collection<T> target, Collection<T> source) {
        target.clear();
        if (source != null) target.addAll(source);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public Set<String> getSkills() { return skills; }
    public List<Experience> getExperiences() { return experiences; }
    public List<Education> getEducations() { return educations; }
    public List<Certification> getCertifications() { return certifications; }
    public List<Project> getProjects() { return projects; }
}