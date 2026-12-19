package com.playnow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Data to register a new client. Validation messages are shown to the user (Spanish).
 */
public record RegisterRequest(
        @NotBlank(message = "Los nombres son obligatorios.")
        @Size(min = 2, max = 100, message = "Los nombres deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los nombres solo pueden tener letras y espacios.")
        String firstName,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[\\p{L} ]+$", message = "Los apellidos solo pueden tener letras y espacios.")
        String lastName,

        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.")
        @Size(max = 150, message = "El correo no puede superar 150 caracteres.")
        String email,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "La contraseña debe tener al menos una letra y un número.")
        String password,

        @NotNull(message = "La fecha de nacimiento es obligatoria.")
        @Past(message = "La fecha de nacimiento debe ser una fecha pasada.")
        LocalDate birthDate
) {
}
