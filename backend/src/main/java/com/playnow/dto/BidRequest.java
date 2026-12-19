package com.playnow.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Data to place a bid. The minimum amount rule is checked in AuctionService.
 */
public record BidRequest(
        @NotNull(message = "Seleccione el usuario que hace la puja.")
        Integer userId,

        @NotNull(message = "El monto de la puja es obligatorio.")
        @DecimalMin(value = "1.00", message = "El monto debe ser mayor que cero.")
        @DecimalMax(value = "99999999.99", message = "El monto máximo permitido es $99.999.999.")
        @Digits(integer = 8, fraction = 2, message = "El monto puede tener máximo 8 cifras enteras y 2 decimales.")
        BigDecimal amount
) {
}
