package com.playnow.backend.excepcion;

import com.playnow.backend.dto.RespuestaDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Convierte los errores en respuestas JSON claras para quien consume la API.
 */
@RestControllerAdvice
public class ManejadorErrores {

    /** Datos que no cumplen las validaciones (campos vacíos o muy cortos): 400 Bad Request. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaDto> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new RespuestaDto(false, mensaje));
    }

    /** Cuerpo de la petición vacío o con JSON mal escrito: 400 Bad Request. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespuestaDto> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new RespuestaDto(false, "El cuerpo de la petición debe ser un JSON con usuario y contrasena"));
    }

    /** Usuario repetido en el registro: 409 Conflict. */
    @ExceptionHandler(UsuarioExistenteExcepcion.class)
    public ResponseEntity<RespuestaDto> manejarUsuarioExistente(UsuarioExistenteExcepcion ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new RespuestaDto(false, ex.getMessage()));
    }
}
