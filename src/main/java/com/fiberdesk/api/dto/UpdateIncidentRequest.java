package com.fiberdesk.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateIncidentRequest(

        @NotNull(message = "El cliente es obligatorio.")
        Long clientId,

        Long technicianId,

        @NotBlank(message = "El título es obligatorio.")
        @Size(max = 255, message = "El título no puede superar los 255 caracteres.")
        String title,

        @NotBlank(message = "La descripción es obligatoria.")
        String description,

        @NotBlank(message = "La prioridad es obligatoria.")
        String priority,

        @NotBlank(message = "El estado es obligatorio.")
        String status,

        String notes

) {}
