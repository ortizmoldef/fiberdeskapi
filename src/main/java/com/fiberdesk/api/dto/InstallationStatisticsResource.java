package com.fiberdesk.api.dto;

public record InstallationStatisticsResource(
        Long total,
        Long scheduled,
        Long inProgress,
        Long completed,
        Long cancelled,
        Long deleted,
        double completionPercentage
) {
}