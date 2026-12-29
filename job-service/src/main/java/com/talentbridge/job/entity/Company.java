package com.talentbridge.job.entity;

import jakarta.persistence.*;

@Entity
public class Company {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String name;
    @Column(length = 2000)
    private String description;
    private String website;
    private String location;
    @Column(unique = true, nullable = false)
    private Long ownerId;

    protected Company() {}
    public Company(Long ownerId) { this.ownerId = ownerId; }

    public void update(String name, String description, String website, String location) {
        this.name = name;
        this.description = description;
        this.website = website;
        this.location = location;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getWebsite() { return website; }
    public String getLocation() { return location; }
}