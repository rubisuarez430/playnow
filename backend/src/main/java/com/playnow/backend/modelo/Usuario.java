package com.playnow.backend.modelo;

/**
 * Usuario registrado en el sistema.
 * La contraseña nunca se guarda en texto plano, solo su versión cifrada.
 */
public class Usuario {

    private final String nombreUsuario;
    private final String contrasenaCifrada;

    public Usuario(String nombreUsuario, String contrasenaCifrada) {
        this.nombreUsuario = nombreUsuario;
        this.contrasenaCifrada = contrasenaCifrada;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenaCifrada() {
        return contrasenaCifrada;
    }
}
