package com.fiberdesk.api.dto;

public record RefreshTokenResponse(
        String token,
        String tokenType,
        Long expiresIn,
        String refreshToken,
        Long refreshExpiresIn
) {
}
