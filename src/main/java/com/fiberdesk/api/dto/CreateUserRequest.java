package com.fiberdesk.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 255, message = "El nombre no puede superar los 255 caracteres.")
        String name,

        @NotBlank(message = "El correo electrónico es obligatorio.")
        @Email(message = "El correo electrónico no tiene un formato válido.")
        @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres.")
        String email,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 8, max = 255, message = "La contraseña debe tener entre 8 y 255 caracteres.")
        String password,

        @NotNull(message = "El ID del rol es obligatorio.")
        @Min(value = 1, message = "El ID del rol debe estar entre 1 y 3.")
        @Max(value = 3, message = "El ID del rol debe estar entre 1 y 3.")
        Long roleId
) {
}
