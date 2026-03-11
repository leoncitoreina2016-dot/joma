-- Script de importación de productos enviado por el usuario
-- Usa INSERT ... ON DUPLICATE KEY UPDATE para crear o actualizar por `id`.
-- Ejecutar en la base de datos `ponpaperconnect` (MySQL 8+).

USE ponpaperconnect;

-- Mapeo de materiales (según `sql/schema.sql`):
-- 1 = 'Cartón reciclado'
-- 2 = 'Plástico reciclado'
-- 3 = 'Madera certificada'
-- 4 = 'Metal reciclado'

INSERT INTO products (id, material_id, name, description, price, stock, image_url)
VALUES
(6, 1, 'Expositor de producto', 'Expositor individual para productos', 18.00, 40, 'img/producte6.jpg'),
(1, 1, 'Expositor para folletos A4', 'Expositor vertical para folletos tamaño A4', 15.50, 50, 'img/producte1.jpg'),
(2, 1, 'Expositor para folletos A5', 'Expositor compacto para folletos tamaño A5', 12.00, 30, 'img/producte2.jpg'),
(4, 3, 'Marco portacarteles 40x60', 'Marco de madera para carteles grandes', 35.00, 15, 'img/producte4.jpg'),
(9, 1, 'Portaprecios', 'Soporte para etiquetas de precios', 5.00, 200, 'img/producte1.jpg'),
(8, 3, 'Regalo promocional', 'Artículos promocionales personalizados', 8.50, 100, 'img/producte8.jpg'),
(5, 4, 'Sistema de exposición modular', 'Sistema completo de exposición personalizable', 85.00, 10, 'img/producte5.jpg'),
(7, 2, 'Soporte de cartelería', 'Soporte metálico para carteles exteriores', 45.00, 25, 'img/producte7.jpg'),
(3, 2, 'Soporte merchandising', 'Soporte versátil para productos promocionales', 25.00, 20, 'img/producte3.jpg')
ON DUPLICATE KEY UPDATE
  material_id = VALUES(material_id),
  name = VALUES(name),
  description = VALUES(description),
  price = VALUES(price),
  stock = VALUES(stock),
  image_url = VALUES(image_url);

-- Nota:
-- - El script fija explícitamente `id` para que coincida con las referencias existentes.
-- - Si prefieres dejar que MySQL asigne `id` automáticamente, elimina la columna `id` de la lista
--   de columnas en el INSERT (y no uses ON DUPLICATE KEY).
-- - Ejecuta esto en MySQL Workbench o desde la línea de comandos (instrucciones abajo).
