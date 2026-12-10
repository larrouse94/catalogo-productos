package com.ejemplo.catalogo.version;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Muestra qué versión de la API está desplegada. */
@RestController
@RequestMapping("/api/version")
public class VersionController {

    private final VersionService service;

    public VersionController(VersionService service) {
        this.service = service;
    }

    @GetMapping
    public VersionResponse version() {
        return service.actual();
    }
}
