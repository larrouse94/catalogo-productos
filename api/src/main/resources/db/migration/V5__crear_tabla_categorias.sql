-- CAT-1: Crear tabla categorias
CREATE TABLE categorias (
    id              BIGSERIAL       PRIMARY KEY,
    nombre          VARCHAR(100)    NOT NULL UNIQUE,
    descripcion     VARCHAR(255),
    activa          BOOLEAN         NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMPTZ     NOT NULL DEFAULT now(),
    actualizado_en  TIMESTAMPTZ     NOT NULL DEFAULT now()
);
