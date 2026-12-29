package com.talentbridge.auth.service.impl;

import com.talentbridge.auth.dto.AuthDtos.*;
import com.talentbridge.auth.entity.AppUser;
import com.talentbridge.auth.mapper.UserMapper;
import com.talentbridge.auth.repository.AppUserRepository;
import com.talentbridge.auth.service.UserService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;

    public UserServiceImpl(AppUserRepository users, PasswordEncoder encoder, UserMapper mapper) {
        this.users = users;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    private AppUser byEmail(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Override
    public UserResponse profile(String email) {
        return mapper.toResponse(byEmail(email));
    }

    @Override
    public UserResponse updateProfile(String email, UpdateProfileRequest r) {
        AppUser user = byEmail(email);
        user.updateProfile(r.fullName(), r.phone());
        return mapper.toResponse(user);
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest r) {
        AppUser user = byEmail(email);
        if (!encoder.matches(r.currentPassword(), user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe actuel incorrect");
        user.changePassword(encoder.encode(r.newPassword()));
    }

    @Override
    public List<UserResponse> findAll() {
        return users.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    public UserResponse setEnabled(String adminEmail, Long id, boolean enabled) {
        AppUser user = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (user.getEmail().equals(adminEmail))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de modifier votre propre statut");
        user.setEnabled(enabled);
        return mapper.toResponse(user);
    }
}