package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.ChangePasswordRequest;
import com.fiberdesk.api.dto.CurrentUserResponse;
import com.fiberdesk.api.dto.LoginRequest;
import com.fiberdesk.api.dto.LoginResponse;
import com.fiberdesk.api.dto.RefreshTokenRequest;
import com.fiberdesk.api.dto.RefreshTokenResponse;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.AuthenticationService;
import com.fiberdesk.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final SecurityUtils securityUtils;

    public AuthenticationController(
            AuthenticationService authenticationService,
            UserService userService,
            SecurityUtils securityUtils
    ) {
        this.authenticationService = authenticationService;
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                authenticationService.login(request)
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ResponseEntity.ok(
                authenticationService.refresh(request.refreshToken())
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        authenticationService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me() {

        Long userId = securityUtils.getCurrentUserId();
        Long companyId = securityUtils.getCurrentCompanyId();

        var user = userService.getById(userId, companyId);

        var permissions = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        return ResponseEntity.ok(
                new CurrentUserResponse(user, permissions)
        );
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authenticationService.changePassword(request);
        return ResponseEntity.noContent().build();
    }
}
