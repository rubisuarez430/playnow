package com.playnow.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que el cliente envía para registrarse o iniciar sesión.
 * Ejemplo en JSON: { "usuario": "rubi", "contrasena": "123456" }
 *
 * @param usuario    nombre de usuario (mínimo 4 caracteres)
 * @param contrasena contraseña (mínimo 6 caracteres)
 */
public record CredencialesDto(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 50, message = "El usuario debe tener entre 4 y 50 caracteres")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        String contrasena) {
}
