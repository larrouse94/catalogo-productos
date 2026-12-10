package com.ejemplo.catalogo.version;

import java.time.Instant;

/** Versión de la API y fecha en la que se compiló. */
public record VersionResponse(String version, Instant compilada) {
}
