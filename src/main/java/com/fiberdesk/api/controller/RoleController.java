package com.fiberdesk.api.controller;

import com.fiberdesk.api.entity.Permission;
import com.fiberdesk.api.entity.Role;
import com.fiberdesk.api.service.RoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    // Obtener todos los roles
    @GetMapping
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getAll() {
        List<Role> roles = roleService.getAll();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Roles obtenidos correctamente.");
        response.put("data", roles);

        return response;
    }

    // Obtener un rol por ID
    @GetMapping("/{id:[0-9]+}")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getById(@PathVariable Long id) {
        Role role = roleService.getById(id);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Rol obtenido correctamente.");
        response.put("data", role);

        return response;
    }

    // Obtener un rol por slug
    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getBySlug(@PathVariable String slug) {
        Role role = roleService.getBySlug(slug);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Rol obtenido correctamente.");
        response.put("data", role);

        return response;
    }

    // Obtener los permisos de un rol
    @GetMapping("/{id:[0-9]+}/permissions")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getPermissions(@PathVariable Long id) {
        List<Permission> permissions = roleService.getPermissions(id);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Permisos del rol obtenidos correctamente.");
        response.put("data", permissions);

        return response;
    }

    // Asignar un permiso a un rol
    @PostMapping("/{id:[0-9]+}/permissions/{permissionId:[0-9]+}")
    @PreAuthorize("hasAuthority('settings.manage')")
    public Map<String, Object> assignPermission(
            @PathVariable Long id,
            @PathVariable Long permissionId) {

        roleService.assignPermission(id, permissionId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Permiso asignado al rol correctamente.");
        response.put("data", null);

        return response;
    }

    // Retirar un permiso de un rol
    @DeleteMapping("/{id:[0-9]+}/permissions/{permissionId:[0-9]+}")
    @PreAuthorize("hasAuthority('settings.manage')")
    public Map<String, Object> removePermission(
            @PathVariable Long id,
            @PathVariable Long permissionId) {

        roleService.removePermission(id, permissionId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Permiso retirado del rol correctamente.");
        response.put("data", null);

        return response;
    }
}
