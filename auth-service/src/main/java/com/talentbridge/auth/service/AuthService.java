package com.talentbridge.auth.service;

import com.talentbridge.auth.dto.AuthDtos.*;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}