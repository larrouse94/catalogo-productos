package com.ejemplo.catalogo.producto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsBySku(String sku);

    /** Productos activos con un stock concreto, ordenados por id. */
    List<Producto> findByStockAndActivoTrueOrderByIdAsc(int stock);
}
