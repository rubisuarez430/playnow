package com.playnow.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login credentials.
 */
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio.") String email,
        @NotBlank(message = "La contraseña es obligatoria.") String password
) {
}
