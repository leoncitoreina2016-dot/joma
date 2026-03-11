package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import com.ponpaper.util.EmailUtil;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/api/checkout"})
public class CheckoutServlet extends HttpServlet {

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        System.out.println("🛒 [CheckoutServlet] Procesando checkout para usuario ID: " + userId);

        // Obtener datos del formulario
        String shippingName = req.getParameter("shipping_name");
        String shippingAddress = req.getParameter("shipping_address");
        String shippingCity = req.getParameter("shipping_city");
        String shippingPostalCode = req.getParameter("shipping_postal_code");
        String shippingPhone = req.getParameter("shipping_phone");
        
        System.out.println("🛒 [CheckoutServlet] Datos de envío - Nombre: " + shippingName + ", Ciudad: " + shippingCity);

        if (shippingName == null || shippingAddress == null || shippingCity == null || 
            shippingPostalCode == null || shippingName.isEmpty() || shippingAddress.isEmpty() || 
            shippingCity.isEmpty() || shippingPostalCode.isEmpty()) {
            out.println("{\"status\":\"error\",\"message\":\"Faltan datos de envío obligatorios\"}");
            return;
        }

        Connection conn = null;
        try {
            conn = Db.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción

            // 1. Obtener items del carrito
            PreparedStatement cartStmt = conn.prepareStatement(
                "SELECT ci.product_id, ci.quantity, p.name, p.price, p.stock " +
                "FROM cart_items ci " +
                "JOIN products p ON ci.product_id = p.id " +
                "WHERE ci.user_id = ?"
            );
            cartStmt.setInt(1, userId);
            ResultSet cartRs = cartStmt.executeQuery();

            var cartItems = new java.util.ArrayList<java.util.Map<String, Object>>();
            double total = 0.0;

            while (cartRs.next()) {
                int productId = cartRs.getInt("product_id");
                int quantity = cartRs.getInt("quantity");
                String name = cartRs.getString("name");
                double price = cartRs.getDouble("price");
                int stock = cartRs.getInt("stock");

                if (stock < quantity) {
                    conn.rollback();
                    out.println("{\"status\":\"error\",\"message\":\"Stock insuficiente para " + name + "\"}");
                    return;
                }

                var item = new java.util.LinkedHashMap<String, Object>();
                item.put("product_id", productId);
                item.put("name", name);
                item.put("quantity", quantity);
                item.put("price", price);
                cartItems.add(item);

                total += price * quantity;
            }

            if (cartItems.isEmpty()) {
                conn.rollback();
                System.out.println("❌ [CheckoutServlet] Carrito vacío para usuario ID: " + userId);
                out.println("{\"status\":\"error\",\"message\":\"El carrito está vacío\"}");
                return;
            }
            
            System.out.println("✅ [CheckoutServlet] Items en carrito: " + cartItems.size() + ", Total: €" + total);

            // 2. Crear orden
            PreparedStatement orderStmt = conn.prepareStatement(
                "INSERT INTO orders (user_id, total, vat, total_with_vat, shipping_name, shipping_address, " +
                "shipping_city, shipping_postal_code, shipping_phone) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            double initialVat = 0.0; // se calculará al capturar el pago
            double initialTotalWithVat = Math.round((total + initialVat) * 100.0) / 100.0;
            orderStmt.setInt(1, userId);
            orderStmt.setDouble(2, total);
            orderStmt.setDouble(3, initialVat);
            orderStmt.setDouble(4, initialTotalWithVat);
            orderStmt.setString(5, shippingName);
            orderStmt.setString(6, shippingAddress);
            orderStmt.setString(7, shippingCity);
            orderStmt.setString(8, shippingPostalCode);
            orderStmt.setString(9, shippingPhone);
            orderStmt.executeUpdate();

            ResultSet generatedKeys = orderStmt.getGeneratedKeys();
            if (!generatedKeys.next()) {
                conn.rollback();
                out.println("{\"status\":\"error\",\"message\":\"Error al crear el pedido\"}");
                return;
            }
            int orderId = generatedKeys.getInt(1);

            // 3. Crear items de la orden
            PreparedStatement orderItemStmt = conn.prepareStatement(
                "INSERT INTO order_items (order_id, product_id, product_name, quantity, price) " +
                "VALUES (?, ?, ?, ?, ?)"
            );

            for (var item : cartItems) {
                orderItemStmt.setInt(1, orderId);
                orderItemStmt.setInt(2, (Integer) item.get("product_id"));
                orderItemStmt.setString(3, (String) item.get("name"));
                orderItemStmt.setInt(4, (Integer) item.get("quantity"));
                orderItemStmt.setDouble(5, (Double) item.get("price"));
                orderItemStmt.executeUpdate();
            }

            // 4. Actualizar stock
            PreparedStatement updateStockStmt = conn.prepareStatement(
                "UPDATE products SET stock = stock - ? WHERE id = ?"
            );

            for (var item : cartItems) {
                updateStockStmt.setInt(1, (Integer) item.get("quantity"));
                updateStockStmt.setInt(2, (Integer) item.get("product_id"));
                updateStockStmt.executeUpdate();
            }

            // 5. Vaciar carrito
            PreparedStatement clearCartStmt = conn.prepareStatement(
                "DELETE FROM cart_items WHERE user_id = ?"
            );
            clearCartStmt.setInt(1, userId);
            clearCartStmt.executeUpdate();

            // Confirmar transacción
            conn.commit();

            // Obtener información del usuario para el email
            PreparedStatement userStmt = conn.prepareStatement(
                "SELECT username, email FROM users WHERE id = ?"
            );
            userStmt.setInt(1, userId);
            ResultSet userRs = userStmt.executeQuery();
            
            final String userName;
            final String userEmail;
            
            if (userRs.next()) {
                userName = userRs.getString("username");
                userEmail = userRs.getString("email");
            } else {
                userName = "Cliente";
                userEmail = "";
            }

            // Construir lista de items para el email
            StringBuilder itemsList = new StringBuilder();
            for (var item : cartItems) {
                itemsList.append(String.format("<p>• %s - Cantidad: %d × €%.2f = €%.2f</p>",
                    item.get("name"),
                    item.get("quantity"),
                    item.get("price"),
                    (Integer)item.get("quantity") * (Double)item.get("price")
                ));
            }

            final String itemsListFinal = itemsList.toString();
            final int finalOrderId = orderId;
            final double finalTotal = total;

            // Enviar emails de forma asíncrona para no bloquear la respuesta
            new Thread(() -> {
                try {
                    // Email al cliente
                    EmailUtil.sendOrderConfirmation(userEmail, userName, finalOrderId, finalTotal, itemsListFinal);
                    
                    // Email a los trabajadores
                    EmailUtil.sendNewOrderNotification(finalOrderId, userName, userEmail, finalTotal, itemsListFinal);
                    
                    System.out.println("📧 [CheckoutServlet] Emails enviados para pedido #" + finalOrderId);
                } catch (Exception e) {
                    System.err.println("❌ [CheckoutServlet] Error al enviar emails: " + e.getMessage());
                }
            }).start();

            var res = new java.util.LinkedHashMap<String, Object>();
            res.put("status", "ok");
            res.put("message", "Pedido realizado correctamente");
            res.put("order_id", orderId);
            res.put("total", total);
            out.println(JsonUtil.toJson(res));
            System.out.println("✅ Pedido creado - ID: " + orderId + ", Usuario: " + userId + ", Total: €" + total);

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            System.err.println("DB error on checkout: " + e.getMessage());
            e.printStackTrace();
            out.println("{\"status\":\"error\",\"message\":\"Error al procesar el pedido\"}");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }
}
