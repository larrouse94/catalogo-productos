package com.ejemplo.catalogo.producto;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<ProductoResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    /** Busca productos por nombre (contiene el texto, sin distinguir mayúsculas). */
    public List<ProductoResponse> buscar(String texto) {
        // Se quitan los espacios de los extremos (habituales al copiar y pegar)
        return repository.findByNombreContainingIgnoreCaseOrderByIdAsc(texto.strip()).stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    /** Productos activos sin stock: los que hay que reponer (los desactivados no se reponen). */
    public List<ProductoResponse> sinStock() {
        return repository.findByStockAndActivoTrueOrderByIdAsc(0).stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    /** Producto ficticio de ejemplo. No se guarda en la base de datos. */
    public ProductoResponse ejemplo() {
        return new ProductoResponse(0L, "DEMO-002", "Producto de demostración",
                "Producto ficticio para probar la API", new BigDecimal("19.99"),
                10, true, null, null);
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new SkuDuplicadoException(request.sku());
        }
        Producto producto = new Producto(request.sku(), request.nombre(),
                request.descripcion(), request.precio());
        if (request.stock() != null) {
            producto.setStock(request.stock());
        }
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        return ProductoResponse.desde(repository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        if (!producto.getSku().equals(request.sku()) && repository.existsBySku(request.sku())) {
            throw new SkuDuplicadoException(request.sku());
        }
        producto.setSku(request.sku());
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        if (request.stock() != null) {
            producto.setStock(request.stock());
        }
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        return ProductoResponse.desde(repository.saveAndFlush(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductoNoEncontradoException(id);
        }
        repository.deleteById(id);
    }

    private Producto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }
}
