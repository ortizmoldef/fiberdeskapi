package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.Incident;

import java.time.LocalDateTime;

public record IncidentResource(
        Long id,
        Long companyId,
        Long clientId,
        Long technicianId,
        String title,
        String description,
        String priority,
        String status,
        LocalDateTime reportedAt,
        LocalDateTime resolvedAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static IncidentResource from(Incident incident) {
        return new IncidentResource(
                incident.getId(),
                incident.getCompanyId(),
                incident.getClientId(),
                incident.getTechnicianId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getPriority().name(),
                incident.getStatus().name(),
                incident.getReportedAt(),
                incident.getResolvedAt(),
                incident.getNotes(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }
}
