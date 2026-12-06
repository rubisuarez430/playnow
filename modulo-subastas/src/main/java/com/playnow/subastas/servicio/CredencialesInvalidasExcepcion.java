package com.playnow.subastas.servicio;

/**
 * Error del servicio: 401 - correo o contrasena incorrectos.
 */
public class CredencialesInvalidasExcepcion extends RuntimeException {

    public CredencialesInvalidasExcepcion(String mensaje) {
        super(mensaje);
    }
}
