package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.CompanySetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanySettingRepository extends JpaRepository<CompanySetting, Long> {

    Optional<CompanySetting> findByCompanyId(Long companyId);

    boolean existsByCompanyId(Long companyId);
}
