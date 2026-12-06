package com.playnow.subastas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Datos del formulario para hacer una puja, con sus validaciones.
 * La regla del monto minimo segun el precio actual se valida en SubastaServicio.
 */
public class PujaFormulario {

    @NotNull(message = "Seleccione el usuario que hace la puja.")
    private Integer idUsuario;

    @NotNull(message = "El monto de la puja es obligatorio.")
    @DecimalMin(value = "1.00", message = "El monto debe ser mayor que cero.")
    @DecimalMax(value = "99999999.99", message = "El monto máximo permitido es $99.999.999.")
    @Digits(integer = 8, fraction = 2, message = "El monto puede tener máximo 8 cifras enteras y 2 decimales.")
    private BigDecimal monto;

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
