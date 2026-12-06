package com.playnow.subastas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos del formulario para crear una subasta, con sus validaciones.
 * Las reglas entre fechas (orden y duracion) se validan en SubastaServicio.
 */
public class SubastaFormulario {

    public static final String FORMATO_FECHA = "yyyy-MM-dd'T'HH:mm";

    @NotNull(message = "Seleccione el producto.")
    private Integer idProducto;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(pattern = FORMATO_FECHA)
    private LocalDateTime fechaInicio;

    @NotNull(message = "La fecha de cierre es obligatoria.")
    @DateTimeFormat(pattern = FORMATO_FECHA)
    private LocalDateTime fechaFin;

    @NotNull(message = "El incremento mínimo es obligatorio.")
    @DecimalMin(value = "1000.00", message = "El incremento mínimo debe ser de al menos $1.000.")
    @DecimalMax(value = "10000000.00", message = "El incremento mínimo no puede superar $10.000.000.")
    @Digits(integer = 8, fraction = 2, message = "El incremento puede tener máximo 8 cifras enteras y 2 decimales.")
    private BigDecimal incrementoMinimo;

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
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
}
