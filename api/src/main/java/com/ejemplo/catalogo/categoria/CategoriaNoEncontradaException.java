package com.ejemplo.catalogo.categoria;

public class CategoriaNoEncontradaException extends RuntimeException {

    public CategoriaNoEncontradaException(Long id) {
        super("No existe la categoría con id " + id);
    }
}
