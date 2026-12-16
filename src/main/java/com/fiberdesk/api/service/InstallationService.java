package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.CreateInstallationRequest;
import com.fiberdesk.api.dto.UpdateInstallationRequest;
import com.fiberdesk.api.dto.InstallationStatisticsResource;
import com.fiberdesk.api.entity.CompanyUser;
import com.fiberdesk.api.entity.Installation;
import com.fiberdesk.api.entity.Role;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.InstallationRepository;
import com.fiberdesk.api.repository.ClientRepository;
import com.fiberdesk.api.repository.TechnicianRepository;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.RoleRepository;
import com.fiberdesk.api.security.SecurityUtils;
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
    private final CompanyUserRepository companyUserRepository;
    private final RoleRepository roleRepository;
    private final SecurityUtils securityUtils;
    private final AuditService auditService;

    public InstallationService(
            InstallationRepository installationRepository,
            ClientRepository clientRepository,
            TechnicianRepository technicianRepository,
            CompanyUserRepository companyUserRepository,
            RoleRepository roleRepository,
            SecurityUtils securityUtils,
            AuditService auditService
    ) {
        this.installationRepository = installationRepository;
        this.clientRepository = clientRepository;
        this.technicianRepository = technicianRepository;
        this.companyUserRepository = companyUserRepository;
        this.roleRepository = roleRepository;
        this.securityUtils = securityUtils;
        this.auditService = auditService;
    }

    // Obtener el rol del usuario autenticado dentro de la empresa.
    private String getCurrentRoleSlug(Long companyId) {
        Long userId = securityUtils.getCurrentUserId();

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(userId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado en esta empresa."
                        )
                );

        Role role = roleRepository.findById(companyUser.getRoleId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rol no encontrado.")
                );

        String slug = role.getSlug();

        if (!"admin".equals(slug)
                && !"supervisor".equals(slug)
                && !"technician".equals(slug)) {
            throw new IllegalStateException(
                    "El rol del usuario no tiene acceso a las instalaciones."
            );
        }

        return slug;
    }

    // Comprobar si el usuario autenticado es técnico.
    private boolean isCurrentUserTechnician(Long companyId) {
        return "technician".equals(getCurrentRoleSlug(companyId));
    }

    // Obtener el ID del técnico autenticado.
    private Long getCurrentTechnicianId(Long companyId) {
        Long userId = securityUtils.getCurrentUserId();

        if (!technicianRepository.existsActiveTechnician(userId, companyId)) {
            throw new ResourceNotFoundException(
                    "No existe un técnico activo asociado al usuario."
            );
        }

        return userId;
    }

    // Obtener el técnico que se debe utilizar en las consultas.
    private Long getTechnicianFilter(Long companyId, Long requestedTechnicianId) {
        if (isCurrentUserTechnician(companyId)) {
            return getCurrentTechnicianId(companyId);
        }

        return requestedTechnicianId;
    }

    // Validar y construir los parámetros de paginación.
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

    // Comprobar que el cliente existe y pertenece a la empresa.
    private void validateClient(Long clientId, Long companyId) {
        clientRepository.findByIdAndCompanyIdAndDeletedAtIsNull(clientId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cliente no encontrado en esta empresa."
                        )
                );
    }

    // Comprobar que el técnico existe, está activo y pertenece a la empresa.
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

    // Obtener todas las instalaciones activas de una empresa.
    public List<Installation> getAllByCompany(Long companyId) {
        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                            companyId, technicianId
                    );
        }

        return installationRepository.findByCompanyIdAndDeletedAtIsNull(companyId);
    }

    // Obtener las últimas instalaciones de una empresa.
    public List<Installation> getRecentByCompany(Long companyId, int limit) {
        Pageable pageable = PageRequest.of(
                0,
                limit,
                Sort.by(
                        Sort.Order.desc("createdAt").nullsLast(),
                        Sort.Order.desc("id")
                )
        );

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                            companyId, technicianId, pageable
                    )
                    .getContent();
        }

        return installationRepository
                .findByCompanyIdAndDeletedAtIsNull(companyId, pageable)
                .getContent();
    }

    // Obtener instalaciones paginadas de una empresa.
    public Page<Installation> getAllPaginated(
            Long companyId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                            companyId, technicianId, pageable
                    );
        }

        return installationRepository.findByCompanyIdAndDeletedAtIsNull(
                companyId, pageable
        );
    }

    // Obtener instalaciones por estado.
    public List<Installation> getByStatus(
            Long companyId,
            Installation.InstallationStatus status
    ) {
        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId, status
                    );
        }

        return installationRepository
                .findByCompanyIdAndStatusAndDeletedAtIsNull(companyId, status);
    }

    // Obtener instalaciones paginadas por estado.
    public Page<Installation> getByStatusPaginated(
            Long companyId,
            Installation.InstallationStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId, status, pageable
                    );
        }

        return installationRepository.findByCompanyIdAndStatusAndDeletedAtIsNull(
                companyId, status, pageable
        );
    }

    // Obtener una instalación por ID.
    public Installation getById(Long id, Long companyId) {
        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByIdAndCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                            id, companyId, technicianId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Instalación no encontrada."
                            )
                    );
        }

        return installationRepository
                .findByIdAndCompanyIdAndDeletedAtIsNull(id, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Instalación no encontrada.")
                );
    }

    // Obtener instalaciones de un cliente.
    public List<Installation> getByClient(Long companyId, Long clientId) {
        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndClientIdAndDeletedAtIsNull(
                            companyId, technicianId, clientId
                    );
        }

        return installationRepository
                .findByCompanyIdAndClientIdAndDeletedAtIsNull(companyId, clientId);
    }

    // Obtener instalaciones paginadas por cliente.
    public Page<Installation> getByClientPaginated(
            Long companyId,
            Long clientId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndClientIdAndDeletedAtIsNull(
                            companyId, technicianId, clientId, pageable
                    );
        }

        return installationRepository
                .findByCompanyIdAndClientIdAndDeletedAtIsNull(
                        companyId, clientId, pageable
                );
    }

    // Obtener instalaciones de un técnico.
    public List<Installation> getByTechnician(
            Long companyId,
            Long technicianId
    ) {
        Long effectiveTechnicianId = getTechnicianFilter(
                companyId, technicianId
        );

        return installationRepository
                .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                        companyId, effectiveTechnicianId
                );
    }

    // Obtener instalaciones de un técnico con paginación.
    public Page<Installation> getByTechnicianPaginated(
            Long companyId,
            Long technicianId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = createPageable(page, size, sortBy, direction);

        Long effectiveTechnicianId = getTechnicianFilter(
                companyId, technicianId
        );

        return installationRepository
                .findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                        companyId, effectiveTechnicianId, pageable
                );
    }

    // Crear instalación.
    @Transactional
    public Installation create(
            Long companyId,
            CreateInstallationRequest request
    ) {
        validateClient(request.clientId(), companyId);

        Long technicianId = request.technicianId();

        if (isCurrentUserTechnician(companyId)) {
            technicianId = getCurrentTechnicianId(companyId);
        }

        validateTechnician(technicianId, companyId);

        LocalDateTime now = LocalDateTime.now();

        Installation installation = new Installation();

        installation.setCompanyId(companyId);
        installation.setClientId(request.clientId());
        installation.setTechnicianId(technicianId);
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

    // Actualizar instalación.
    @Transactional
    public Installation update(
            Long id,
            Long companyId,
            UpdateInstallationRequest request
    ) {
        Installation installation = getById(id, companyId);

        Map<String, Object> oldValues = getInstallationValues(installation);

        validateClient(request.clientId(), companyId);

        Long technicianId = request.technicianId();

        if (isCurrentUserTechnician(companyId)) {
            technicianId = getCurrentTechnicianId(companyId);
        }

        validateTechnician(technicianId, companyId);

        LocalDateTime now = LocalDateTime.now();

        installation.setClientId(request.clientId());
        installation.setTechnicianId(technicianId);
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

    // Obtener instalaciones eliminadas.
    public List<Installation> getDeletedByCompany(Long companyId) {
        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            return installationRepository
                    .findByCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
                            companyId, technicianId
                    );
        }

        return installationRepository.findByCompanyIdAndDeletedAtIsNotNull(
                companyId
        );
    }

    // Eliminar instalación (borrado lógico).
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

    // Restaurar instalación.
    @Transactional
    public Installation restore(Long id, Long companyId) {
        Installation installation;

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            installation = installationRepository
                    .findByIdAndCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
                            id, companyId, technicianId
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Instalación eliminada no encontrada."
                            )
                    );
        } else {
            installation = installationRepository
                    .findByIdAndCompanyIdAndDeletedAtIsNotNull(id, companyId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Instalación eliminada no encontrada."
                            )
                    );
        }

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

    // Obtener estadísticas de instalaciones.
    public InstallationStatisticsResource getStatistics(Long companyId) {
        long total;
        long scheduled;
        long inProgress;
        long completed;
        long cancelled;
        long deleted;

        if (isCurrentUserTechnician(companyId)) {
            Long technicianId = getCurrentTechnicianId(companyId);

            total = installationRepository
                    .countByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
                            companyId, technicianId
                    );

            scheduled = installationRepository
                    .countByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId,
                            Installation.InstallationStatus.scheduled
                    );

            inProgress = installationRepository
                    .countByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId,
                            Installation.InstallationStatus.in_progress
                    );

            completed = installationRepository
                    .countByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId,
                            Installation.InstallationStatus.completed
                    );

            cancelled = installationRepository
                    .countByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
                            companyId, technicianId,
                            Installation.InstallationStatus.cancelled
                    );

            deleted = installationRepository
                    .countByCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
                            companyId, technicianId
                    );

        } else {
            total = installationRepository
                    .countByCompanyIdAndDeletedAtIsNull(companyId);

            scheduled = installationRepository
                    .countByCompanyIdAndStatusAndDeletedAtIsNull(
                            companyId, Installation.InstallationStatus.scheduled
                    );

            inProgress = installationRepository
                    .countByCompanyIdAndStatusAndDeletedAtIsNull(
                            companyId, Installation.InstallationStatus.in_progress
                    );

            completed = installationRepository
                    .countByCompanyIdAndStatusAndDeletedAtIsNull(
                            companyId, Installation.InstallationStatus.completed
                    );

            cancelled = installationRepository
                    .countByCompanyIdAndStatusAndDeletedAtIsNull(
                            companyId, Installation.InstallationStatus.cancelled
                    );

            deleted = installationRepository
                    .countByCompanyIdAndDeletedAtIsNotNull(companyId);
        }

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

    // Obtener los datos de la instalación para la auditoría.
    private Map<String, Object> getInstallationValues(
            Installation installation
    ) {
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
