package com.talentbridge.auth.dto;

import com.talentbridge.auth.entity.RoleName;
import jakarta.validation.constraints.*;
import java.util.List;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 64) String password,
                                  @NotBlank String fullName, String phone, @NotNull RoleName role) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserResponse(Long id, String email, String fullName, String phone,
                               Long companyId, boolean enabled, List<String> roles) {}
    public record AuthResponse(String token, UserResponse user) {}
    public record UpdateProfileRequest(@NotBlank String fullName, String phone) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 8, max = 64) String newPassword) {}
    public record ColleagueRequest(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 64) String password,
                                   @NotBlank String fullName, String phone) {}
    public record CompanyRequest(@NotBlank String name, String description, String website, String location) {}
    public record CompanyResponse(Long id, String name) {}
}