package com.fiberdesk.api.controller;

import com.fiberdesk.api.dto.DashboardResource;
import com.fiberdesk.api.security.SecurityUtils;
import com.fiberdesk.api.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final SecurityUtils securityUtils;

    public DashboardController(
            DashboardService dashboardService,
            SecurityUtils securityUtils
    ) {
        this.dashboardService = dashboardService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('dashboard.view')")
    public DashboardResource getDashboard() {
        Long companyId = securityUtils.getCurrentCompanyId();

        return dashboardService.getDashboard(companyId);
    }
}