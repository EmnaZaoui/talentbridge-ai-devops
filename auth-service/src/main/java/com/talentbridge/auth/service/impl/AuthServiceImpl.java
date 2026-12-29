package com.talentbridge.auth.service.impl;

import com.talentbridge.auth.dto.AuthDtos.*;
import com.talentbridge.auth.entity.*;
import com.talentbridge.auth.mapper.UserMapper;
import com.talentbridge.auth.repository.*;
import com.talentbridge.auth.security.JwtService;
import com.talentbridge.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository users;
    private final AppRoleRepository roles;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserMapper mapper;

    public AuthServiceImpl(AppUserRepository users, AppRoleRepository roles, PasswordEncoder encoder,
                           AuthenticationManager authManager, JwtService jwtService, UserMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Override
    public AuthResponse register(RegisterRequest r) {
        if (r.role() == RoleName.ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inscription ADMIN interdite");
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email déjà utilisé");
        AppRole role = roles.findByName(r.role()).orElseThrow();
        AppUser user = users.save(new AppUser(email, encoder.encode(r.password()), r.fullName(), r.phone(), role));
        return new AuthResponse(jwtService.generateToken(user), mapper.toResponse(user));
    }

    @Override
    public AuthResponse login(LoginRequest r) {
        String email = r.email().toLowerCase();
        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, r.password()));
        AppUser user = users.findByEmail(email).orElseThrow();
        return new AuthResponse(jwtService.generateToken(user), mapper.toResponse(user));
    }
}