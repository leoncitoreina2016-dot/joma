-- Script para verificar el estado de los pedidos
USE ponpaperconnect;

-- Contar pedidos
SELECT 'Total de pedidos:' as info, COUNT(*) as cantidad FROM orders;

-- Contar items de pedidos
SELECT 'Total de items en pedidos:' as info, COUNT(*) as cantidad FROM order_items;

-- Mostrar los últimos 5 pedidos
SELECT 
    o.id,
    o.user_id,
    o.total,
    o.status,
    o.created_at,
    u.name as usuario,
    u.email
FROM orders o
LEFT JOIN users u ON o.user_id = u.id
ORDER BY o.created_at DESC
LIMIT 5;

-- Mostrar items de los últimos pedidos
SELECT 
    oi.order_id,
    oi.product_name,
    oi.quantity,
    oi.price,
    (oi.quantity * oi.price) as subtotal
FROM order_items oi
WHERE oi.order_id IN (
    SELECT id FROM orders ORDER BY created_at DESC LIMIT 5
)
ORDER BY oi.order_id DESC;

-- Verificar si las columnas shipping existen
SELECT 
    o.id,
    o.shipping_name,
    o.shipping_address,
    o.shipping_city
FROM orders o
LIMIT 1;
