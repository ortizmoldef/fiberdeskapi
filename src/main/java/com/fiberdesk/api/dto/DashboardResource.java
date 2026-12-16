package com.fiberdesk.api.dto;

import java.util.List;

public record DashboardResource(
        ClientStatisticsResource clients,
        InstallationStatisticsResource installations,
        TechnicianStatisticsResource technicians,
        IncidentStatisticsResource incidents,
        List<InstallationResource> recentInstallations,
        List<IncidentResource> recentIncidents
) {}