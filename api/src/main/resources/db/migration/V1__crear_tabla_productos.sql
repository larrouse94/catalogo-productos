-- PROD-1: Crear tabla productos
CREATE TABLE productos (
    id              BIGSERIAL       PRIMARY KEY,
    sku             VARCHAR(50)     NOT NULL UNIQUE,
    nombre          VARCHAR(150)    NOT NULL,
    descripcion     TEXT,
    precio          NUMERIC(10, 2)  NOT NULL CHECK (precio >= 0),
    activo          BOOLEAN         NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMPTZ     NOT NULL DEFAULT now(),
    actualizado_en  TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_productos_nombre ON productos (nombre);
