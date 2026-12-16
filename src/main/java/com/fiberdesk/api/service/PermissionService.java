package com.fiberdesk.api.service;

import com.fiberdesk.api.entity.Permission;
import com.fiberdesk.api.entity.PermissionRole;
import com.fiberdesk.api.repository.PermissionRepository;
import com.fiberdesk.api.repository.PermissionRoleRepository;
import com.fiberdesk.api.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionRoleRepository permissionRoleRepository;
    private final RoleRepository roleRepository;

    public PermissionService(
            PermissionRepository permissionRepository,
            PermissionRoleRepository permissionRoleRepository,
            RoleRepository roleRepository
    ) {
        this.permissionRepository = permissionRepository;
        this.permissionRoleRepository = permissionRoleRepository;
        this.roleRepository = roleRepository;
    }

    public List<Permission> getAll() {
        return permissionRepository.findAllByOrderByModuleAscNameAsc();
    }

    public List<Permission> getByModule(String module) {
        if (module == null || module.isBlank()) {
            throw new IllegalArgumentException("El módulo es obligatorio.");
        }

        return permissionRepository.findByModule(module.trim());
    }

    public List<Permission> getByRole(Long roleId) {
        if (!roleRepository.existsById(roleId)) {
            throw new IllegalArgumentException("El rol indicado no existe.");
        }

        List<PermissionRole> assignments =
                permissionRoleRepository.findByRoleId(roleId);

        return assignments.stream()
                .map(assignment -> permissionRepository
                        .findById(assignment.getPermissionId())
                        .orElse(null))
                .filter(permission -> permission != null)
                .toList();
    }

    public boolean roleHasPermission(Long roleId, String permissionSlug) {
        if (permissionSlug == null || permissionSlug.isBlank()) {
            return false;
        }

        return permissionRepository.findBySlug(permissionSlug.trim())
                .map(permission -> permissionRoleRepository
                        .existsByRoleIdAndPermissionId(
                                roleId,
                                permission.getId()
                        ))
                .orElse(false);
    }
}
