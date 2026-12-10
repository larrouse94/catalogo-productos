package com.ejemplo.catalogo.version;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Service;

@Service
public class VersionService {

    /** Versión que se muestra si la API no se ha compilado con Maven (por ejemplo, desde el IDE). */
    static final String SIN_VERSION = "desarrollo";

    private final ObjectProvider<BuildProperties> buildProperties;

    public VersionService(ObjectProvider<BuildProperties> buildProperties) {
        this.buildProperties = buildProperties;
    }

    /** Lee la versión del build-info.properties que genera Maven al compilar. */
    public VersionResponse actual() {
        BuildProperties build = buildProperties.getIfAvailable();
        if (build == null) {
            return new VersionResponse(SIN_VERSION, null);
        }
        return new VersionResponse(build.getVersion(), build.getTime());
    }
}
