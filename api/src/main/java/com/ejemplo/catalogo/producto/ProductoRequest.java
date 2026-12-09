package com.ejemplo.catalogo.producto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos que llegan en POST y PUT. */
public record ProductoRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 150) String nombre,
        String descripcion,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal precio,
        @PositiveOrZero Integer stock,
        Boolean activo
) {
}
