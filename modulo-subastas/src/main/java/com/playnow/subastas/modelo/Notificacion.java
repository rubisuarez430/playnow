package com.playnow.subastas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Aviso para un usuario, por ejemplo cuando superan su puja o gana una subasta (tabla notificacion).
 */
@Entity
@Table(name = "notificacion")
public class Notificacion {

    public static final String PUJA_SUPERADA = "Puja superada";
    public static final String SUBASTA_GANADA = "Subasta ganada";
    public static final String NUEVA_PUJA = "Nueva puja";
    public static final String SUBASTA_FINALIZADA = "Subasta finalizada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Integer idNotificacion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo;

    @Column(name = "mensaje", nullable = false)
    private String mensaje;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "leida", nullable = false)
    private boolean leida;

    public Notificacion() {
    }

    public Notificacion(Usuario usuario, String tipo, String mensaje) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.mensaje = mensaje;
    }

    @PrePersist
    void asignarFechaHora() {
        if (fechaHora == null) {
            fechaHora = LocalDateTime.now();
        }
    }

    public Integer getIdNotificacion() {
        return idNotificacion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public boolean isLeida() {
        return leida;
    }

    public void setLeida(boolean leida) {
        this.leida = leida;
    }
}
