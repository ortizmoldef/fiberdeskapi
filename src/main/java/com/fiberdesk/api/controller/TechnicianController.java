package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.CreateTechnicianRequest;
import com.fiberdesk.api.dto.TechnicianResource;
import com.fiberdesk.api.dto.TechnicianStatisticsResource;
import com.fiberdesk.api.dto.UpdateTechnicianRequest;
import com.fiberdesk.api.dto.DashboardTechniciansResource;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/technicians")
public class TechnicianController {

    private final TechnicianService technicianService;
    private final SecurityUtils securityUtils;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "email", "createdAt", "updatedAt"
    );

    public TechnicianController(
            TechnicianService technicianService,
            SecurityUtils securityUtils
    ) {
        this.technicianService = technicianService;
        this.securityUtils = securityUtils;
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<TechnicianResource> technicians =
                technicianService.getAllByCompany(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnicos obtenidos correctamente.",
                "data", technicians
        ));
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchByName(
            @RequestParam String name
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de búsqueda no puede estar vacío."
            );
        }

        List<TechnicianResource> technicians =
                technicianService.searchByName(companyId, name);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Búsqueda de técnicos por nombre completada.",
                "data", technicians
        ));
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/search/email")
    public ResponseEntity<Map<String, Object>> searchByEmail(
            @RequestParam String email
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        if (email.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electrónico de búsqueda no puede estar vacío."
            );
        }

        List<TechnicianResource> technicians =
                technicianService.searchByEmail(companyId, email);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Búsqueda de técnicos por correo completada.",
                "data", technicians
        ));
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/paginated")
    public ResponseEntity<Map<String, Object>> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();
        Pageable pageable = createPageable(page, size, sortBy, direction);

        Page<TechnicianResource> technicians =
                technicianService.getAllPaginated(companyId, pageable);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnicos paginados obtenidos correctamente.",
                "data", technicians.getContent(),
                "pagination", Map.of(
                        "currentPage", technicians.getNumber(),
                        "pageSize", technicians.getSize(),
                        "totalElements", technicians.getTotalElements(),
                        "totalPages", technicians.getTotalPages(),
                        "first", technicians.isFirst(),
                        "last", technicians.isLast()
                )
        ));
    }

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
                    "Campo de ordenación no permitido."
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "La dirección debe ser 'asc' o 'desc'."
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        TechnicianResource technician =
                technicianService.getById(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnico obtenido correctamente.",
                "data", technician
        ));
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Long companyId = securityUtils.getCurrentCompanyId();

        TechnicianStatisticsResource statistics =
                technicianService.getStatistics(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Estadísticas de técnicos obtenidas correctamente.",
                "data", statistics
        ));
    }

    @PreAuthorize("hasAuthority('technicians.create')")
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody CreateTechnicianRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        TechnicianResource technician =
                technicianService.create(companyId, request);

        return ResponseEntity.status(201).body(Map.of(
                "success", true,
                "message", "Técnico creado correctamente.",
                "data", technician
        ));
    }

    @PreAuthorize("hasAuthority('technicians.update')")
    @PutMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTechnicianRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        TechnicianResource technician =
                technicianService.update(id, companyId, request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnico actualizado correctamente.",
                "data", technician
        ));
    }

    @PreAuthorize("hasAuthority('technicians.delete')")
    @DeleteMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> deactivate(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        technicianService.deactivate(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnico desactivado correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('technicians.update')")
    @PatchMapping("/{id:[0-9]+}/reactivate")
    public ResponseEntity<Map<String, Object>> reactivate(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        technicianService.reactivate(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Técnico reactivado correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/inactive")
    public ResponseEntity<Map<String, Object>> getInactive() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<TechnicianResource> technicians =
                technicianService.getInactiveByCompany(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", technicians,
                "message", "Técnicos inactivos obtenidos correctamente."
        ));
    }


    @PreAuthorize("hasAuthority('technicians.view')")
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<TechnicianResource> technicians =
                technicianService.getAllByCompany(companyId);

        TechnicianStatisticsResource statistics =
                technicianService.getStatistics(companyId);

        DashboardTechniciansResource dashboard =
                new DashboardTechniciansResource(technicians, statistics);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Datos del Dashboard de técnicos obtenidos correctamente.",
                "data", dashboard
        ));
    }

}
