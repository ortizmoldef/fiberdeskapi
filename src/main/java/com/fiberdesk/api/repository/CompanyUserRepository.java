package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.CompanyUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyUserRepository extends JpaRepository<CompanyUser, Long> {

    Optional<CompanyUser> findByUserIdAndCompanyIdAndIsActiveTrue(
            Long userId,
            Long companyId
    );

    Optional<CompanyUser> findByUserIdAndCompanyId(
            Long userId,
            Long companyId
    );

    List<CompanyUser> findByCompanyId(Long companyId);

    List<CompanyUser> findByCompanyIdAndIsActiveTrue(Long companyId);

    List<CompanyUser> findByUserId(Long userId);

    List<CompanyUser> findByUserIdAndIsActiveTrue(Long userId);

    boolean existsByUserIdAndCompanyId(Long userId, Long companyId);
}
