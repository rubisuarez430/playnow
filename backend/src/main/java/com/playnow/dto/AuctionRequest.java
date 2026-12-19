package com.playnow.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data to create an auction. Date rules (order and duration) are checked in AuctionService.
 */
public record AuctionRequest(
        @NotNull(message = "Seleccione el producto.")
        Integer productId,

        @NotNull(message = "La fecha de inicio es obligatoria.")
        LocalDateTime startDate,

        @NotNull(message = "La fecha de cierre es obligatoria.")
        LocalDateTime endDate,

        @NotNull(message = "El incremento mínimo es obligatorio.")
        @DecimalMin(value = "1000.00", message = "El incremento mínimo debe ser de al menos $1.000.")
        @DecimalMax(value = "10000000.00", message = "El incremento mínimo no puede superar $10.000.000.")
        @Digits(integer = 8, fraction = 2, message = "El incremento puede tener máximo 8 cifras enteras y 2 decimales.")
        BigDecimal minIncrement
) {
}
