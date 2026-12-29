package com.talentbridge.auth.entity;

import jakarta.persistence.*;

@Entity
public class AppRole {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private RoleName name;

    protected AppRole() {}
    public AppRole(RoleName name) { this.name = name; }
    public RoleName getName() { return name; }
}