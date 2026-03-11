-- Añadir columnas para IVA y total con IVA en la tabla orders
ALTER TABLE orders
  ADD COLUMN IF NOT EXISTS vat DOUBLE DEFAULT 0,
  ADD COLUMN IF NOT EXISTS total_with_vat DOUBLE DEFAULT 0;

-- Nota: ejecutar este script contra la base de datos de desarrollo antes de desplegar.
