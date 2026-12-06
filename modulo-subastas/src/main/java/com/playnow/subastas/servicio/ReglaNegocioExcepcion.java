package com.playnow.subastas.servicio;

/**
 * Se lanza cuando una operacion no cumple una regla del negocio.
 * Indica el campo del formulario afectado (o null si es un error general).
 */
public class ReglaNegocioExcepcion extends RuntimeException {

    private final String campo;

    public ReglaNegocioExcepcion(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
