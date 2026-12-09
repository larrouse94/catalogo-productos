-- PROD-1: Añadir columna stock a productos
ALTER TABLE productos
    ADD COLUMN stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0);

-- Stock inicial para los productos de ejemplo
UPDATE productos SET stock = 25 WHERE sku = 'TEC-001';
UPDATE productos SET stock = 40 WHERE sku = 'RAT-001';
UPDATE productos SET stock = 8  WHERE sku = 'MON-001';
UPDATE productos SET stock = 120 WHERE sku = 'CAB-001';
