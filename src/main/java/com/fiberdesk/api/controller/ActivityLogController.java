package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.ActivityLogResource;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.ActivityLogService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit")
public class ActivityLogController {

    private final ActivityLogService activityLogService;
    private final SecurityUtils securityUtils;

    public ActivityLogController(
            ActivityLogService activityLogService,
            SecurityUtils securityUtils
    ) {
        this.activityLogService = activityLogService;
        this.securityUtils = securityUtils;
    }

    // Obtener registros de auditoría de la empresa
    @GetMapping
    @PreAuthorize("hasAuthority('audit.view')")
    public Page<ActivityLogResource> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "El número de página no puede ser negativo."
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "El tamaño de página debe estar entre 1 y 100."
            );
        }

        Long companyId = securityUtils.getCurrentCompanyId();

        return activityLogService.getAllByCompany(
                companyId,
                page,
                size
        );
    }
}
