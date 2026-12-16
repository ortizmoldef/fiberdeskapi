package com.fiberdesk.api.dto;

public record LoginResponse(
        String token,
        String tokenType,
        Long expiresIn,
        String refreshToken,
        Long refreshExpiresIn,
        UserDetailResource user
) {
}