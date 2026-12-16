
package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.CreateUserRequest;
import com.fiberdesk.api.dto.RoleResource;
import com.fiberdesk.api.dto.UpdateUserRequest;
import com.fiberdesk.api.dto.UserCompanyResource;
import com.fiberdesk.api.dto.UserDetailResource;
import com.fiberdesk.api.dto.UserResource;
import com.fiberdesk.api.entity.CompanyUser;
import com.fiberdesk.api.entity.Role;
import com.fiberdesk.api.entity.User;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.RoleRepository;
import com.fiberdesk.api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final CompanyUserRepository companyUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(
            UserRepository userRepository,
            CompanyUserRepository companyUserRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.companyUserRepository = companyUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    // Obtener usuarios paginados de una empresa, activos e inactivos.
    public Page<UserResource> getAllByCompany(
            Long companyId,
            Pageable pageable
    ) {
        return userRepository
                .findUsersByCompany(companyId, pageable)
                .map(user -> toUserResource(user, companyId));
    }

    // Obtener un usuario activo por ID dentro de una empresa.
    public UserDetailResource getById(Long userId, Long companyId) {

        User user = userRepository
                .findUserByIdAndCompany(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        Role role = roleRepository.findById(companyUser.getRoleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rol no encontrado.")
                );

        return new UserDetailResource(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                new UserCompanyResource(
                        companyUser.getCompanyId(),
                        companyUser.getUserId(),
                        RoleResource.from(role),
                        companyUser.getIsActive()
                )
        );
    }

    // Buscar usuarios por nombre, activos e inactivos.
    public Page<UserResource> searchByName(
            Long companyId,
            String name,
            Pageable pageable
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de búsqueda no puede estar vacío."
            );
        }

        return userRepository
                .searchUsersByName(companyId, name.trim(), pageable)
                .map(user -> toUserResource(user, companyId));
    }

    // Buscar usuarios por correo, activos e inactivos.
    public Page<UserResource> searchByEmail(
            Long companyId,
            String email,
            Pageable pageable
    ) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electrónico de búsqueda no puede estar vacío."
            );
        }

        return userRepository
                .searchUsersByEmail(companyId, email.trim(), pageable)
                .map(user -> toUserResource(user, companyId));
    }

    // Construir el recurso completo de un usuario.
    private UserResource toUserResource(User user, Long companyId) {

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyId(user.getId(), companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        Role role = roleRepository.findById(companyUser.getRoleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rol no encontrado.")
                );

        return UserResource.from(
                user,
                role.getId(),
                role.getSlug(),
                companyUser.getIsActive()
        );
    }

    // Crear un usuario y asociarlo a una empresa.
    @Transactional
    public UserDetailResource create(
            Long companyId,
            CreateUserRequest request
    ) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario registrado con ese correo electrónico."
            );
        }

        Role role = getAllowedRole(request.roleId());

        LocalDateTime now = LocalDateTime.now();

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        User savedUser = userRepository.save(user);

        CompanyUser companyUser = new CompanyUser();
        companyUser.setCompanyId(companyId);
        companyUser.setUserId(savedUser.getId());
        companyUser.setRoleId(role.getId());
        companyUser.setIsActive(true);
        companyUser.setCreatedAt(now);
        companyUser.setUpdatedAt(now);

        companyUserRepository.save(companyUser);

        auditService.log(
                "created",
                "users",
                "Se ha creado el usuario " + savedUser.getName() + ".",
                "User",
                savedUser.getId(),
                null,
                getUserValues(savedUser, companyUser, role)
        );

        return new UserDetailResource(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getCreatedAt(),
                new UserCompanyResource(
                        companyUser.getCompanyId(),
                        companyUser.getUserId(),
                        RoleResource.from(role),
                        companyUser.getIsActive()
                )
        );
    }

    // Actualizar un usuario dentro de una empresa.
    @Transactional
    public UserDetailResource update(
            Long userId,
            Long companyId,
            UpdateUserRequest request
    ) {
        User user = userRepository
                .findUserByIdAndCompany(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        Map<String, Object> oldValues =
                getUserValues(user, companyUser, null);

        Role oldRole = roleRepository.findById(companyUser.getRoleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rol no encontrado.")
                );

        oldValues.put("role", oldRole.getName());

        String email = request.email().trim().toLowerCase();

        userRepository.findByEmail(email)
                .filter(existingUser ->
                        !existingUser.getId().equals(userId)
                )
                .ifPresent(existingUser -> {
                    throw new IllegalArgumentException(
                            "Ya existe otro usuario registrado con ese correo electrónico."
                    );
                });

        Role role = getAllowedRole(request.roleId());

        LocalDateTime now = LocalDateTime.now();

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setUpdatedAt(now);

        companyUser.setRoleId(role.getId());
        companyUser.setUpdatedAt(now);

        User updatedUser = userRepository.save(user);
        companyUserRepository.save(companyUser);

        Map<String, Object> newValues =
                getUserValues(updatedUser, companyUser, null);

        newValues.put("role", role.getName());

        auditService.log(
                "updated",
                "users",
                "Se ha actualizado el usuario " + updatedUser.getName() + ".",
                "User",
                updatedUser.getId(),
                oldValues,
                newValues
        );

        return new UserDetailResource(
                updatedUser.getId(),
                updatedUser.getName(),
                updatedUser.getEmail(),
                updatedUser.getCreatedAt(),
                new UserCompanyResource(
                        companyUser.getCompanyId(),
                        companyUser.getUserId(),
                        RoleResource.from(role),
                        companyUser.getIsActive()
                )
        );
    }

    // Desactivar un usuario dentro de una empresa.
    @Transactional
    public void deactivate(Long userId, Long companyId) {

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("isActive", true);

        companyUser.setIsActive(false);
        companyUser.setUpdatedAt(LocalDateTime.now());

        companyUserRepository.save(companyUser);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("isActive", false);

        auditService.log(
                "deactivated",
                "users",
                "Se ha desactivado el usuario " + user.getName() + ".",
                "User",
                userId,
                oldValues,
                newValues
        );
    }

    // Reactivar un usuario dentro de una empresa.
    @Transactional
    public void reactivate(Long userId, Long companyId) {

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyId(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        if (Boolean.TRUE.equals(companyUser.getIsActive())) {
            throw new IllegalArgumentException(
                    "El usuario ya está activo."
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuario no encontrado.")
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("isActive", false);

        companyUser.setIsActive(true);
        companyUser.setUpdatedAt(LocalDateTime.now());

        companyUserRepository.save(companyUser);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("isActive", true);

        auditService.log(
                "reactivated",
                "users",
                "Se ha reactivado el usuario " + user.getName() + ".",
                "User",
                userId,
                oldValues,
                newValues
        );
    }

    // Obtener los datos auditables de un usuario y su asociación empresarial.
    private Map<String, Object> getUserValues(
            User user,
            CompanyUser companyUser,
            Role role
    ) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("name", user.getName());
        values.put("email", user.getEmail());
        values.put("companyId", companyUser.getCompanyId());
        values.put("roleId", companyUser.getRoleId());
        values.put("isActive", companyUser.getIsActive());

        if (role != null) {
            values.put("role", role.getName());
        }

        return values;
    }

    private Role getAllowedRole(Long roleId) {

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "El rol seleccionado no existe."
                        )
                );

        if (!java.util.Set.of(
                "admin",
                "supervisor",
                "technician"
        ).contains(role.getSlug())) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no está permitido."
            );
        }

        return role;
    }
}
