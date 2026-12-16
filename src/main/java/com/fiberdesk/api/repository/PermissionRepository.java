package com.fiberdesk.api.repository;

import com.fiberdesk.api.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Permission> findByModule(String module);

    List<Permission> findAllByOrderByModuleAscNameAsc();
}
