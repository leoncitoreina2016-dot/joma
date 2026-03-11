-- Esquema para PONPAPERConnect
CREATE DATABASE IF NOT EXISTS ponpaperconnect CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE ponpaperconnect;

CREATE TABLE roles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  role_id INT NOT NULL,
  name VARCHAR(150) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  phone VARCHAR(50),
  address VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE materials (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  description TEXT
) ENGINE=InnoDB;

CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  material_id INT,
  name VARCHAR(200) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) DEFAULT 0.00,
  stock INT DEFAULT 0,
  image_url VARCHAR(255) DEFAULT 'img/producte1.jpg',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE product_images (
  id INT AUTO_INCREMENT PRIMARY KEY,
  product_id INT NOT NULL,
  path VARCHAR(255) NOT NULL,
  alt VARCHAR(255),
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE quotes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT,
  total DECIMAL(10,2) DEFAULT 0.00,
  status VARCHAR(50) DEFAULT 'pending',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE cart_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity INT DEFAULT 1,
  added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE ON UPDATE CASCADE,
  UNIQUE KEY unique_user_product (user_id, product_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  quote_id INT,
  product_id INT,
  user_id INT,
  quantity INT DEFAULT 1,
  status VARCHAR(50) DEFAULT 'received',
  total DECIMAL(10,2) DEFAULT 0.00,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (quote_id) REFERENCES quotes(id) ON DELETE SET NULL ON UPDATE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL ON UPDATE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Inserciones iniciales
INSERT INTO roles (name) VALUES ('ADMIN'), ('COMMERCIAL'), ('TECHNICIAN'), ('CLIENT');

-- Ejemplo: usuario admin (cambia la contraseña y usa hash bcrypt en producción)
INSERT INTO users (role_id, name, email, password_hash) VALUES
(1, 'Admin', 'admin@ponpaper.local', 'changeme');

-- Materiales de ejemplo
INSERT INTO materials (name, description) VALUES
('Cartón reciclado', 'Material ecológico para expositores'),
('Plástico reciclado', 'Soportes resistentes y sostenibles'),
('Madera certificada', 'Material natural para marcos'),
('Metal reciclado', 'Soportes duraderos y modernos');

-- Productos de ejemplo
INSERT INTO products (material_id, name, description, price, stock, image_url) VALUES
(1, 'Expositor para folletos A4', 'Expositor vertical para folletos tamaño A4', 15.50, 50, 'img/producte1.jpg'),
(1, 'Expositor para folletos A5', 'Expositor compacto para folletos tamaño A5', 12.00, 30, 'img/producte2.jpg'),
(2, 'Soporte merchandising', 'Soporte versátil para productos promocionales', 25.00, 20, 'img/producte3.jpg'),
(3, 'Marco portacarteles 40x60', 'Marco de madera para carteles grandes', 35.00, 15, 'img/producte4.jpg'),
(4, 'Sistema de exposición modular', 'Sistema completo de exposición personalizable', 85.00, 10, 'img/producte5.jpg'),
(1, 'Expositor de producto', 'Expositor individual para productos', 18.00, 40, 'img/producte6.jpg'),
(2, 'Soporte de cartelería', 'Soporte metálico para carteles exteriores', 45.00, 25, 'img/producte7.jpg'),
(3, 'Regalo promocional', 'Artículos promocionales personalizados', 8.50, 100, 'img/producte8.jpg'),
(1, 'Portaprecios', 'Soporte para etiquetas de precios', 5.00, 200, 'img/producte1.jpg');
