package com.fiberdesk.api.dto;

import com.fiberdesk.api.entity.Installation;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InstallationResource(

        Long id,
        Long companyId,
        Long clientId,
        Long technicianId,
        String address,
        String plan,
        LocalDate scheduledAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Installation.InstallationStatus status,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public static InstallationResource from(Installation installation) {

        return new InstallationResource(
                installation.getId(),
                installation.getCompanyId(),
                installation.getClientId(),
                installation.getTechnicianId(),
                installation.getAddress(),
                installation.getPlan(),
                installation.getScheduledAt(),
                installation.getStartedAt(),
                installation.getCompletedAt(),
                installation.getStatus(),
                installation.getNotes(),
                installation.getCreatedAt(),
                installation.getUpdatedAt()
        );
    }
}