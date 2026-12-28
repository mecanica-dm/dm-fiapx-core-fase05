package com.fiapx.core.user.adapter.in.api.dto;

import com.fiapx.core.user.domain.model.User;

import java.time.ZonedDateTime;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, ZonedDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
