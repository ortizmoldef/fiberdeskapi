package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.CreateIncidentRequest;
import com.fiberdesk.api.dto.IncidentResource;
import com.fiberdesk.api.dto.IncidentStatisticsResource;
import com.fiberdesk.api.dto.UpdateIncidentRequest;
import com.fiberdesk.api.dto.DashboardIncidentsResource;
import com.fiberdesk.api.entity.Incident;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final IncidentService incidentService;
    private final SecurityUtils securityUtils;

    public IncidentController(
            IncidentService incidentService,
            SecurityUtils securityUtils
    ) {
        this.incidentService = incidentService;
        this.securityUtils = securityUtils;
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<IncidentResource> incidents =
                incidentService.getAllByCompany(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias obtenidas correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        IncidentResource incident =
                incidentService.getById(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incident,
                "message", "Incidencia obtenida correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getByStatus(
            @PathVariable String status
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Incident.IncidentStatus incidentStatus;

        try {
            incidentStatus = Incident.IncidentStatus.valueOf(
                    status.trim().toLowerCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "El estado debe ser open, in_progress, resolved o closed."
            );
        }

        List<IncidentResource> incidents =
                incidentService.getByStatus(companyId, incidentStatus);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias filtradas por estado correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/priority/{priority}")
    public ResponseEntity<Map<String, Object>> getByPriority(
            @PathVariable String priority
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        Incident.IncidentPriority incidentPriority;

        try {
            incidentPriority = Incident.IncidentPriority.valueOf(
                    priority.trim().toLowerCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "La prioridad debe ser low, medium, high o critical."
            );
        }

        List<IncidentResource> incidents =
                incidentService.getByPriority(companyId, incidentPriority);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias filtradas por prioridad correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/client/{clientId}")
    public ResponseEntity<Map<String, Object>> getByClient(
            @PathVariable Long clientId
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<IncidentResource> incidents =
                incidentService.getByClient(companyId, clientId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias del cliente obtenidas correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/technician/{technicianId}")
    public ResponseEntity<Map<String, Object>> getByTechnician(
            @PathVariable Long technicianId
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<IncidentResource> incidents =
                incidentService.getByTechnician(companyId, technicianId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias del técnico obtenidas correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/deleted")
    public ResponseEntity<Map<String, Object>> getDeleted() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<IncidentResource> incidents =
                incidentService.getDeleted(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incidents,
                "message", "Incidencias eliminadas obtenidas correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Long companyId = securityUtils.getCurrentCompanyId();

        IncidentStatisticsResource statistics =
                incidentService.getStatistics(companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", statistics,
                "message", "Estadísticas de incidencias obtenidas correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.create')")
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody CreateIncidentRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        IncidentResource incident =
                incidentService.create(companyId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "data", incident,
                "message", "Incidencia creada correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.update')")
    @PutMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentRequest request
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        IncidentResource incident =
                incidentService.update(id, companyId, request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", incident,
                "message", "Incidencia actualizada correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.delete')")
    @DeleteMapping("/{id:[0-9]+}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        incidentService.delete(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Incidencia eliminada correctamente."
        ));
    }

    @PreAuthorize("hasAuthority('incidents.update')")
    @PatchMapping("/{id:[0-9]+}/restore")
    public ResponseEntity<Map<String, Object>> restore(
            @PathVariable Long id
    ) {
        Long companyId = securityUtils.getCurrentCompanyId();

        incidentService.restore(id, companyId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Incidencia restaurada correctamente."
        ));
    }


    @PreAuthorize("hasAuthority('incidents.view')")
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Long companyId = securityUtils.getCurrentCompanyId();

        List<IncidentResource> incidents =
                incidentService.getAllByCompany(companyId);

        IncidentStatisticsResource statistics =
                incidentService.getStatistics(companyId);

        DashboardIncidentsResource dashboard =
                new DashboardIncidentsResource(incidents, statistics);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", dashboard,
                "message", "Datos del Dashboard de incidencias obtenidos correctamente."
        ));
    }

}
