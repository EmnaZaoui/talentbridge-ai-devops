package com.talentbridge.security;

public record AuthenticatedUser(Long userId, String email, Long companyId) {
}