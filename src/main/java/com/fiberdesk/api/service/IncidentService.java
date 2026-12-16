package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.CreateIncidentRequest;
import com.fiberdesk.api.dto.IncidentResource;
import com.fiberdesk.api.dto.IncidentStatisticsResource;
import com.fiberdesk.api.dto.UpdateIncidentRequest;
import com.fiberdesk.api.entity.Incident;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.ClientRepository;
import com.fiberdesk.api.repository.IncidentRepository;
import com.fiberdesk.api.repository.TechnicianRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ClientRepository clientRepository;
    private final TechnicianRepository technicianRepository;
    private final EntityManager entityManager;
    private final AuditService auditService;

    public IncidentService(
            IncidentRepository incidentRepository,
            ClientRepository clientRepository,
            TechnicianRepository technicianRepository,
            EntityManager entityManager,
            AuditService auditService
    ) {
        this.incidentRepository = incidentRepository;
        this.clientRepository = clientRepository;
        this.technicianRepository = technicianRepository;
        this.entityManager = entityManager;
        this.auditService = auditService;
    }

    // Obtener todas las incidencias activas de una empresa
    public List<IncidentResource> getAllByCompany(Long companyId) {
        return incidentRepository.findByCompanyIdAndDeletedAtIsNull(companyId)
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener las últimas incidencias de una empresa
    public List<IncidentResource> getRecentByCompany(Long companyId, int limit) {
        Pageable pageable = PageRequest.of(
                0,
                limit,
                Sort.by(
                        Sort.Order.desc("createdAt").nullsLast(),
                        Sort.Order.desc("id")
                )
        );

        return incidentRepository
                .findByCompanyIdAndDeletedAtIsNull(companyId, pageable)
                .getContent()
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener una incidencia concreta
    public IncidentResource getById(Long incidentId, Long companyId) {
        Incident incident = incidentRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(incidentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Incidencia no encontrada.")
                );

        return IncidentResource.from(incident);
    }

    // Obtener incidencias por estado
    public List<IncidentResource> getByStatus(
            Long companyId,
            Incident.IncidentStatus status
    ) {
        return incidentRepository
                .findByCompanyIdAndStatusAndDeletedAtIsNull(companyId, status)
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener incidencias por prioridad
    public List<IncidentResource> getByPriority(
            Long companyId,
            Incident.IncidentPriority priority
    ) {
        return incidentRepository
                .findByCompanyIdAndPriorityAndDeletedAtIsNull(companyId, priority)
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener incidencias de un cliente
    public List<IncidentResource> getByClient(
            Long companyId,
            Long clientId
    ) {
        return incidentRepository
                .findByCompanyIdAndClientIdAndDeletedAtIsNull(companyId, clientId)
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener incidencias asignadas a un técnico
    public List<IncidentResource> getByTechnician(
            Long companyId,
            Long technicianId
    ) {
        return incidentRepository
                .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                        companyId, technicianId
                )
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener incidencias eliminadas
    public List<IncidentResource> getDeleted(Long companyId) {
        return incidentRepository.findByCompanyIdAndDeletedAtIsNotNull(companyId)
                .stream()
                .map(IncidentResource::from)
                .toList();
    }

    // Obtener estadísticas de incidencias
    public IncidentStatisticsResource getStatistics(Long companyId) {

        long total = incidentRepository.countByCompanyIdAndDeletedAtIsNull(companyId);

        long open = incidentRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Incident.IncidentStatus.open
        );

        long inProgress = incidentRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Incident.IncidentStatus.in_progress
        );

        long resolved = incidentRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Incident.IncidentStatus.resolved
        );

        long closed = incidentRepository.countByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, Incident.IncidentStatus.closed
        );

        long deleted = incidentRepository.countByCompanyIdAndDeletedAtIsNotNull(companyId);

        double resolutionPercentage = total == 0
                ? 0.0
                : Math.round(((resolved + closed) * 10000.0) / total) / 100.0;

        return new IncidentStatisticsResource(
                total,
                open,
                inProgress,
                resolved,
                closed,
                deleted,
                resolutionPercentage
        );
    }

    // Crear incidencia
    @Transactional
    public IncidentResource create(
            Long companyId,
            CreateIncidentRequest request
    ) {
        validateClient(request.clientId(), companyId);

        if (request.technicianId() != null) {
            validateTechnician(request.technicianId(), companyId);
        }

        Incident incident = new Incident();

        incident.setCompanyId(companyId);
        incident.setClientId(request.clientId());
        incident.setTechnicianId(request.technicianId());
        incident.setTitle(request.title().trim());
        incident.setDescription(request.description().trim());
        incident.setPriority(parsePriority(request.priority()));
        incident.setStatus(Incident.IncidentStatus.open);
        incident.setReportedAt(LocalDateTime.now());
        incident.setNotes(request.notes());

        Incident savedIncident = incidentRepository.saveAndFlush(incident);

        // Recuperar las fechas generadas automáticamente por MySQL
        entityManager.refresh(savedIncident);

        auditService.log(
                "created",
                "incidents",
                "Se ha creado la incidencia " + savedIncident.getTitle() + ".",
                "Incident",
                savedIncident.getId(),
                null,
                getIncidentValues(savedIncident)
        );

        return IncidentResource.from(savedIncident);
    }

    // Actualizar incidencia
    @Transactional
    public IncidentResource update(
            Long incidentId,
            Long companyId,
            UpdateIncidentRequest request
    ) {
        Incident incident = incidentRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(incidentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Incidencia no encontrada.")
                );

        Map<String, Object> oldValues = getIncidentValues(incident);

        validateClient(request.clientId(), companyId);

        if (request.technicianId() != null) {
            validateTechnician(request.technicianId(), companyId);
        }

        Incident.IncidentStatus newStatus = parseStatus(request.status());

        incident.setClientId(request.clientId());
        incident.setTechnicianId(request.technicianId());
        incident.setTitle(request.title().trim());
        incident.setDescription(request.description().trim());
        incident.setPriority(parsePriority(request.priority()));
        incident.setStatus(newStatus);
        incident.setNotes(request.notes());

        if (newStatus == Incident.IncidentStatus.resolved
                || newStatus == Incident.IncidentStatus.closed) {

            if (incident.getResolvedAt() == null) {
                incident.setResolvedAt(LocalDateTime.now());
            }

        } else {
            incident.setResolvedAt(null);
        }

        Incident updatedIncident = incidentRepository.saveAndFlush(incident);

        // Recuperar updatedAt generado automáticamente por MySQL
        entityManager.refresh(updatedIncident);

        auditService.log(
                "updated",
                "incidents",
                "Se ha actualizado la incidencia " + updatedIncident.getTitle() + ".",
                "Incident",
                updatedIncident.getId(),
                oldValues,
                getIncidentValues(updatedIncident)
        );

        return IncidentResource.from(updatedIncident);
    }

    // Eliminar incidencia (borrado lógico)
    @Transactional
    public void delete(Long incidentId, Long companyId) {
        Incident incident = incidentRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(incidentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Incidencia no encontrada.")
                );

        Map<String, Object> oldValues = getIncidentValues(incident);

        LocalDateTime now = LocalDateTime.now();
        incident.setDeletedAt(now);

        Incident deletedIncident = incidentRepository.saveAndFlush(incident);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", now);

        auditService.log(
                "deleted",
                "incidents",
                "Se ha enviado a la papelera la incidencia "
                        + deletedIncident.getTitle() + ".",
                "Incident",
                deletedIncident.getId(),
                oldValues,
                newValues
        );
    }

    // Restaurar incidencia eliminada
    @Transactional
    public void restore(Long incidentId, Long companyId) {
        Incident incident = incidentRepository
                .findByIdAndCompanyIdAndDeletedAtIsNotNull(incidentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Incidencia eliminada no encontrada."
                        )
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("deletedAt", incident.getDeletedAt());

        incident.setDeletedAt(null);

        Incident restoredIncident = incidentRepository.saveAndFlush(incident);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", null);

        auditService.log(
                "restored",
                "incidents",
                "Se ha restaurado la incidencia "
                        + restoredIncident.getTitle() + ".",
                "Incident",
                restoredIncident.getId(),
                oldValues,
                newValues
        );
    }

    // Validar que el cliente pertenece a la empresa
    private void validateClient(Long clientId, Long companyId) {
        clientRepository.findByIdAndCompanyIdAndDeletedAtIsNull(clientId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "El cliente no existe o no pertenece a esta empresa."
                        )
                );
    }

    // Validar que el técnico está activo en la empresa
    private void validateTechnician(Long technicianId, Long companyId) {
        if (!technicianRepository.existsActiveTechnician(technicianId, companyId)) {
            throw new ResourceNotFoundException(
                    "El técnico no existe o no está activo en esta empresa."
            );
        }
    }

    // Convertir prioridad recibida en texto a enum
    private Incident.IncidentPriority parsePriority(String priority) {
        if (priority == null || priority.isBlank()) {
            return Incident.IncidentPriority.medium;
        }

        try {
            return Incident.IncidentPriority.valueOf(
                    priority.trim().toLowerCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "La prioridad debe ser low, medium, high o critical."
            );
        }
    }

    // Convertir estado recibido en texto a enum
    private Incident.IncidentStatus parseStatus(String status) {
        try {
            return Incident.IncidentStatus.valueOf(
                    status.trim().toLowerCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "El estado debe ser open, in_progress, resolved o closed."
            );
        }
    }

    // Obtener los datos de la incidencia para la auditoría
    private Map<String, Object> getIncidentValues(Incident incident) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("clientId", incident.getClientId());
        values.put("technicianId", incident.getTechnicianId());
        values.put("title", incident.getTitle());
        values.put("description", incident.getDescription());
        values.put("priority", incident.getPriority());
        values.put("status", incident.getStatus());
        values.put("reportedAt", incident.getReportedAt());
        values.put("resolvedAt", incident.getResolvedAt());
        values.put("notes", incident.getNotes());

        return values;
    }
}
