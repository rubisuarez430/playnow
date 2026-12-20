package com.playnow.controller;

import com.playnow.dto.ApiResponses.ErrorResponse;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ConflictException;
import com.playnow.exception.InvalidCredentialsException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.exception.UserBlockedException;
import com.playnow.exception.ForbiddenException;
import com.playnow.exception.TooManyRequestsException;
import com.playnow.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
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
@RestControllerAdvice(basePackages = "com.playnow.controller")
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    /** Prefix of the messages raised by the database triggers. */
    private static final String DB_RULE_PREFIX = "PLAYNOW: ";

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

    /** 401: missing, invalid or expired session token. */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> unauthorized(UnauthorizedException e) {
        return respond(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    /** 403: the user does not have permission. */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> forbidden(ForbiddenException e) {
        return respond(HttpStatus.FORBIDDEN, e.getMessage(), null);
    }

    /** 429: too many failed login attempts. */
    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ErrorResponse> tooManyRequests(TooManyRequestsException e) {
        return respond(HttpStatus.TOO_MANY_REQUESTS, e.getMessage(), null);
    }

    /** 409: two users changed the same auction at the same time (optimistic locking). */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> concurrentChange() {
        return respond(HttpStatus.CONFLICT,
                "Otra persona actualizó esta subasta al mismo tiempo. Revisa el precio actual e inténtalo de nuevo.", null);
    }

    /** 400: the uploaded file is too big or missing. */
    @ExceptionHandler({MaxUploadSizeExceededException.class, MissingServletRequestPartException.class,
            MultipartException.class})
    public ResponseEntity<ErrorResponse> invalidUpload() {
        return respond(HttpStatus.BAD_REQUEST, "Seleccione una imagen JPG, PNG o WEBP de máximo 2 MB.",
                Map.of("image", "Seleccione una imagen JPG, PNG o WEBP de máximo 2 MB."));
    }

    /** 400/409: a rule checked by the database (trigger or unique index). */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> databaseRule(DataAccessException e) {
        String message = e.getMostSpecificCause().getMessage();
        int index = message == null ? -1 : message.indexOf(DB_RULE_PREFIX);
        if (index >= 0) {
            String text = message.substring(index + DB_RULE_PREFIX.length()).split("\n")[0].trim();
            return respond(HttpStatus.BAD_REQUEST, text, null);
        }
        if (e instanceof DataIntegrityViolationException) {
            return respond(HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes.", null);
        }
        log.error("Error de base de datos", e);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado. Intente de nuevo.", null);
    }

    /** 500: any other error. The details go to the log, never to the user. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(Exception e) {
        log.error("Error inesperado", e);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado. Intente de nuevo.", null);
    }

    private ResponseEntity<ErrorResponse> respond(HttpStatus status, String message, Map<String, String> fields) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, fields);
        return ResponseEntity.status(status).body(body);
    }
}
