package com.ejemplo.catalogo.producto;

import com.ejemplo.catalogo.categoria.CategoriaNoEncontradaException;
import com.ejemplo.catalogo.categoria.NombreCategoriaDuplicadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce las excepciones de negocio a respuestas HTTP (formato RFC 9457). */
@RestControllerAdvice
public class ManejadorErrores {

    private String contrasenia="micontrasenia";

    @ExceptionHandler(ProductoNoEncontradoException.class)
    ProblemDetail noEncontrado(ProductoNoEncontradoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(SkuDuplicadoException.class)
    ProblemDetail skuDuplicado(SkuDuplicadoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(CategoriaNoEncontradaException.class)
    ProblemDetail categoriaNoEncontrada(CategoriaNoEncontradaException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NombreCategoriaDuplicadoException.class)
    ProblemDetail nombreCategoriaDuplicado(NombreCategoriaDuplicadoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
}
