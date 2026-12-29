package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Embeddable
public record Education(@NotNull @Enumerated(EnumType.STRING) EducationLevel level, @NotBlank String school,
                        String field, Integer graduationYear) {
}