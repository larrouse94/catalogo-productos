package com.ejemplo.catalogo.categoria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba solo la capa web: el servicio está simulado, no hace falta base de datos. */
@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService service;

    @Test
    void listaLasCategorias() throws Exception {
        when(service.listar()).thenReturn(List.of(new CategoriaResponse(
                1L, "Periféricos", null, true, null, null)));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Periféricos"))
                .andExpect(jsonPath("$[0].activa").value(true));
    }

    @Test
    void devuelve404SiNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(new CategoriaNoEncontradaException(99L));

        mockMvc.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaUnaCategoriaSinNombre() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"descripcion": "Sin nombre"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
