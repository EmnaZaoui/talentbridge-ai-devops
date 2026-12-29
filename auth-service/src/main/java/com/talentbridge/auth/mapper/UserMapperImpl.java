package com.talentbridge.auth.mapper;

import com.talentbridge.auth.dto.AuthDtos.UserResponse;
import com.talentbridge.auth.entity.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapperImpl implements UserMapper {
    @Override
    public UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.getPhone(), u.getCompanyId(),
                u.isEnabled(), u.getRoles().stream().map(r -> r.getName().name()).toList());
    }
}