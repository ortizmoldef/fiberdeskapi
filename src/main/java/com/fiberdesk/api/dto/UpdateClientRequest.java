package com.fiberdesk.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateClientRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
        String name,

        @Email(message = "El correo electrónico no tiene un formato válido.")
        @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres.")
        String email,

        @Size(max = 255, message = "El teléfono no puede superar los 255 caracteres.")
        String phone,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres.")
        String address,

        @NotBlank(message = "El plan es obligatorio.")
        @Size(max = 255, message = "El plan no puede superar los 255 caracteres.")
        String plan,

        LocalDate installationDate
) {
}
