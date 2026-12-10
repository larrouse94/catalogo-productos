package com.ejemplo.catalogo.producto;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * API REST de productos.
 * <p>
 * El controlador solo recibe las peticiones HTTP y delega en {@link ProductoService},
 * donde está la lógica de negocio. Los errores (404, 409…) los traduce
 * {@link ManejadorErrores} a respuestas con formato ProblemDetail.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    /** Devuelve todos los productos ordenados por id. */
    @GetMapping
    public List<ProductoResponse> listar() {
        return service.listar();
    }

    /** Busca productos por nombre: /api/productos/buscar?texto=teclado */
    @GetMapping("/buscar")
    public List<ProductoResponse> buscar(@RequestParam String texto) {
        return service.buscar(texto);
    }

    /** Devuelve los productos con stock 0, para saber qué hay que reponer. */
    @GetMapping("/sin-stock")
    public List<ProductoResponse> sinStock() {
        return service.sinStock();
    }

    @GetMapping("/ejemplo")
    public ProductoResponse ejemplo() {
        return service.ejemplo();
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    /** Crea un producto y devuelve 201 con la URL del nuevo recurso en la cabecera Location. */
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/productos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }

    /** Borra un producto. Devuelve 204 sin cuerpo, o 404 si no existe. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
