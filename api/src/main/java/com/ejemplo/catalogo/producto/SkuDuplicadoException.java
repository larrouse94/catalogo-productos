package com.ejemplo.catalogo.producto;

public class SkuDuplicadoException extends RuntimeException {

    public SkuDuplicadoException(String sku) {
        super("Ya existe un producto con SKU " + sku);
    }
}
