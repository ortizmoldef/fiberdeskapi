package com.fiberdesk.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateInstallationRequest(

        @NotNull(message = "El cliente es obligatorio.")
        Long clientId,

        Long technicianId,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres.")
        String address,

        @NotBlank(message = "El plan es obligatorio.")
        @Size(max = 255, message = "El plan no puede superar los 255 caracteres.")
        String plan,

        LocalDate scheduledAt,

        @Size(max = 10000, message = "Las notas no pueden superar los 10000 caracteres.")
        String notes,

        @NotNull(message = "El estado es obligatorio.")
        InstallationStatus status
) {

    public enum InstallationStatus {
        scheduled,
        in_progress,
        completed,
        cancelled
    }
}