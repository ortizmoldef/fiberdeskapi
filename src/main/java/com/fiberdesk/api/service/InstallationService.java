package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.CreateInstallationRequest;
import com.fiberdesk.api.dto.UpdateInstallationRequest;
import com.fiberdesk.api.dto.InstallationStatisticsResource;
import com.fiberdesk.api.entity.Installation;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.InstallationRepository;
import com.fiberdesk.api.repository.ClientRepository;
import com.fiberdesk.api.repository.TechnicianRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class InstallationService {

    private final InstallationRepository installationRepository;
    private final ClientRepository clientRepository;
    private final TechnicianRepository technicianRepository;
    private final AuditService auditService;

    public InstallationService(
            InstallationRepository installationRepository,
            ClientRepository clientRepository,
            TechnicianRepository technicianRepository,
            AuditService auditService
    ) {
        this.installationRepository = installationRepository;
        this.clientRepository = clientRepository;
        this.technicianRepository = technicianRepository;
        this.auditService = auditService;
    }

    // Validar y construir los parámetros de paginación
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

        List<String> allowedFields = List.of(
                "id", "scheduledAt", "createdAt", "updatedAt",
                "status", "address", "plan"
        );

        if (sortBy == null || !allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "El campo de ordenación no está permitido."
            );
        }

        if (direction == null
                || (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException(
                    "La dirección debe ser asc o desc."
            );
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(page, size, sort);
    }

    // Comprobar que el cliente existe y pertenece a la empresa
    private void validateClient(Long clientId, Long companyId) {
        clientRepository.findByIdAndCompanyIdAndDeletedAtIsNull(clientId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cliente no encontrado en esta empresa."
                        )
                );
    }

    // Comprobar que el técnico existe, está activo y pertenece a la empresa
    private void validateTechnician(Long technicianId, Long companyId) {
        if (technicianId == null) {
            return;
        }

        boolean validTechnician = technicianRepository
                .existsActiveTechnician(technicianId, companyId);

        if (!validTechnician) {
            throw new ResourceNotFoundException(
                    "Técnico no encontrado o no pertenece a esta empresa."
            );
        }
    }

    // Obtener todas las instalaciones activas de una empresa
    public List<Installation> getAllByCompany(Long companyId) {
        return installationRepository.findByCompanyIdAndDeletedAtIsNull(companyId);
    }

    // Obtener las últimas instalaciones de una empresa
    public List<Installation> getRecentByCompany(Long companyId, int limit) {
        Pageable pageable = PageRequest.of(
                0,
                limit,
                Sort.by(
                        Sort.Order.desc("createdAt").nullsLast(),
                        Sort.Order.desc("id")
                )
        );

        return installationRepository
                .findByCompanyIdAndDeletedAtIsNull(companyId, pageable)
                .getContent();
    }

    // Obtener instalaciones paginadas de una empresa
    public Page<Installation> getAllPaginated(
            Long companyId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return installationRepository.findByCompanyIdAndDeletedAtIsNull(
                companyId, pageable
        );
    }

    // Obtener instalaciones por estado
    public List<Installation> getByStatus(
            Long companyId,
            Installation.InstallationStatus status
    ) {
        return installationRepository
                .findByCompanyIdAndStatusAndDeletedAtIsNull(companyId, status);
    }

    // Obtener instalaciones paginadas por estado
    public Page<Installation> getByStatusPaginated(
            Long companyId,
            Installation.InstallationStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return installationRepository.findByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, status, pageable
        );
    }

    // Obtener una instalación por ID
    public Installation getById(Long id, Long companyId) {
        return installationRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(id, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Instalación no encontrada.")
                );
    }

    // Obtener instalaciones de un cliente
    public List<Installation> getByClient(Long companyId, Long clientId) {
        return installationRepository
                .findByCompanyIdAndClientIdAndDeletedAtIsNull(companyId, clientId);
    }

    // Obtener instalaciones paginadas por cliente
    public Page<Installation> getByClientPaginated(
            Long companyId,
            Long clientId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return installationRepository.findByCompanyIdAndClientIdAndDeletedAtIsNull(
                companyId, clientId, pageable
        );
    }

    // Obtener instalaciones de un técnico
    public List<Installation> getByTechnician(Long companyId, Long technicianId) {
        return installationRepository
                .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                        companyId, technicianId
                );
    }

    // Obtener instalaciones de un técnico con paginación
    public Page<Installation> getByTechnicianPaginated(
            Long companyId,
            Long technicianId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        return installationRepository.findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                companyId, technicianId, pageable
        );
    }

    // Crear instalación
    @Transactional
    public Installation create(Long companyId, CreateInstallationRequest request) {
        validateClient(request.clientId(), companyId);
        validateTechnician(request.technicianId(), companyId);

        LocalDateTime now = LocalDateTime.now();

        Installation installation = new Installation();

        installation.setCompanyId(companyId);
        installation.setClientId(request.clientId());
        installation.setTechnicianId(request.technicianId());
        installation.setAddress(request.address());
        installation.setPlan(request.plan());
        installation.setScheduledAt(request.scheduledAt());
        installation.setNotes(request.notes());
        installation.setStatus(Installation.InstallationStatus.scheduled);
        installation.setCreatedAt(now);
        installation.setUpdatedAt(now);

        Installation savedInstallation = installationRepository.save(installation);

        auditService.log(
                "created",
                "installations",
                "Se ha creado una instalación.",
                "Installation",
                savedInstallation.getId(),
                null,
                getInstallationValues(savedInstallation)
        );

        return savedInstallation;
    }

    // Actualizar instalación
    @Transactional
    public Installation update(
            Long id,
            Long companyId,
            UpdateInstallationRequest request
    ) {
        Installation installation = getById(id, companyId);

        Map<String, Object> oldValues = getInstallationValues(installation);

        validateClient(request.clientId(), companyId);
        validateTechnician(request.technicianId(), companyId);

        LocalDateTime now = LocalDateTime.now();

        installation.setClientId(request.clientId());
        installation.setTechnicianId(request.technicianId());
        installation.setAddress(request.address());
        installation.setPlan(request.plan());
        installation.setScheduledAt(request.scheduledAt());
        installation.setNotes(request.notes());

        Installation.InstallationStatus newStatus =
                Installation.InstallationStatus.valueOf(
                        request.status().name()
                );

        installation.setStatus(newStatus);

        if (newStatus == Installation.InstallationStatus.in_progress
                && installation.getStartedAt() == null) {
            installation.setStartedAt(now);
        }

        if (newStatus == Installation.InstallationStatus.completed
                && installation.getCompletedAt() == null) {

            if (installation.getStartedAt() == null) {
                installation.setStartedAt(now);
            }

            installation.setCompletedAt(now);
        }

        installation.setUpdatedAt(now);

        Installation updatedInstallation = installationRepository.save(installation);

        auditService.log(
                "updated",
                "installations",
                "Se ha actualizado una instalación.",
                "Installation",
                updatedInstallation.getId(),
                oldValues,
                getInstallationValues(updatedInstallation)
        );

        return updatedInstallation;
    }

    // Obtener instalaciones eliminadas
    public List<Installation> getDeletedByCompany(Long companyId) {
        return installationRepository.findByCompanyIdAndDeletedAtIsNotNull(companyId);
    }

    // Eliminar instalación (borrado lógico)
    @Transactional
    public void delete(Long id, Long companyId) {
        Installation installation = getById(id, companyId);

        Map<String, Object> oldValues = getInstallationValues(installation);

        LocalDateTime now = LocalDateTime.now();

        installation.setDeletedAt(now);
        installation.setUpdatedAt(now);

        Installation deletedInstallation = installationRepository.save(installation);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", now);

        auditService.log(
                "deleted",
                "installations",
                "Se ha enviado a la papelera una instalación.",
                "Installation",
                deletedInstallation.getId(),
                oldValues,
                newValues
        );
    }

    // Restaurar instalación
    @Transactional
    public Installation restore(Long id, Long companyId) {
        Installation installation = installationRepository
                .findByIdAndCompanyIdAndDeletedAtIsNotNull(id, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Instalación eliminada no encontrada."
                        )
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("deletedAt", installation.getDeletedAt());

        installation.setDeletedAt(null);
        installation.setUpdatedAt(LocalDateTime.now());

        Installation restoredInstallation = installationRepository.save(installation);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("deletedAt", null);

        auditService.log(
                "restored",
                "installations",
                "Se ha restaurado una instalación.",
                "Installation",
                restoredInstallation.getId(),
                oldValues,
                newValues
        );

        return restoredInstallation;
    }

    // Obtener estadísticas de instalaciones
    public InstallationStatisticsResource getStatistics(Long companyId) {

        long total = installationRepository
                .countByCompanyIdAndDeletedAtIsNull(companyId);

        long scheduled = installationRepository
                .countByCompanyIdAndStatusAndDeletedAtIsNull(
                        companyId, Installation.InstallationStatus.scheduled
                );

        long inProgress = installationRepository
                .countByCompanyIdAndStatusAndDeletedAtIsNull(
                        companyId, Installation.InstallationStatus.in_progress
                );

        long completed = installationRepository
                .countByCompanyIdAndStatusAndDeletedAtIsNull(
                        companyId, Installation.InstallationStatus.completed
                );

        long cancelled = installationRepository
                .countByCompanyIdAndStatusAndDeletedAtIsNull(
                        companyId, Installation.InstallationStatus.cancelled
                );

        long deleted = installationRepository
                .countByCompanyIdAndDeletedAtIsNotNull(companyId);

        double completionPercentage = total > 0
                ? Math.round((completed * 10000.0) / total) / 100.0
                : 0.0;

        return new InstallationStatisticsResource(
                total,
                scheduled,
                inProgress,
                completed,
                cancelled,
                deleted,
                completionPercentage
        );
    }

    // Obtener los datos de la instalación para la auditoría
    private Map<String, Object> getInstallationValues(Installation installation) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("clientId", installation.getClientId());
        values.put("technicianId", installation.getTechnicianId());
        values.put("address", installation.getAddress());
        values.put("plan", installation.getPlan());
        values.put("scheduledAt", installation.getScheduledAt());
        values.put("startedAt", installation.getStartedAt());
        values.put("completedAt", installation.getCompletedAt());
        values.put("status", installation.getStatus());
        values.put("notes", installation.getNotes());

        return values;
    }
}
