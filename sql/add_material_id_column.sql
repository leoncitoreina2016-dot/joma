-- Agregar columna material_id a la tabla products
USE ponpaperconnect;

-- Verificar si la columna ya existe
SET @column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = 'ponpaperconnect'
    AND TABLE_NAME = 'products'
    AND COLUMN_NAME = 'material_id'
);

-- Agregar la columna si no existe
ALTER TABLE products
ADD COLUMN material_id INT AFTER id;

-- Agregar la clave foránea
ALTER TABLE products
ADD CONSTRAINT fk_products_material
FOREIGN KEY (material_id) REFERENCES materials(id)
ON DELETE SET NULL
ON UPDATE CASCADE;

-- Verificar que se agregó correctamente
DESCRIBE products;

SELECT 'Columna material_id agregada exitosamente!' AS resultado;
