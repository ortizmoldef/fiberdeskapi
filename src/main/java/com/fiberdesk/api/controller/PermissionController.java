package com.fiberdesk.api.controller;

import com.fiberdesk.api.entity.Permission;
import com.fiberdesk.api.service.PermissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getAll() {
        List<Permission> permissions = permissionService.getAll();

        return response(
                true,
                "Permisos obtenidos correctamente.",
                permissions
        );
    }

    @GetMapping("/module/{module}")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getByModule(
            @PathVariable String module
    ) {
        List<Permission> permissions =
                permissionService.getByModule(module);

        return response(
                true,
                "Permisos del módulo obtenidos correctamente.",
                permissions
        );
    }

    @GetMapping("/role/{roleId}")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> getByRole(
            @PathVariable Long roleId
    ) {
        List<Permission> permissions =
                permissionService.getByRole(roleId);

        return response(
                true,
                "Permisos del rol obtenidos correctamente.",
                permissions
        );
    }

    @GetMapping("/check")
    @PreAuthorize("hasAuthority('settings.view')")
    public Map<String, Object> checkPermission(
            @RequestParam Long roleId,
            @RequestParam String permission
    ) {
        boolean hasPermission =
                permissionService.roleHasPermission(roleId, permission);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("roleId", roleId);
        data.put("permission", permission);
        data.put("hasPermission", hasPermission);

        return response(
                true,
                "Permiso comprobado correctamente.",
                data
        );
    }

    private Map<String, Object> response(
            boolean success,
            String message,
            Object data
    ) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
