package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.Client;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByCompanyIdAndDeletedAtIsNull(Long companyId);

    List<Client> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Client.ClientStatus status
    );

    List<Client> findByCompanyIdAndNameContainingIgnoreCaseAndDeletedAtIsNull(
            Long companyId,
            String name
    );

    List<Client> findByCompanyIdAndDeletedAtIsNotNull(Long companyId);

    Optional<Client> findByIdAndCompanyIdAndDeletedAtIsNotNull(
            Long id,
            Long companyId
    );

    Optional<Client> findByIdAndCompanyIdAndDeletedAtIsNull(
            Long id,
            Long companyId
    );

    Page<Client> findByCompanyIdAndDeletedAtIsNull(
            Long companyId,
            Pageable pageable
    );

    Page<Client> findByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Client.ClientStatus status,
            Pageable pageable
    );

    Page<Client> findByCompanyIdAndNameContainingIgnoreCaseAndDeletedAtIsNull(
            Long companyId,
            String name,
            Pageable pageable
    );

    @Query("""
            SELECT c
            FROM Client c
            WHERE c.companyId = :companyId
              AND c.deletedAt IS NULL
              AND (
                    :name IS NULL
                    OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))
              )
              AND (
                    :email IS NULL
                    OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))
              )
              AND (
                    :phone IS NULL
                    OR c.phone LIKE CONCAT('%', :phone, '%')
              )
              AND (
                    :status IS NULL
                    OR c.status = :status
              )
            """)
    Page<Client> searchAdvanced(
            @Param("companyId") Long companyId,
            @Param("name") String name,
            @Param("email") String email,
            @Param("phone") String phone,
            @Param("status") Client.ClientStatus status,
            Pageable pageable
    );

    // Contar clientes activos (no eliminados)
    long countByCompanyIdAndStatusAndDeletedAtIsNull(
            Long companyId,
            Client.ClientStatus status
    );

    // Contar clientes eliminados
    long countByCompanyIdAndDeletedAtIsNotNull(Long companyId);

    // Contar todos los clientes no eliminados
    long countByCompanyIdAndDeletedAtIsNull(Long companyId);


}
