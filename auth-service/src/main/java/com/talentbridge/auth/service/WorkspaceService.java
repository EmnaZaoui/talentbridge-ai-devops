package com.talentbridge.auth.service;

import com.talentbridge.auth.dto.AuthDtos.*;

public interface WorkspaceService {
    AuthResponse createWorkspace(String email, CompanyRequest request);
    UserResponse addColleague(String email, ColleagueRequest request);
}