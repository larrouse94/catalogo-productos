package com.ejemplo.catalogo.categoria;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<CategoriaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(CategoriaResponse::desde)
                .toList();
    }

    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.desde(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (repository.existsByNombre(request.nombre())) {
            throw new NombreCategoriaDuplicadoException(request.nombre());
        }
        Categoria categoria = new Categoria(request.nombre(), request.descripcion());
        if (request.activa() != null) {
            categoria.setActiva(request.activa());
        }
        return CategoriaResponse.desde(repository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        if (!categoria.getNombre().equals(request.nombre()) && repository.existsByNombre(request.nombre())) {
            throw new NombreCategoriaDuplicadoException(request.nombre());
        }
        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        if (request.activa() != null) {
            categoria.setActiva(request.activa());
        }
        return CategoriaResponse.desde(repository.saveAndFlush(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new CategoriaNoEncontradaException(id);
        }
        repository.deleteById(id);
    }

    private Categoria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontradaException(id));
    }
}
