package com.talentbridge.auth.service;

import com.talentbridge.auth.dto.AuthDtos.*;
import java.util.List;

public interface UserService {
    UserResponse profile(String email);
    UserResponse updateProfile(String email, UpdateProfileRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    List<UserResponse> findAll();
    UserResponse setEnabled(String adminEmail, Long id, boolean enabled);
}