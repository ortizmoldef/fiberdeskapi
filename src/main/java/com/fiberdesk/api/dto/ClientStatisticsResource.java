package com.fiberdesk.api.dto;

public record ClientStatisticsResource(
        Long total,
        Long active,
        Long pending,
        Long suspended,
        Long deleted,
        double activePercentage
) {
}