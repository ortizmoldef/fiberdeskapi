package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Obtener todos los usuarios de una empresa, activos e inactivos.
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            WHERE cu.companyId = :companyId
            """)
    Page<User> findUsersByCompany(
            @Param("companyId") Long companyId,
            Pageable pageable
    );

    // Obtener un usuario activo concreto de una empresa.
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            WHERE u.id = :userId
              AND cu.companyId = :companyId
              AND cu.isActive = true
            """)
    Optional<User> findUserByIdAndCompany(
            @Param("userId") Long userId,
            @Param("companyId") Long companyId
    );

    // Buscar usuarios por nombre, activos e inactivos.
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            WHERE cu.companyId = :companyId
              AND LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    Page<User> searchUsersByName(
            @Param("companyId") Long companyId,
            @Param("name") String name,
            Pageable pageable
    );

    // Buscar usuarios por correo, activos e inactivos.
    @Query("""
            SELECT DISTINCT u
            FROM User u
            JOIN CompanyUser cu ON cu.userId = u.id
            WHERE cu.companyId = :companyId
              AND LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))
            """)
    Page<User> searchUsersByEmail(
            @Param("companyId") Long companyId,
            @Param("email") String email,
            Pageable pageable
    );
}
