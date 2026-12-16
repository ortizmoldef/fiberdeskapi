package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicianRepository extends JpaRepository<User, Long> {

    // Obtener técnicos activos de una empresa
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = true
            """)
    List<User> findActiveTechniciansByCompany(
            @Param("companyId") Long companyId
    );

    // Obtener técnicos activos paginados de una empresa
    @Query(
            value = """
                    SELECT DISTINCT u
                    FROM User u
                    JOIN CompanyUser cu ON cu.userId = u.id
                    JOIN Role r ON r.id = cu.roleId
                    WHERE cu.companyId = :companyId
                      AND r.slug = 'technician'
                      AND cu.isActive = true
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT u.id)
                    FROM User u
                    JOIN CompanyUser cu ON cu.userId = u.id
                    JOIN Role r ON r.id = cu.roleId
                    WHERE cu.companyId = :companyId
                      AND r.slug = 'technician'
                      AND cu.isActive = true
                    """
    )
    Page<User> findActiveTechniciansByCompany(
            @Param("companyId") Long companyId,
            Pageable pageable
    );

    // Buscar técnicos activos por nombre
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = true
              AND LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    List<User> searchActiveTechniciansByName(
            @Param("companyId") Long companyId,
            @Param("name") String name
    );

    // Buscar técnicos activos por correo electrónico
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = true
              AND LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))
            """)
    List<User> searchActiveTechniciansByEmail(
            @Param("companyId") Long companyId,
            @Param("email") String email
    );

    // Obtener un técnico concreto de una empresa
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE u.id = :technicianId
              AND cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = true
            """)
    Optional<User> findActiveTechnicianByIdAndCompany(
            @Param("technicianId") Long technicianId,
            @Param("companyId") Long companyId
    );

    // Comprobar si un usuario es técnico activo de una empresa
    @Query("""
            SELECT COUNT(u) > 0
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE u.id = :technicianId
              AND cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = true
            """)
    boolean existsActiveTechnician(
            @Param("technicianId") Long technicianId,
            @Param("companyId") Long companyId
    );

    // Contar técnicos activos de una empresa
    @Query("""
        SELECT COUNT(DISTINCT u.id)
        FROM User u
        JOIN CompanyUser cu ON cu.userId = u.id
        JOIN Role r ON r.id = cu.roleId
        WHERE cu.companyId = :companyId
          AND r.slug = 'technician'
          AND cu.isActive = true
        """)
    long countActiveTechniciansByCompany(
            @Param("companyId") Long companyId
    );


    // Obtener técnicos inactivos de una empresa
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            JOIN Role r ON r.id = cu.roleId
            WHERE cu.companyId = :companyId
              AND r.slug = 'technician'
              AND cu.isActive = false
            """)
    List<User> findInactiveTechniciansByCompany(
            @Param("companyId") Long companyId
    );

    // Contar todos los usuarios con rol de técnico de una empresa,
// independientemente de si su vinculación está activa
    @Query("""
        SELECT COUNT(DISTINCT u.id)
        FROM User u
        JOIN CompanyUser cu ON cu.userId = u.id
        JOIN Role r ON r.id = cu.roleId
        WHERE cu.companyId = :companyId
          AND r.slug = 'technician'
        """)
    long countTechniciansByCompany(
            @Param("companyId") Long companyId
    );

}
