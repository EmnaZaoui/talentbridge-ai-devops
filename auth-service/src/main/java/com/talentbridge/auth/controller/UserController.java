package com.talentbridge.auth.controller;

import com.talentbridge.auth.dto.AuthDtos.*;
import com.talentbridge.auth.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final WorkspaceService workspaceService;

    public UserController(UserService userService, WorkspaceService workspaceService) {
        this.userService = userService;
        this.workspaceService = workspaceService;
    }

    @GetMapping("/me")
    public UserResponse me(Authentication auth) {
        return userService.profile(auth.getName());
    }

    @PutMapping("/me")
    public UserResponse update(Authentication auth, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(auth.getName(), request);
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> password(Authentication auth, @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(auth.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/company")
    @PreAuthorize("hasAuthority('RECRUITER')")
    public ResponseEntity<AuthResponse> createCompany(Authentication auth, @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workspaceService.createWorkspace(auth.getName(), request));
    }

    @PostMapping("/colleagues")
    @PreAuthorize("hasAuthority('RECRUITER')")
    public ResponseEntity<UserResponse> colleague(Authentication auth, @Valid @RequestBody ColleagueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workspaceService.addColleague(auth.getName(), request));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserResponse> all() {
        return userService.findAll();
    }

    @PatchMapping("/{id}/enabled")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponse enabled(Authentication auth, @PathVariable Long id, @RequestParam boolean value) {
        return userService.setEnabled(auth.getName(), id, value);
    }
}