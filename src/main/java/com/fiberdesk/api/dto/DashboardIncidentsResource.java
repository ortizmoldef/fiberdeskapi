package com.fiberdesk.api.dto;

import java.util.List;

public record DashboardIncidentsResource(
        List<IncidentResource> incidents,
        IncidentStatisticsResource statistics
) {}