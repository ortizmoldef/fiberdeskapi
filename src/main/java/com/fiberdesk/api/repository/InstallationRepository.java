package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.Installation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstallationRepository extends JpaRepository<Installation, Long> {

    // Instalaciones activas de una empresa
    List<Installation> findByCompanyIdAndDeletedAtIsNull(Long companyId);

    Page<Installation> findByCompanyIdAndDeletedAtIsNull(
            Long companyId, Pageable pageable
    );

    // Instalaciones por estado
    List<Installation> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status
    );

    Page<Installation> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status,
            Pageable pageable
    );

    // Instalación concreta de una empresa
    Optional<Installation> findByIdAndCompanyIdAndDeletedAtIsNull(
            Long id, Long companyId
    );

    // Instalaciones eliminadas
    List<Installation> findByCompanyIdAndDeletedAtIsNotNull(Long companyId);

    Optional<Installation> findByIdAndCompanyIdAndDeletedAtIsNotNull(
            Long id, Long companyId
    );

    // Instalaciones de un cliente
    List<Installation> findByCompanyIdAndClientIdAndDeletedAtIsNull(
            Long companyId, Long clientId
    );

    Page<Installation> findByCompanyIdAndClientIdAndDeletedAtIsNull(
            Long companyId, Long clientId, Pageable pageable
    );

    // Instalaciones de un técnico
    List<Installation> findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId, Long technicianId
    );

    Page<Installation> findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId, Long technicianId, Pageable pageable
    );

    // Instalaciones de un técnico por estado
    List<Installation> findByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Installation.InstallationStatus status
    );

    Page<Installation> findByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Installation.InstallationStatus status,
            Pageable pageable
    );

    // Instalaciones de un técnico por cliente
    List<Installation> findByCompanyIdAndTechnicianIdAndClientIdAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Long clientId
    );

    Page<Installation> findByCompanyIdAndTechnicianIdAndClientIdAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Long clientId,
            Pageable pageable
    );

    // Instalación concreta asignada a un técnico
    Optional<Installation> findByIdAndCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long id, Long companyId, Long technicianId
    );

    // Instalaciones eliminadas de un técnico
    List<Installation> findByCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
            Long companyId, Long technicianId
    );

    Optional<Installation> findByIdAndCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
            Long id, Long companyId, Long technicianId
    );

    // Estadísticas de instalaciones de un técnico
    long countByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId, Long technicianId
    );

    long countByCompanyIdAndTechnicianIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Installation.InstallationStatus status
    );

    long countByCompanyIdAndTechnicianIdAndDeletedAtIsNotNull(
            Long companyId, Long technicianId
    );

    // Estadísticas generales de una empresa
    long countByCompanyIdAndDeletedAtIsNull(Long companyId);

    long countByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status
    );

    long countByCompanyIdAndDeletedAtIsNotNull(Long companyId);
}
