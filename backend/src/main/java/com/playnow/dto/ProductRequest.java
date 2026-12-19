package com.playnow.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Data to publish or update a product.
 * imageUrl and category are optional: a default image and the "other" category are used.
 */
public record ProductRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres.")
        @Pattern(regexp = "^[\\p{L}0-9 .,()/#'\"-]*$",
                message = "El nombre solo puede tener letras, números, espacios y los signos . , - ( ) / #")
        String name,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres.")
        @Pattern(regexp = "^[^<>{}]*$", message = "La descripción no puede tener los caracteres < > { }")
        String description,

        @NotNull(message = "El precio inicial es obligatorio.")
        @DecimalMin(value = "1000.00", message = "El precio inicial mínimo es $1.000.")
        @DecimalMax(value = "99999999.99", message = "El precio inicial máximo es $99.999.999.")
        @Digits(integer = 8, fraction = 2, message = "El precio puede tener máximo 8 cifras enteras y 2 decimales.")
        BigDecimal startingPrice,

        @Size(max = 255, message = "La URL no puede superar 255 caracteres.")
        @Pattern(regexp = "^(https?://\\S+)?$", message = "La URL debe empezar por http:// o https:// y no tener espacios.")
        String imageUrl,

        @Pattern(regexp = "^(sports|technology|collectibles|home|fashion|art|other)?$",
                message = "La categoría no es válida.")
        String category,

        @NotNull(message = "Seleccione el vendedor.")
        Integer sellerId
) {
}
