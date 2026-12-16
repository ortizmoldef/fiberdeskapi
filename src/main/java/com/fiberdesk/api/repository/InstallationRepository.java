package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.Installation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstallationRepository extends JpaRepository<Installation, Long> {

    // Obtener instalaciones activas de una empresa
    List<Installation> findByCompanyIdAndDeletedAtIsNull(Long companyId);


    // Obtener instalaciones por estado
    List<Installation> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status
    );

    // Obtener una instalación concreta de una empresa
    Optional<Installation> findByIdAndCompanyIdAndDeletedAtIsNull(
            Long id,
            Long companyId
    );

    // Obtener instalaciones eliminadas
    List<Installation> findByCompanyIdAndDeletedAtIsNotNull(Long companyId);

    // Obtener una instalación eliminada concreta
    Optional<Installation> findByIdAndCompanyIdAndDeletedAtIsNotNull(
            Long id,
            Long companyId
    );

    // Buscar instalaciones por cliente
    List<Installation> findByCompanyIdAndClientIdAndDeletedAtIsNull(
            Long companyId,
            Long clientId
    );

    // Buscar instalaciones por técnico
    List<Installation> findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId,
            Long technicianId
    );

    Page<Installation> findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId,
            Long technicianId,
            Pageable pageable
    );

    Page<Installation> findByCompanyIdAndDeletedAtIsNull(
            Long companyId,
            Pageable pageable
    );

    Page<Installation> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status,
            Pageable pageable
    );

    Page<Installation> findByCompanyIdAndClientIdAndDeletedAtIsNull(
            Long companyId,
            Long clientId,
            Pageable pageable
    );

    // Contar todas las instalaciones activas de una empresa
    long countByCompanyIdAndDeletedAtIsNull(Long companyId);

    // Contar instalaciones por estado
    long countByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Installation.InstallationStatus status
    );

    // Contar instalaciones eliminadas
    long countByCompanyIdAndDeletedAtIsNotNull(Long companyId);
}