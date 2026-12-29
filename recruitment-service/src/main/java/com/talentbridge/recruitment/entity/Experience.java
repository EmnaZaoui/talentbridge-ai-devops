package com.talentbridge.recruitment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Embeddable
public record Experience(@NotBlank String title, @NotBlank String company, @NotNull LocalDate startDate,
                         LocalDate endDate, @Size(max = 2000) @Column(length = 2000) String description) {
}