package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Embeddable
public record Project(@NotBlank String name,
                      @Size(max = 2000) @Column(length = 2000) String description, String url) {
}