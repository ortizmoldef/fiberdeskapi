package com.fiberdesk.api.service;

import com.fiberdesk.api.entity.CompanyUser;
import com.fiberdesk.api.entity.PermissionRole;
import com.fiberdesk.api.entity.User;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.PermissionRepository;
import com.fiberdesk.api.repository.PermissionRoleRepository;
import com.fiberdesk.api.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorizationService {

    private final UserRepository userRepository;
    private final CompanyUserRepository companyUserRepository;
    private final PermissionRoleRepository permissionRoleRepository;
    private final PermissionRepository permissionRepository;

    public AuthorizationService(
            UserRepository userRepository,
            CompanyUserRepository companyUserRepository,
            PermissionRoleRepository permissionRoleRepository,
            PermissionRepository permissionRepository
    ) {
        this.userRepository = userRepository;
        this.companyUserRepository = companyUserRepository;
        this.permissionRoleRepository = permissionRoleRepository;
        this.permissionRepository = permissionRepository;
    }

    // Obtener los permisos del usuario en una empresa
    @Transactional(readOnly = true)
    public List<SimpleGrantedAuthority> getAuthorities(
            String email,
            Long companyId
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario del token no existe."
                        )
                );

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(
                        user.getId(),
                        companyId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no tiene acceso activo a esta empresa."
                        )
                );

        List<PermissionRole> assignments =
                permissionRoleRepository.findByRoleId(
                        companyUser.getRoleId()
                );

        return assignments.stream()
                .map(assignment -> permissionRepository
                        .findById(assignment.getPermissionId())
                        .orElse(null))
                .filter(permission -> permission != null)
                .map(permission ->
                        new SimpleGrantedAuthority(permission.getSlug())
                )
                .toList();
    }

    // Obtener el ID del usuario por su correo
    @Transactional(readOnly = true)
    public Long getUserId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no existe."
                        )
                )
                .getId();
    }
}