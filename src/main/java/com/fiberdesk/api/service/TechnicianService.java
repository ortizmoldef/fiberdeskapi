package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.CreateTechnicianRequest;
import com.fiberdesk.api.dto.TechnicianResource;
import com.fiberdesk.api.dto.TechnicianStatisticsResource;
import com.fiberdesk.api.dto.UpdateTechnicianRequest;
import com.fiberdesk.api.entity.CompanyUser;
import com.fiberdesk.api.entity.Role;
import com.fiberdesk.api.entity.User;
import com.fiberdesk.api.exception.ResourceNotFoundException;
import com.fiberdesk.api.repository.CompanyUserRepository;
import com.fiberdesk.api.repository.RoleRepository;
import com.fiberdesk.api.repository.TechnicianRepository;
import com.fiberdesk.api.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TechnicianService {

    private final TechnicianRepository technicianRepository;
    private final UserRepository userRepository;
    private final CompanyUserRepository companyUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public TechnicianService(
            TechnicianRepository technicianRepository,
            UserRepository userRepository,
            CompanyUserRepository companyUserRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService
    ) {
        this.technicianRepository = technicianRepository;
        this.userRepository = userRepository;
        this.companyUserRepository = companyUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    // Obtener técnicos activos de una empresa
    public List<TechnicianResource> getAllByCompany(Long companyId) {
        return technicianRepository.findActiveTechniciansByCompany(companyId)
                .stream()
                .map(TechnicianResource::from)
                .toList();
    }

    // Obtener técnicos inactivos de una empresa
    public List<TechnicianResource> getInactiveByCompany(Long companyId) {
        return technicianRepository.findInactiveTechniciansByCompany(companyId)
                .stream()
                .map(TechnicianResource::from)
                .toList();
    }

    // Obtener técnicos activos paginados
    public Page<TechnicianResource> getAllPaginated(
            Long companyId,
            Pageable pageable
    ) {
        return technicianRepository
                .findActiveTechniciansByCompany(companyId, pageable)
                .map(TechnicianResource::from);
    }

    // Buscar técnicos activos por nombre
    public List<TechnicianResource> searchByName(
            Long companyId,
            String name
    ) {
        return technicianRepository
                .searchActiveTechniciansByName(companyId, name.trim())
                .stream()
                .map(TechnicianResource::from)
                .toList();
    }

    // Buscar técnicos activos por correo electrónico
    public List<TechnicianResource> searchByEmail(
            Long companyId,
            String email
    ) {
        return technicianRepository
                .searchActiveTechniciansByEmail(companyId, email.trim())
                .stream()
                .map(TechnicianResource::from)
                .toList();
    }

    // Obtener un técnico por ID dentro de una empresa
    public TechnicianResource getById(Long technicianId, Long companyId) {
        User technician = technicianRepository
                .findActiveTechnicianByIdAndCompany(technicianId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        return TechnicianResource.from(technician);
    }

    // Obtener estadísticas de técnicos de una empresa
    public TechnicianStatisticsResource getStatistics(Long companyId) {
        long total = technicianRepository.countTechniciansByCompany(companyId);
        long active = technicianRepository.countActiveTechniciansByCompany(companyId);

        return new TechnicianStatisticsResource(total, active);
    }

    // Crear un técnico y asociarlo a una empresa
    @Transactional
    public TechnicianResource create(
            Long companyId,
            CreateTechnicianRequest request
    ) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario registrado con ese correo electrónico."
            );
        }

        Role technicianRole = roleRepository.findBySlug("technician")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el rol de técnico."
                        )
                );

        LocalDateTime now = LocalDateTime.now();

        User technician = new User();
        technician.setName(request.name().trim());
        technician.setEmail(email);
        technician.setPassword(passwordEncoder.encode(request.password()));
        technician.setCreatedAt(now);
        technician.setUpdatedAt(now);

        User savedTechnician = userRepository.save(technician);

        CompanyUser companyUser = new CompanyUser();
        companyUser.setCompanyId(companyId);
        companyUser.setUserId(savedTechnician.getId());
        companyUser.setRoleId(technicianRole.getId());
        companyUser.setIsActive(true);
        companyUser.setCreatedAt(now);
        companyUser.setUpdatedAt(now);

        companyUserRepository.save(companyUser);

        auditService.log(
                "created",
                "technicians",
                "Se ha creado el técnico " + savedTechnician.getName() + ".",
                "Technician",
                savedTechnician.getId(),
                null,
                getTechnicianValues(savedTechnician, companyUser)
        );

        return TechnicianResource.from(savedTechnician);
    }

    // Actualizar los datos de un técnico
    @Transactional
    public TechnicianResource update(
            Long technicianId,
            Long companyId,
            UpdateTechnicianRequest request
    ) {
        User technician = technicianRepository
                .findActiveTechnicianByIdAndCompany(technicianId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(
                        technicianId,
                        companyId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        Map<String, Object> oldValues =
                getTechnicianValues(technician, companyUser);

        String email = request.email().trim().toLowerCase();

        userRepository.findByEmail(email)
                .filter(existingUser ->
                        !existingUser.getId().equals(technicianId)
                )
                .ifPresent(existingUser -> {
                    throw new IllegalArgumentException(
                            "Ya existe otro usuario registrado con ese correo electrónico."
                    );
                });

        technician.setName(request.name().trim());
        technician.setEmail(email);
        technician.setUpdatedAt(LocalDateTime.now());

        User updatedTechnician = userRepository.save(technician);

        auditService.log(
                "updated",
                "technicians",
                "Se ha actualizado el técnico " + updatedTechnician.getName() + ".",
                "Technician",
                updatedTechnician.getId(),
                oldValues,
                getTechnicianValues(updatedTechnician, companyUser)
        );

        return TechnicianResource.from(updatedTechnician);
    }

    // Desactivar un técnico dentro de una empresa
    @Transactional
    public void deactivate(Long technicianId, Long companyId) {

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyIdAndIsActiveTrue(
                        technicianId,
                        companyId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        boolean isTechnician = technicianRepository
                .existsActiveTechnician(technicianId, companyId);

        if (!isTechnician) {
            throw new ResourceNotFoundException("Técnico no encontrado.");
        }

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("isActive", true);

        companyUser.setIsActive(false);
        companyUser.setUpdatedAt(LocalDateTime.now());

        companyUserRepository.save(companyUser);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("isActive", false);

        auditService.log(
                "deactivated",
                "technicians",
                "Se ha desactivado el técnico " + technician.getName() + ".",
                "Technician",
                technicianId,
                oldValues,
                newValues
        );
    }

    // Reactivar un técnico dentro de una empresa
    @Transactional
    public void reactivate(Long technicianId, Long companyId) {

        CompanyUser companyUser = companyUserRepository
                .findByUserIdAndCompanyId(technicianId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        Role technicianRole = roleRepository.findBySlug("technician")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el rol de técnico."
                        )
                );

        if (!companyUser.getRoleId().equals(technicianRole.getId())) {
            throw new ResourceNotFoundException("Técnico no encontrado.");
        }

        if (companyUser.getIsActive()) {
            throw new IllegalArgumentException(
                    "El técnico ya está activo."
            );
        }

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Técnico no encontrado.")
                );

        Map<String, Object> oldValues = new LinkedHashMap<>();
        oldValues.put("isActive", false);

        companyUser.setIsActive(true);
        companyUser.setUpdatedAt(LocalDateTime.now());

        companyUserRepository.save(companyUser);

        Map<String, Object> newValues = new LinkedHashMap<>();
        newValues.put("isActive", true);

        auditService.log(
                "reactivated",
                "technicians",
                "Se ha reactivado el técnico " + technician.getName() + ".",
                "Technician",
                technicianId,
                oldValues,
                newValues
        );
    }

    // Obtener los datos del técnico para la auditoría
    private Map<String, Object> getTechnicianValues(
            User technician,
            CompanyUser companyUser
    ) {
        Map<String, Object> values = new LinkedHashMap<>();

        values.put("name", technician.getName());
        values.put("email", technician.getEmail());
        values.put("companyId", companyUser.getCompanyId());
        values.put("roleId", companyUser.getRoleId());
        values.put("isActive", companyUser.getIsActive());

        return values;
    }
}
