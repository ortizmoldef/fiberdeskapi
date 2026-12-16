package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.LoginRequest;
import com.fiberdesk.api.dto.LoginResponse;
import com.fiberdesk.api.dto.RefreshTokenResponse;
import com.fiberdesk.api.entity.CompanyUser;
import com.fiberdesk.api.entity.User;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.UserRepository;
import com.fiberdesk.api.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final CompanyUserRepository companyUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    private final long expiration;
    private final long refreshExpiration;

    public AuthenticationService(
            UserRepository userRepository,
            CompanyUserRepository companyUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserService userService,
            RefreshTokenService refreshTokenService,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.refresh.expiration}") long refreshExpiration
    ) {
        this.userRepository = userRepository;
        this.companyUserRepository = companyUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.expiration = expiration;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Credenciales incorrectas.")
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new BadCredentialsException("Credenciales incorrectas.");
        }

        List<CompanyUser> activeCompanies =
                companyUserRepository.findByUserIdAndIsActiveTrue(
                        user.getId()
                );

        CompanyUser companyUser;

        if (request.companyId() != null) {
            companyUser = activeCompanies.stream()
                    .filter(association ->
                            association.getCompanyId().equals(
                                    request.companyId()
                            )
                    )
                    .findFirst()
                    .orElseThrow(() ->
                            new BadCredentialsException(
                                    "Credenciales incorrectas."
                            )
                    );
        } else {
            if (activeCompanies.size() != 1) {
                throw new IllegalArgumentException(
                        "El usuario debe tener exactamente una empresa activa para iniciar sesión sin seleccionar empresa."
                );
            }

            companyUser = activeCompanies.get(0);
        }

        Long companyId = companyUser.getCompanyId();

        String token = jwtService.generateToken(
                user.getEmail(),
                companyId
        );

        String refreshToken = refreshTokenService.createRefreshToken(
                user.getId(),
                companyId
        );

        return new LoginResponse(
                token,
                "Bearer",
                expiration,
                refreshToken,
                refreshExpiration,
                userService.getById(user.getId(), companyId)
        );
    }

    public RefreshTokenResponse refresh(String rawRefreshToken) {

        RefreshTokenService.RefreshSession session =
                refreshTokenService.refresh(rawRefreshToken);

        User user = userRepository.findById(session.userId())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "El usuario de esta sesión ya no existe."
                        )
                );

        String newAccessToken = jwtService.generateToken(
                user.getEmail(),
                session.companyId()
        );

        return new RefreshTokenResponse(
                newAccessToken,
                "Bearer",
                expiration,
                session.refreshToken(),
                refreshExpiration
        );
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }
}
