package com.playnow.controller;

import com.playnow.dto.ApiResponses.ErrorResponse;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ConflictException;
import com.playnow.exception.InvalidCredentialsException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.exception.UserBlockedException;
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
 * Turns exceptions into JSON error responses with the right HTTP status.
 * Messages are written for the end user (Spanish).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** 400: the body does not pass validation. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalidData(MethodArgumentNotValidException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return respond(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos.", fields);
    }

    /** 400: malformed JSON or a value with the wrong type. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> unreadableBody() {
        return respond(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido o tiene valores con formato incorrecto.", null);
    }

    /** 400: a URL parameter has the wrong type (e.g. letters in an id). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> invalidParameter(MethodArgumentTypeMismatchException e) {
        return respond(HttpStatus.BAD_REQUEST, "El parámetro '" + e.getName() + "' no tiene un valor válido.", null);
    }

    /** 400: business rule not met. */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> businessRule(BusinessRuleException e) {
        Map<String, String> fields = e.getField() == null ? null : Map.of(e.getField(), e.getMessage());
        return respond(HttpStatus.BAD_REQUEST, e.getMessage(), fields);
    }

    /** 401: wrong email or password. */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> invalidCredentials(InvalidCredentialsException e) {
        return respond(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    /** 403: blocked user. */
    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<ErrorResponse> userBlocked(UserBlockedException e) {
        return respond(HttpStatus.FORBIDDEN, e.getMessage(), null);
    }

    /** 404: resource not found. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException e) {
        return respond(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    /** 409: the data already exists. */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> conflict(ConflictException e) {
        return respond(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    private ResponseEntity<ErrorResponse> respond(HttpStatus status, String message, Map<String, String> fields) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, fields);
        return ResponseEntity.status(status).body(body);
    }
}
