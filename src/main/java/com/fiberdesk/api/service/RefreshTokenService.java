package com.fiberdesk.api.service;

import com.fiberdesk.api.entity.RefreshToken;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final CompanyUserRepository companyUserRepository;

    private final long expiration;
    private final long inactivity;
    private final long maxDuration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            CompanyUserRepository companyUserRepository,
            @Value("${jwt.refresh.expiration}") long expiration,
            @Value("${jwt.session.inactivity}") long inactivity,
            @Value("${jwt.session.max-duration}") long maxDuration
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.companyUserRepository = companyUserRepository;
        this.expiration = expiration;
        this.inactivity = inactivity;
        this.maxDuration = maxDuration;
    }

    @Transactional
    public String createRefreshToken(Long userId, Long companyId) {

        LocalDateTime now = LocalDateTime.now();
        String rawToken = generateSecureToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setCompanyId(companyId);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setCreatedAt(now);
        refreshToken.setLastUsedAt(now);
        refreshToken.setExpiresAt(
                now.plusNanos(expiration * 1_000_000)
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public RefreshSession refresh(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new BadCredentialsException(
                    "La sesión de renovación no es válida."
            );
        }

        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new BadCredentialsException(
                        "La sesión de renovación no es válida."
                ));

        LocalDateTime now = LocalDateTime.now();

        if (storedToken.getRevokedAt() != null
                || !storedToken.getExpiresAt().isAfter(now)
                || !storedToken.getLastUsedAt()
                .plusNanos(inactivity * 1_000_000).isAfter(now)
                || !storedToken.getCreatedAt()
                .plusNanos(maxDuration * 1_000_000).isAfter(now)) {

            storedToken.setRevokedAt(now);
            refreshTokenRepository.save(storedToken);

            throw new BadCredentialsException(
                    "La sesión ha caducado. Inicia sesión nuevamente."
            );
        }

        boolean activeCompanyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(
                        storedToken.getUserId(),
                        storedToken.getCompanyId()
                )
                .isPresent();

        if (!activeCompanyUser) {
            storedToken.setRevokedAt(now);
            refreshTokenRepository.save(storedToken);

            throw new BadCredentialsException(
                    "El usuario ya no tiene acceso a esta empresa."
            );
        }

        String newRawToken = generateSecureToken();

        storedToken.setTokenHash(hashToken(newRawToken));
        storedToken.setLastUsedAt(now);

        refreshTokenRepository.save(storedToken);

        return new RefreshSession(
                newRawToken,
                storedToken.getUserId(),
                storedToken.getCompanyId()
        );
    }

    @Transactional
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        refreshTokenRepository
                .findByTokenHash(hashToken(rawToken))
                .ifPresent(token -> {
                    if (token.getRevokedAt() == null) {
                        token.setRevokedAt(LocalDateTime.now());
                        refreshTokenRepository.save(token);
                    }
                });
    }

    @Transactional
    public void revokeAllByUserId(Long userId) {

        LocalDateTime now = LocalDateTime.now();

        refreshTokenRepository
                .findByUserIdAndRevokedAtIsNull(userId)
                .forEach(token -> token.setRevokedAt(now));
    }

    private String generateSecureToken() {

        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "No se pudo generar el hash del token.",
                    exception
            );
        }
    }

    public record RefreshSession(
            String refreshToken,
            Long userId,
            Long companyId
    ) {
    }
}
