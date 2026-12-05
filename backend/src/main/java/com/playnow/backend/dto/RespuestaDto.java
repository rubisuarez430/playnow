package com.playnow.backend.dto;

/**
 * Respuesta que devuelve la API en formato JSON.
 * Ejemplo: { "exito": true, "mensaje": "Autenticación satisfactoria" }
 *
 * @param exito   indica si la operación salió bien
 * @param mensaje texto que explica el resultado
 */
public record RespuestaDto(boolean exito, String mensaje) {
}
