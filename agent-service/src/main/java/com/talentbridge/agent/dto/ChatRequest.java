package com.talentbridge.agent.dto;

import jakarta.validation.constraints.*;

public record ChatRequest(@NotBlank @Size(max = 2000) String message,
                          @Size(max = 50) String conversationId) {
}