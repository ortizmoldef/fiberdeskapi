package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.CreateInstallationRequest;
import com.fiberdesk.api.dto.InstallationResource;
import com.fiberdesk.api.dto.InstallationStatisticsResource;
import com.fiberdesk.api.dto.UpdateInstallationRequest;
import com.fiberdesk.api.dto.DashboardInstallationsResource;
import com.fiberdesk.api.entity.Installation;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.InstallationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/installations")
public class InstallationController {

    private final InstallationService installationService;
    private final SecurityUtils securityUtils;

    public InstallationController(
            InstallationService installationService,
            SecurityUtils securityUtils
    ) {
        this.installationService = installationService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getAll() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getAllByCompany(companyId)
                .stream()
                .map(InstallationResource::from)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones obtenidas correctamente.",
                "data", installations
        ));
    }

    @GetMapping("/paginated")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "scheduledAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Page<InstallationResource> installations = installationService
                .getAllPaginated(companyId, page, size, sortBy, direction)
                .map(InstallationResource::from);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones obtenidas correctamente.",
                "data", installations.getContent(),
                "pagination", Map.of(
                        "currentPage", installations.getNumber(),
                        "pageSize", installations.getSize(),
                        "totalElements", installations.getTotalElements(),
                        "totalPages", installations.getTotalPages(),
                        "first", installations.isFirst(),
                        "last", installations.isLast()
                )
        ));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Long companyId = securityUtils.getCurrentCompanyId();

        InstallationStatisticsResource statistics =
                installationService.getStatistics(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Estadísticas de instalaciones obtenidas correctamente.",
                "data", statistics
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        InstallationResource installation = InstallationResource.from(
                installationService.getById(id, companyId)
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalación obtenida correctamente.",
                "data", installation
        ));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByStatus(
            @PathVariable Installation.InstallationStatus status
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getByStatus(companyId, status)
                .stream()
                .map(InstallationResource::from)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones filtradas correctamente.",
                "data", installations
        ));
    }

    @GetMapping("/status/{status}/paginated")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByStatusPaginated(
            @PathVariable Installation.InstallationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "scheduledAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Page<InstallationResource> installations = installationService
                .getByStatusPaginated(
                        companyId, status, page, size, sortBy, direction
                )
                .map(InstallationResource::from);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones filtradas correctamente.",
                "data", installations.getContent(),
                "pagination", Map.of(
                        "currentPage", installations.getNumber(),
                        "pageSize", installations.getSize(),
                        "totalElements", installations.getTotalElements(),
                        "totalPages", installations.getTotalPages(),
                        "first", installations.isFirst(),
                        "last", installations.isLast()
                )
        ));
    }

    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByClient(
            @PathVariable Long clientId
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getByClient(companyId, clientId)
                .stream()
                .map(InstallationResource::from)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones del cliente obtenidas correctamente.",
                "data", installations
        ));
    }

    @GetMapping("/client/{clientId}/paginated")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByClientPaginated(
            @PathVariable Long clientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "scheduledAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Page<InstallationResource> installations = installationService
                .getByClientPaginated(
                        companyId, clientId, page, size, sortBy, direction
                )
                .map(InstallationResource::from);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones del cliente obtenidas correctamente.",
                "data", installations.getContent(),
                "pagination", Map.of(
                        "currentPage", installations.getNumber(),
                        "pageSize", installations.getSize(),
                        "totalElements", installations.getTotalElements(),
                        "totalPages", installations.getTotalPages(),
                        "first", installations.isFirst(),
                        "last", installations.isLast()
                )
        ));
    }

    @GetMapping("/technician/{technicianId}")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByTechnician(
            @PathVariable Long technicianId
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getByTechnician(companyId, technicianId)
                .stream()
                .map(InstallationResource::from)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones del técnico obtenidas correctamente.",
                "data", installations
        ));
    }

    @GetMapping("/technician/{technicianId}/paginated")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getByTechnicianPaginated(
            @PathVariable Long technicianId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "scheduledAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Page<InstallationResource> installations = installationService
                .getByTechnicianPaginated(
                        companyId, technicianId, page, size, sortBy, direction
                )
                .map(InstallationResource::from);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones del técnico obtenidas correctamente.",
                "data", installations.getContent(),
                "pagination", Map.of(
                        "currentPage", installations.getNumber(),
                        "pageSize", installations.getSize(),
                        "totalElements", installations.getTotalElements(),
                        "totalPages", installations.getTotalPages(),
                        "first", installations.isFirst(),
                        "last", installations.isLast()
                )
        ));
    }

    @GetMapping("/deleted")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getDeleted() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getDeletedByCompany(companyId)
                .stream()
                .map(InstallationResource::from)
                .toList();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalaciones eliminadas obtenidas correctamente.",
                "data", installations
        ));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('installations.create')")
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody CreateInstallationRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        InstallationResource installation = InstallationResource.from(
                installationService.create(companyId, request)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Instalación creada correctamente.",
                "data", installation
        ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('installations.update')")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInstallationRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        InstallationResource installation = InstallationResource.from(
                installationService.update(id, companyId, request)
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalación actualizada correctamente.",
                "data", installation
        ));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('installations.delete')")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        installationService.delete(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalación eliminada correctamente."
        ));
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('installations.update')")
    public ResponseEntity<Map<String, Object>> restore(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        InstallationResource installation = InstallationResource.from(
                installationService.restore(id, companyId)
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Instalación restaurada correctamente.",
                "data", installation
        ));
    }


    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('installations.view')")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<InstallationResource> installations = installationService
                .getAllByCompany(companyId)
                .stream()
                .map(InstallationResource::from)
                .toList();

        InstallationStatisticsResource statistics =
                installationService.getStatistics(companyId);

        DashboardInstallationsResource dashboard =
                new DashboardInstallationsResource(installations, statistics);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Datos del Dashboard obtenidos correctamente.",
                "data", dashboard
        ));
    }



}
