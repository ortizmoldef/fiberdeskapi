package com.fiberdesk.api.security;

public record AuthenticatedUser(
        Long userId,
        String email,
        Long companyId
) {}