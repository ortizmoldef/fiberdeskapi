package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.Role;

import java.time.LocalDateTime;

public record RoleResource(
        Long id,
        String name,
        String slug,
        String description,
        LocalDateTime createdAt
) {

    public static RoleResource from(Role role) {
        return new RoleResource(
                role.getId(),
                role.getName(),
                role.getSlug(),
                role.getDescription(),
                role.getCreatedAt()
        );
    }
}
