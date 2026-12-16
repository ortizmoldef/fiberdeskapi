package com.fiberdesk.api.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public AuthenticatedUser getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new IllegalStateException(
                    "No hay un usuario autenticado."
            );
        }

        return user;
    }

    public Long getCurrentCompanyId() {
        return getAuthenticatedUser().companyId();
    }

    public Long getCurrentUserId() {
        return getAuthenticatedUser().userId();
    }

    public String getCurrentUserEmail() {
        return getAuthenticatedUser().email();
    }

    public boolean hasPermission(String permission) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null &&
                authentication.isAuthenticated() &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals(permission)
                        );
    }
}
