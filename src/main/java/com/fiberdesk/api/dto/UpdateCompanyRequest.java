package com.fiberdesk.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCompanyRequest(

        @NotBlank(message = "El nombre de la empresa es obligatorio.")
        @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
        String name,

        @Size(max = 255, message = "El identificador fiscal no puede superar los 255 caracteres.")
        String taxId,

        @Email(message = "El correo electrónico no es válido.")
        @Size(max = 255, message = "El correo no puede superar los 255 caracteres.")
        String email,

        @Size(max = 30, message = "El teléfono no puede superar los 30 caracteres.")
        String phone,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres.")
        String address
) {}
