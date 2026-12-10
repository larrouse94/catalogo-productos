package com.ejemplo.catalogo.producto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba solo la capa web: el servicio está simulado, no hace falta base de datos. */
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService service;

    @Test
    void listaLosProductos() throws Exception {
        when(service.listar()).thenReturn(List.of(new ProductoResponse(
                1L, "TEC-001", "Teclado mecánico", null, new BigDecimal("79.90"), 25, true, null, null)));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("TEC-001"))
                .andExpect(jsonPath("$[0].stock").value(25));
    }
 //
    @Test
    void devuelve404SiNoExiste() throws Exception {
        when(service.obtener(99L)).thenThrow(new ProductoNoEncontradoException(99L));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rechazaUnProductoSinNombre() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "X-001", "precio": 10.00}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaStockNegativo() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "X-002", "nombre": "Prueba", "precio": 5.00, "stock": -3}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devuelveElProductoDeEjemplo() throws Exception {
        when(service.ejemplo()).thenReturn(new ProductoResponse(
                0L, "DEMO-001", "Producto de ejemplo", null, new BigDecimal("19.99"), 10, true, null, null));

        mockMvc.perform(get("/api/productos/ejemplo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("DEMO-001"))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void listaLosProductosSinStock() throws Exception {
        when(service.sinStock()).thenReturn(List.of(new ProductoResponse(
                3L, "MON-001", "Monitor 27 pulgadas", null, new BigDecimal("289.00"), 0, true, null, null)));

        mockMvc.perform(get("/api/productos/sin-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("MON-001"))
                .andExpect(jsonPath("$[0].stock").value(0));
    }

    @Test
    void buscaProductosPorNombre() throws Exception {
        when(service.buscar("teclado")).thenReturn(List.of(new ProductoResponse(
                1L, "TEC-001", "Teclado mecánico", null, new BigDecimal("79.90"), 25, true, null, null)));

        mockMvc.perform(get("/api/productos/buscar").param("texto", "teclado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Teclado mecánico"));
    }
}
