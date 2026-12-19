package com.playnow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Profile data a user can change.
 */
public record UpdateUserRequest(
        @NotBlank(message = "Los nombres son obligatorios.")
        @Size(min = 2, max = 100, message = "Los nombres deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los nombres solo pueden tener letras y espacios.")
        String firstName,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los apellidos solo pueden tener letras y espacios.")
        String lastName
) {
}
