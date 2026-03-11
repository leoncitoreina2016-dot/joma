USE ponpaperconnect;

ALTER TABLE products ADD COLUMN image_url VARCHAR(255) DEFAULT 'img/producte1.jpg';

UPDATE products SET image_url = 'img/producte1.jpg' WHERE id = 1;
UPDATE products SET image_url = 'img/producte2.jpg' WHERE id = 2;
UPDATE products SET image_url = 'img/producte3.jpg' WHERE id = 3;
UPDATE products SET image_url = 'img/producte4.jpg' WHERE id = 4;
UPDATE products SET image_url = 'img/producte5.jpg' WHERE id = 5;
UPDATE products SET image_url = 'img/producte6.jpg' WHERE id = 6;
UPDATE products SET image_url = 'img/producte7.jpg' WHERE id = 7;
UPDATE products SET image_url = 'img/producte8.jpg' WHERE id = 8;
UPDATE products SET image_url = 'img/producte1.jpg' WHERE id = 9;

-- Verificar los cambios
SELECT id, name, image_url FROM products;
