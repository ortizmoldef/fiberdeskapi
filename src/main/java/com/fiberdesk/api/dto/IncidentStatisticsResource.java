package com.fiberdesk.api.dto;

public record IncidentStatisticsResource(
        Long total,
        Long open,
        Long inProgress,
        Long resolved,
        Long closed,
        Long deleted,
        double resolutionPercentage
) {}
