package com.playnow.subastas.controlador;

import com.playnow.subastas.servicio.RecursoNoEncontradoExcepcion;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Muestra una pagina de error amigable cuando no existe el recurso buscado.
 */
@ControllerAdvice(basePackages = "com.playnow.subastas.controlador")
public class ManejadorErrores {

    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String recursoNoEncontrado(RecursoNoEncontradoExcepcion e, Model modelo) {
        modelo.addAttribute("mensaje", e.getMessage());
        return "error-pagina";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String parametroInvalido(Model modelo) {
        modelo.addAttribute("mensaje", "La dirección tiene un valor no válido.");
        return "error-pagina";
    }
}
