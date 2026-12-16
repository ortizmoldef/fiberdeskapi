package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    // Obtener todas las incidencias activas de una empresa
    List<Incident> findByCompanyIdAndDeletedAtIsNull(Long companyId);

    // Obtener incidencias activas paginadas
    Page<Incident> findByCompanyIdAndDeletedAtIsNull(
            Long companyId,
            Pageable pageable
    );

    // Obtener una incidencia concreta de una empresa
    Optional<Incident> findByIdAndCompanyIdAndDeletedAtIsNull(
            Long id,
            Long companyId
    );

    // Obtener incidencias por estado
    List<Incident> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Incident.IncidentStatus status
    );

    // Obtener incidencias por prioridad
    List<Incident> findByCompanyIdAndPriorityAndDeletedAtIsNull(
            Long companyId,
            Incident.IncidentPriority priority
    );

    // Obtener incidencias de un cliente
    List<Incident> findByCompanyIdAndClientIdAndDeletedAtIsNull(
            Long companyId,
            Long clientId
    );

    // Obtener incidencias asignadas a un técnico
    List<Incident> findByCompanyIdAndTechnicianIdAndDeletedAtIsNull(
            Long companyId,
            Long technicianId
    );

    // Obtener incidencias eliminadas
    List<Incident> findByCompanyIdAndDeletedAtIsNotNull(Long companyId);

    // Obtener una incidencia eliminada concreta
    Optional<Incident> findByIdAndCompanyIdAndDeletedAtIsNotNull(
            Long id,
            Long companyId
    );

    // Contar incidencias activas
    long countByCompanyIdAndDeletedAtIsNull(Long companyId);

    // Contar incidencias por estado
    long countByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Incident.IncidentStatus status
    );

    // Contar incidencias eliminadas
    long countByCompanyIdAndDeletedAtIsNotNull(Long companyId);
}
