package com.fiberdesk.api.service;

import com.fiberdesk.api.dto.DashboardResource;
import com.fiberdesk.api.dto.InstallationResource;
import com.fiberdesk.api.dto.IncidentResource;
import com.fiberdesk.api.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ClientService clientService;
    private final InstallationService installationService;
    private final TechnicianService technicianService;
    private final IncidentService incidentService;
    private final SecurityUtils securityUtils;

    public DashboardService(
            ClientService clientService,
            InstallationService installationService,
            TechnicianService technicianService,
            IncidentService incidentService,
            SecurityUtils securityUtils
    ) {
        this.clientService = clientService;
        this.installationService = installationService;
        this.technicianService = technicianService;
        this.incidentService = incidentService;
        this.securityUtils = securityUtils;
    }

    public DashboardResource getDashboard(Long companyId) {

        List<InstallationResource> recentInstallations =
                securityUtils.hasPermission("installations.view")
                        ? installationService.getRecentByCompany(companyId, 5)
                        .stream()
                        .map(InstallationResource::from)
                        .toList()
                        : List.of();

        List<IncidentResource> recentIncidents =
                securityUtils.hasPermission("incidents.view")
                        ? incidentService.getRecentByCompany(companyId, 5)
                        : List.of();

        return new DashboardResource(
                clientService.getStatistics(companyId),
                installationService.getStatistics(companyId),
                technicianService.getStatistics(companyId),
                incidentService.getStatistics(companyId),
                recentInstallations,
                recentIncidents
        );
    }
}
