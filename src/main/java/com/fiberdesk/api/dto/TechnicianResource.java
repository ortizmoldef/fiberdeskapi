package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.User;

import java.time.LocalDateTime;

public record TechnicianResource(
        Long id,
        String name,
        String email,
        LocalDateTime createdAt
) { 

    public static TechnicianResource from(User user) {
        return new TechnicianResource(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
