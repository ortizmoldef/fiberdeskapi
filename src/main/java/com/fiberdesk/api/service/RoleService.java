package com.fiberdesk.api.service;

import com.fiberdesk.api.entity.Permission;
import com.fiberdesk.api.entity.PermissionRole;
import com.fiberdesk.api.entity.Role;
import com.fiberdesk.api.repository.PermissionRepository;
import com.fiberdesk.api.repository.PermissionRoleRepository;
import com.fiberdesk.api.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PermissionRoleRepository permissionRoleRepository;

    public RoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            PermissionRoleRepository permissionRoleRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.permissionRoleRepository = permissionRoleRepository;
    }

    // Obtener todos los roles
    public List<Role> getAll() {
        return roleRepository.findAll();
    }

    // Obtener un rol por su ID
    public Role getById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("El rol indicado no existe."));
    }

    // Obtener un rol por su slug
    public Role getBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("El slug del rol es obligatorio.");
        }

        return roleRepository.findBySlug(slug.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException("El rol indicado no existe."));
    }

    // Obtener los permisos de un rol
    public List<Permission> getPermissions(Long roleId) {
        getById(roleId);

        List<PermissionRole> assignments =
                permissionRoleRepository.findByRoleId(roleId);

        return assignments.stream()
                .map(assignment -> permissionRepository
                        .findById(assignment.getPermissionId())
                        .orElse(null))
                .filter(permission -> permission != null)
                .toList();
    }
}
