package com.talentbridge.job.dto;

import jakarta.validation.constraints.*;

public record CompanyRequest(@NotBlank String name, @Size(max = 2000) String description,
                             String website, String location) {
}