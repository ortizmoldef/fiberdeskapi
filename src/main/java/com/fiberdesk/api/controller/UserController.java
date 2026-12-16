package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.CreateUserRequest;
import com.fiberdesk.api.dto.UpdateUserRequest;
import com.fiberdesk.api.dto.UserDetailResource;
import com.fiberdesk.api.dto.UserResource;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "email",
            "createdAt",
            "updatedAt"
    );

    public UserController(
            UserService userService,
            SecurityUtils securityUtils
    ) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    // Obtener usuarios de una empresa
    @GetMapping
    @PreAuthorize("hasAuthority('users.view')")
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<UserResource> users = userService.getAllByCompany(
                companyId,
                pageable
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuarios obtenidos correctamente.",
                "data", users
        ));
    }

    // Buscar usuarios por nombre
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('users.view')")
    public ResponseEntity<Map<String, Object>> searchByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<UserResource> users = userService.searchByName(
                companyId,
                name,
                pageable
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuarios encontrados correctamente.",
                "data", users
        ));
    }

    // Buscar usuarios por correo electrónico
    @GetMapping("/search/email")
    @PreAuthorize("hasAuthority('users.view')")
    public ResponseEntity<Map<String, Object>> searchByEmail(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<UserResource> users = userService.searchByEmail(
                companyId,
                email,
                pageable
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuarios encontrados correctamente.",
                "data", users
        ));
    }

    // Obtener un usuario por ID
    @GetMapping("/{id:[0-9]+}")
    @PreAuthorize("hasAuthority('users.view')")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        UserDetailResource user = userService.getById(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuario obtenido correctamente.",
                "data", user
        ));
    }

    // Crear usuario
    @PostMapping
    @PreAuthorize("hasAuthority('users.create')")
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody CreateUserRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        UserDetailResource user = userService.create(companyId, request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuario creado correctamente.",
                "data", user
        ));
    }

    // Actualizar usuario
    @PutMapping("/{id:[0-9]+}")
    @PreAuthorize("hasAuthority('users.update')")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        UserDetailResource user =
                userService.update(id, companyId, request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuario actualizado correctamente.",
                "data", user
        ));
    }

    // Desactivar usuario en una empresa
    @DeleteMapping("/{id:[0-9]+}")
    @PreAuthorize("hasAuthority('users.delete')")
    public ResponseEntity<Map<String, Object>> deactivate(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        userService.deactivate(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuario desactivado correctamente."
        ));
    }

    // Reactivar usuario en una empresa
    @PatchMapping("/{id:[0-9]+}/reactivate")
    @PreAuthorize("hasAuthority('users.update')")
    public ResponseEntity<Map<String, Object>> reactivate(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        userService.reactivate(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Usuario reactivado correctamente."
        ));
    }

    // Crear configuración de paginación
    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "El número de página no puede ser negativo."
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "El tamaño de página debe estar entre 1 y 100."
            );
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "El campo de ordenación no es válido."
            );
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                    "La dirección debe ser asc o desc."
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
    }
}
