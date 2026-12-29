package com.talentbridge.auth.mapper;

import com.talentbridge.auth.dto.AuthDtos.UserResponse;
import com.talentbridge.auth.entity.AppUser;

public interface UserMapper {
    UserResponse toResponse(AppUser user);
}