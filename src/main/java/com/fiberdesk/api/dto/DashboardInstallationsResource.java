package com.fiberdesk.api.dto;

import java.util.List;

public record DashboardInstallationsResource(
        List<InstallationResource> installations,
        InstallationStatisticsResource statistics
) {}
