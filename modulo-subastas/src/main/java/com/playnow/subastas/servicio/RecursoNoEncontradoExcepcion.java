package com.playnow.subastas.servicio;

/**
 * Se lanza cuando se busca un producto o una subasta que no existe.
 */
public class RecursoNoEncontradoExcepcion extends RuntimeException {

    public RecursoNoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }
}
