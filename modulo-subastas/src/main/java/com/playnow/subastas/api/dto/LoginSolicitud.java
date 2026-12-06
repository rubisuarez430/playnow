package com.playnow.subastas.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Datos para iniciar sesion.
 */
public record LoginSolicitud(
        @NotBlank(message = "El correo es obligatorio.") String correo,
        @NotBlank(message = "La contraseña es obligatoria.") String contrasena
) {
}
