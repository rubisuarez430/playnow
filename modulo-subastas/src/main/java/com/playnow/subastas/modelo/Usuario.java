package com.playnow.subastas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuario de PlayNow (tabla usuario). En este modulo solo se consulta:
 * los vendedores publican productos y los clientes hacen pujas.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "nombres", nullable = false)
    private String nombres;

    @Column(name = "apellidos", nullable = false)
    private String apellidos;

    @Column(name = "correo", nullable = false)
    private String correo;

    @Column(name = "rol", nullable = false)
    private String rol;

    @Column(name = "bloqueado", nullable = false)
    private boolean bloqueado;

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public String getRol() {
        return rol;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    /** Nombre completo para mostrar en pantalla. */
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
