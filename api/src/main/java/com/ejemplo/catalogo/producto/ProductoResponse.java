package com.ejemplo.catalogo.producto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Lo que devuelve la API. Separado de la entidad para no exponer JPA. */
public record ProductoResponse(
        Long id,
        String sku,
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        boolean activo,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
    static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getSku(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getStock(), p.isActivo(), p.getCreadoEn(), p.getActualizadoEn());
    }
}
