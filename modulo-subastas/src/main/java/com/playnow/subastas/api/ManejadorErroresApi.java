package com.playnow.subastas.api;

import com.playnow.subastas.api.dto.Respuestas.ErrorRespuesta;
import com.playnow.subastas.servicio.ConflictoExcepcion;
import com.playnow.subastas.servicio.CredencialesInvalidasExcepcion;
import com.playnow.subastas.servicio.RecursoNoEncontradoExcepcion;
import com.playnow.subastas.servicio.ReglaNegocioExcepcion;
import com.playnow.subastas.servicio.UsuarioBloqueadoExcepcion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte los errores de la API en respuestas JSON con el codigo HTTP adecuado.
 */
@RestControllerAdvice(basePackages = "com.playnow.subastas.api")
public class ManejadorErroresApi {

    /** 400: los datos enviados no cumplen las validaciones. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> campos.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos.", campos);
    }

    /** 400: el JSON esta mal escrito o un valor tiene un tipo incorrecto. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> jsonInvalido() {
        return responder(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido o tiene valores con formato incorrecto.", null);
    }

    /** 400: un parametro de la URL tiene un tipo incorrecto (por ejemplo, letras en un id). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRespuesta> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El parámetro '" + e.getName() + "' no tiene un valor válido.", null);
    }

    /** 400: la operacion no cumple una regla del negocio. */
    @ExceptionHandler(ReglaNegocioExcepcion.class)
    public ResponseEntity<ErrorRespuesta> reglaNegocio(ReglaNegocioExcepcion e) {
        Map<String, String> campos = e.getCampo() == null ? null : Map.of(e.getCampo(), e.getMessage());
        return responder(HttpStatus.BAD_REQUEST, e.getMessage(), campos);
    }

    /** 401: correo o contrasena incorrectos. */
    @ExceptionHandler(CredencialesInvalidasExcepcion.class)
    public ResponseEntity<ErrorRespuesta> credencialesInvalidas(CredencialesInvalidasExcepcion e) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    /** 403: usuario bloqueado. */
    @ExceptionHandler(UsuarioBloqueadoExcepcion.class)
    public ResponseEntity<ErrorRespuesta> usuarioBloqueado(UsuarioBloqueadoExcepcion e) {
        return responder(HttpStatus.FORBIDDEN, e.getMessage(), null);
    }

    /** 404: el recurso no existe. */
    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    public ResponseEntity<ErrorRespuesta> noEncontrado(RecursoNoEncontradoExcepcion e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    /** 409: el dato ya existe. */
    @ExceptionHandler(ConflictoExcepcion.class)
    public ResponseEntity<ErrorRespuesta> conflicto(ConflictoExcepcion e) {
        return responder(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    private ResponseEntity<ErrorRespuesta> responder(HttpStatus estado, String mensaje, Map<String, String> campos) {
        ErrorRespuesta cuerpo = new ErrorRespuesta(LocalDateTime.now(), estado.value(), estado.getReasonPhrase(), mensaje, campos);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
