package com.fiberdesk.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCompanySettingRequest(

        @NotBlank(message = "La zona horaria es obligatoria.")
        @Size(max = 255, message = "La zona horaria no puede superar los 255 caracteres.")
        String timezone,

        @NotBlank(message = "El idioma es obligatorio.")
        @Size(max = 255, message = "El idioma no puede superar los 255 caracteres.")
        String locale,

        @NotBlank(message = "La moneda es obligatoria.")
        @Pattern(regexp = "^[A-Z]{3}$", message = "La moneda debe tener un código ISO de tres letras.")
        String currency,

        Boolean emailNotifications,

        Boolean incidentNotifications,

        Boolean installationNotifications,

        @Min(value = 1, message = "La duración de instalación debe ser de al menos 1 minuto.")
        @Max(value = 1440, message = "La duración de instalación no puede superar 1440 minutos.")
        Integer defaultInstallationDuration,

        @Min(value = 1, message = "El tiempo de respuesta debe ser de al menos 1 hora.")
        @Max(value = 8760, message = "El tiempo de respuesta no puede superar 8760 horas.")
        Integer incidentResponseHours,

        Boolean requireTechnicianAssignment
) {}
