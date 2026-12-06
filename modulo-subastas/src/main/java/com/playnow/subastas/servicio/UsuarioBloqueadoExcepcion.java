package com.playnow.subastas.servicio;

/**
 * Error del servicio: 403 - el usuario esta bloqueado.
 */
public class UsuarioBloqueadoExcepcion extends RuntimeException {

    public UsuarioBloqueadoExcepcion(String mensaje) {
        super(mensaje);
    }
}
