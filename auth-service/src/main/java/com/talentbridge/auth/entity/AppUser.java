package com.talentbridge.auth.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String fullName;
    private String phone;
    private Long companyId;
    private boolean enabled = true;
    @ManyToMany(fetch = FetchType.EAGER)
    private Set<AppRole> roles = new HashSet<>();

    protected AppUser() {}

    public AppUser(String email, String password, String fullName, String phone, AppRole role) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.roles.add(role);
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public Long getCompanyId() { return companyId; }
    public boolean isEnabled() { return enabled; }
    public Set<AppRole> getRoles() { return roles; }

    public void updateProfile(String fullName, String phone) { this.fullName = fullName; this.phone = phone; }
    public void changePassword(String hash) { this.password = hash; }
    public void assignCompany(Long companyId) { this.companyId = companyId; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}