-- MT-5: Insertar la categoría Informática
INSERT INTO categorias (nombre, descripcion)
VALUES ('Informática', 'Teclados, ratones, monitores y accesorios de ordenador')
ON CONFLICT (nombre) DO NOTHING;
