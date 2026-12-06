package com.playnow.subastas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Subasta de un producto con fecha de inicio, fecha de cierre y precio actual (tabla subasta).
 */
@Entity
@Table(name = "subasta")
public class Subasta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_subasta")
    private Integer idSubasta;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "incremento_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal incrementoMinimo;

    @Column(name = "precio_actual", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioActual;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado = EstadoSubasta.ACTIVA;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ganador")
    private Usuario ganador;

    /** Indica si la subasta recibe pujas en este momento. */
    public boolean isAbierta() {
        LocalDateTime ahora = LocalDateTime.now();
        return EstadoSubasta.ACTIVA.equals(estado)
                && !ahora.isBefore(fechaInicio)
                && ahora.isBefore(fechaFin);
    }

    /** Indica si la subasta esta programada pero todavia no empieza. */
    public boolean isProgramada() {
        return EstadoSubasta.ACTIVA.equals(estado) && LocalDateTime.now().isBefore(fechaInicio);
    }

    /** Monto minimo que debe tener la siguiente puja. */
    public BigDecimal getPujaMinima() {
        return precioActual.add(incrementoMinimo);
    }

    public Integer getIdSubasta() {
        return idSubasta;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }

    public BigDecimal getIncrementoMinimo() {
        return incrementoMinimo;
    }

    public void setIncrementoMinimo(BigDecimal incrementoMinimo) {
        this.incrementoMinimo = incrementoMinimo;
    }

    public BigDecimal getPrecioActual() {
        return precioActual;
    }

    public void setPrecioActual(BigDecimal precioActual) {
        this.precioActual = precioActual;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Usuario getGanador() {
        return ganador;
    }

    public void setGanador(Usuario ganador) {
        this.ganador = ganador;
    }
}
