package com.fiberdesk.api.dto;

import java.util.List;

public record DashboardTechniciansResource(
        List<TechnicianResource> technicians,
        TechnicianStatisticsResource statistics
) {}