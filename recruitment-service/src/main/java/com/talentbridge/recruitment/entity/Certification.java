package com.talentbridge.recruitment.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

@Embeddable
public record Certification(@NotBlank String name, String issuer, Integer obtainedYear) {
}