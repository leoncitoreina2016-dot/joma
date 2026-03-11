-- Script de verificación de base de datos para PONPAPERConnect
USE ponpaperconnect;

-- Verificar si existen las tablas necesarias
SELECT 
    TABLE_NAME,
    CASE 
        WHEN TABLE_NAME = 'orders' THEN 'Tabla principal de pedidos'
        WHEN TABLE_NAME = 'order_items' THEN 'Tabla de productos por pedido (NUEVA)'
        WHEN TABLE_NAME = 'order_notifications' THEN 'Tabla de notificaciones (NUEVA)'
        ELSE 'Otra tabla'
    END AS descripcion
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ponpaperconnect'
  AND TABLE_NAME IN ('orders', 'order_items', 'order_notifications');

-- Verificar columnas de la tabla orders
SELECT COLUMN_NAME, DATA_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'ponpaperconnect'
  AND TABLE_NAME = 'orders'
  AND COLUMN_NAME LIKE 'shipping%';

-- Mostrar estructura completa de orders
DESCRIBE orders;
