package com.ejemplo.catalogo.categoria;

import java.time.OffsetDateTime;

/** Lo que devuelve la API. Separado de la entidad para no exponer JPA. */
public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean activa,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
    static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(),
                c.isActiva(), c.getCreadoEn(), c.getActualizadoEn());
    }
}
