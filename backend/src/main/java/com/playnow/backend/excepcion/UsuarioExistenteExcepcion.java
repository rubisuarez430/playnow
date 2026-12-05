package com.playnow.backend.excepcion;

/** Se lanza cuando se intenta registrar un usuario que ya existe. */
public class UsuarioExistenteExcepcion extends RuntimeException {

    public UsuarioExistenteExcepcion(String nombreUsuario) {
        super("El usuario '" + nombreUsuario + "' ya está registrado");
    }
}
