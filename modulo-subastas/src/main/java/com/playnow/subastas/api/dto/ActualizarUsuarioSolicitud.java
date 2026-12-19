package com.playnow.subastas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que el usuario puede cambiar desde su perfil.
 */
public record ActualizarUsuarioSolicitud(
        @NotBlank(message = "Los nombres son obligatorios.")
        @Size(min = 2, max = 100, message = "Los nombres deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los nombres solo pueden tener letras y espacios.")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los apellidos solo pueden tener letras y espacios.")
        String apellidos
) {
}
