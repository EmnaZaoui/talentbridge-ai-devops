package com.talentbridge.auth.security;

import com.talentbridge.auth.entity.AppUser;
import io.jsonwebtoken.Claims;

public interface JwtService {
    String generateToken(AppUser user);
    Claims extractAllClaims(String token);
}