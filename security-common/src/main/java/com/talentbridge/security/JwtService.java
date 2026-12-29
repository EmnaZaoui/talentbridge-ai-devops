package com.talentbridge.security;

import io.jsonwebtoken.Claims;

public interface JwtService {
    Claims extractAllClaims(String token);
}