package com.ejemplo.catalogo.categoria;

public class NombreCategoriaDuplicadoException extends RuntimeException {

    public NombreCategoriaDuplicadoException(String nombre) {
        super("Ya existe una categoría con nombre " + nombre);
    }
}
