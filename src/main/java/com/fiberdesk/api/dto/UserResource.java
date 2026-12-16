package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.User;

import java.time.LocalDateTime;

public record UserResource(
        Long id,
        String name,
        String email,
        LocalDateTime createdAt,
        Long roleId,
        String role,
        Boolean active
) {

    public static UserResource from(
            User user,
            Long roleId,
            String role,
            Boolean active
    ) {
        return new UserResource(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                roleId,
                role,
                active
        );
    }
}