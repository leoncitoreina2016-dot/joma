-- Script simplificado para agregar material_id
USE ponpaperconnect;

-- Primero, verificar si materials existe y crear si no
CREATE TABLE IF NOT EXISTS materials (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  description TEXT
) ENGINE=InnoDB;

-- Insertar materiales si no existen
INSERT IGNORE INTO materials (id, name, description) VALUES
(1, 'Cartón reciclado', 'Material ecológico para expositores'),
(2, 'Plástico reciclado', 'Soportes resistentes y sostenibles'),
(3, 'Madera certificada', 'Material natural para marcos'),
(4, 'Metal reciclado', 'Soportes duraderos y modernos');

-- Ahora agregar la columna material_id a products
ALTER TABLE products
ADD COLUMN IF NOT EXISTS material_id INT AFTER id;

-- Agregar clave foránea si no existe
-- (MySQL puede dar error si ya existe, por eso lo omitimos si falla)
ALTER TABLE products
ADD CONSTRAINT fk_products_material
FOREIGN KEY (material_id) REFERENCES materials(id)
ON DELETE SET NULL
ON UPDATE CASCADE;

DESCRIBE products;
