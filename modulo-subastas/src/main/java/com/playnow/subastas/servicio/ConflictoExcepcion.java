package com.playnow.subastas.servicio;

/**
 * Error del servicio: 409 - el dato ya existe (por ejemplo, un correo ya registrado).
 */
public class ConflictoExcepcion extends RuntimeException {

    public ConflictoExcepcion(String mensaje) {
        super(mensaje);
    }
}
