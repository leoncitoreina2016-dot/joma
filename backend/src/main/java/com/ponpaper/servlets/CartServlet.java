package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.ponpaper.util.Db;

@WebServlet(name = "CartServlet", urlPatterns = {"/api/cart"})
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        System.out.println("🛒 [CartServlet GET] Session: " + (session != null ? session.getId() : "null"));
        System.out.println("🛒 [CartServlet GET] UserId in session: " + (session != null ? session.getAttribute("userId") : "null"));
        System.out.println("🛒 [CartServlet GET] Cookies: " + java.util.Arrays.toString(req.getCookies()));

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            System.out.println("❌ [CartServlet GET] Usuario no autenticado - sesión inválida");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        try (Connection conn = Db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT ci.id, ci.quantity, ci.added_at, " +
                "p.id AS product_id, p.name, p.description, p.price, p.stock " +
                "FROM cart_items ci " +
                "JOIN products p ON ci.product_id = p.id " +
                "WHERE ci.user_id = ? " +
                "ORDER BY ci.added_at DESC"
            );
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            java.util.List<java.util.Map<String, Object>> items = new java.util.ArrayList<>();
            double total = 0.0;
            while (rs.next()) {
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double itemTotal = quantity * price;
                total += itemTotal;

                java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
                item.put("id", rs.getInt("id"));
                item.put("product_id", rs.getInt("product_id"));
                item.put("name", rs.getString("name"));
                item.put("description", rs.getString("description"));
                item.put("price", price);
                item.put("quantity", quantity);
                item.put("item_total", itemTotal);
                item.put("stock", rs.getInt("stock"));
                item.put("added_at", String.valueOf(rs.getTimestamp("added_at")));
                items.add(item);
            }

            java.util.Map<String, Object> res = new java.util.LinkedHashMap<>();
            res.put("status", "ok");
            res.put("items", items);
            res.put("total", total);

            out.println(com.ponpaper.util.JsonUtil.toJson(res));
            System.out.println("✅ Carrito obtenido para usuario: " + userId);
        } catch (SQLException e) {
            System.err.println("DB error on cart get: " + e.getMessage());
            out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
        }
    }

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        // Leer parámetros manualmente del body para PUT
        String body = new String(req.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        java.util.Map<String, String> paramMap = new java.util.HashMap<>();
        for (String pair : body.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = java.net.URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                String value = java.net.URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                paramMap.put(key, value);
            }
        }
        String productIdStr = paramMap.get("product_id");
        String quantityStr = paramMap.get("quantity");

        if (productIdStr == null || quantityStr == null) {
            out.println("{\"status\":\"error\",\"message\":\"Faltan parámetros obligatorios\"}");
            return;
        }

        try {
            int productId = Integer.parseInt(productIdStr);
            int quantity = Integer.parseInt(quantityStr);

            try (Connection conn = Db.getConnection()) {
                // Verificar stock
                PreparedStatement checkProduct = conn.prepareStatement(
                    "SELECT stock FROM products WHERE id = ?"
                );
                checkProduct.setInt(1, productId);
                ResultSet productRs = checkProduct.executeQuery();
                if (!productRs.next()) {
                    out.println("{\"status\":\"error\",\"message\":\"Producto no encontrado\"}");
                    return;
                }
                int stock = productRs.getInt("stock");
                if (quantity > stock) {
                    out.println("{\"status\":\"error\",\"message\":\"Stock insuficiente. Disponible: " + stock + "\"}");
                    return;
                }

                // Si cantidad es 0, eliminar del carrito
                if (quantity == 0) {
                    PreparedStatement delStmt = conn.prepareStatement(
                        "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?"
                    );
                    delStmt.setInt(1, userId);
                    delStmt.setInt(2, productId);
                    int rows = delStmt.executeUpdate();
                    if (rows > 0) {
                        out.println("{\"status\":\"ok\",\"message\":\"Producto eliminado del carrito\"}");
                    } else {
                        out.println("{\"status\":\"error\",\"message\":\"El producto no estaba en el carrito\"}");
                    }
                    return;
                }

                // Verificar si el producto ya está en el carrito
                PreparedStatement checkCart = conn.prepareStatement(
                    "SELECT id FROM cart_items WHERE user_id = ? AND product_id = ?"
                );
                checkCart.setInt(1, userId);
                checkCart.setInt(2, productId);
                ResultSet cartRs = checkCart.executeQuery();

                if (cartRs.next()) {
                    // Actualizar cantidad existente
                    PreparedStatement updateStmt = conn.prepareStatement(
                        "UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?"
                    );
                    updateStmt.setInt(1, quantity);
                    updateStmt.setInt(2, userId);
                    updateStmt.setInt(3, productId);
                    updateStmt.executeUpdate();
                    out.println("{\"status\":\"ok\",\"message\":\"Cantidad actualizada\"}");
                } else {
                    // Insertar nuevo producto al carrito
                    PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?)"
                    );
                    insertStmt.setInt(1, userId);
                    insertStmt.setInt(2, productId);
                    insertStmt.setInt(3, quantity);
                    insertStmt.executeUpdate();
                    out.println("{\"status\":\"ok\",\"message\":\"Producto añadido al carrito\"}");
                }
            } catch (SQLException e) {
                System.err.println("DB error on cart put: " + e.getMessage());
                out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
            }
        } catch (NumberFormatException e) {
            out.println("{\"status\":\"error\",\"message\":\"Parámetros inválidos\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        // CORS handled by CorsFilter

        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        System.out.println("🛒 [CartServlet POST] Session: " + (session != null ? session.getId() : "null"));
        System.out.println("🛒 [CartServlet POST] UserId in session: " + (session != null ? session.getAttribute("userId") : "null"));
        System.out.println("🛒 [CartServlet POST] Cookies: " + java.util.Arrays.toString(req.getCookies()));

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            System.out.println("❌ [CartServlet POST] Usuario no autenticado - sesión inválida");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String productIdStr = req.getParameter("product_id");
        String quantityStr = req.getParameter("quantity");

        System.out.println("🛒 [CartServlet POST] ProductId: " + productIdStr + ", Quantity: " + quantityStr);

        if (productIdStr == null || quantityStr == null) {
            System.out.println("❌ [CartServlet POST] Faltan parámetros - ProductId: " + productIdStr + ", Quantity: " + quantityStr);
            out.println("{\"status\":\"error\",\"message\":\"Faltan parámetros obligatorios\"}");
            return;
        }

        try {
            int productId = Integer.parseInt(productIdStr);
            int quantity = Integer.parseInt(quantityStr);

            if (quantity <= 0) {
                out.println("{\"status\":\"error\",\"message\":\"La cantidad debe ser mayor a 0\"}");
                return;
            }

            try (Connection conn = Db.getConnection()) {
                // Verificar que el producto existe y tiene stock
                PreparedStatement checkProduct = conn.prepareStatement(
                    "SELECT id, name, price, stock FROM products WHERE id = ?"
                );
                checkProduct.setInt(1, productId);
                ResultSet productRs = checkProduct.executeQuery();

                if (!productRs.next()) {
                    out.println("{\"status\":\"error\",\"message\":\"Producto no encontrado\"}");
                    return;
                }

                int stock = productRs.getInt("stock");
                if (stock < quantity) {
                    out.println("{\"status\":\"error\",\"message\":\"Stock insuficiente. Disponible: " + stock + "\"}");
                    return;
                }

                // Verificar si el producto ya está en el carrito
                PreparedStatement checkCart = conn.prepareStatement(
                    "SELECT id, quantity FROM cart_items WHERE user_id = ? AND product_id = ?"
                );
                checkCart.setInt(1, userId);
                checkCart.setInt(2, productId);
                ResultSet cartRs = checkCart.executeQuery();

                if (cartRs.next()) {
                    // Actualizar cantidad existente
                    int existingQuantity = cartRs.getInt("quantity");
                    int newQuantity = existingQuantity + quantity;

                    if (newQuantity > stock) {
                        out.println("{\"status\":\"error\",\"message\":\"Stock insuficiente. Disponible: " + stock + "\"}");
                        return;
                    }

                    PreparedStatement updateStmt = conn.prepareStatement(
                        "UPDATE cart_items SET quantity = ? WHERE id = ?"
                    );
                    updateStmt.setInt(1, newQuantity);
                    updateStmt.setInt(2, cartRs.getInt("id"));
                    updateStmt.executeUpdate();

                    out.println("{\"status\":\"ok\",\"message\":\"Cantidad actualizada en el carrito\"}");
                } else {
                    // Añadir nuevo producto al carrito
                    PreparedStatement insertStmt = conn.prepareStatement(
                        "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?)"
                    );
                    insertStmt.setInt(1, userId);
                    insertStmt.setInt(2, productId);
                    insertStmt.setInt(3, quantity);
                    insertStmt.executeUpdate();

                    out.println("{\"status\":\"ok\",\"message\":\"Producto añadido al carrito\"}");
                }

                System.out.println("✅ Producto añadido/actualizado - Usuario: " + userId + ", Producto: " + productId + ", Cantidad: " + quantity);

            } catch (SQLException e) {
                System.err.println("DB error on cart post: " + e.getMessage());
                out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
            }

        } catch (NumberFormatException e) {
            out.println("{\"status\":\"error\",\"message\":\"Parámetros inválidos\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        // CORS handled by CorsFilter

        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String cartItemIdStr = req.getParameter("cart_item_id");

        if (cartItemIdStr == null) {
            out.println("{\"status\":\"error\",\"message\":\"ID del elemento del carrito requerido\"}");
            return;
        }

        try {
            int cartItemId = Integer.parseInt(cartItemIdStr);

            try (Connection conn = Db.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM cart_items WHERE id = ? AND user_id = ?"
                );
                stmt.setInt(1, cartItemId);
                stmt.setInt(2, userId);

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    out.println("{\"status\":\"ok\",\"message\":\"Producto eliminado del carrito\"}");
                    System.out.println("✅ Producto eliminado del carrito - Usuario: " + userId + ", Item: " + cartItemId);
                } else {
                    out.println("{\"status\":\"error\",\"message\":\"Elemento no encontrado en el carrito\"}");
                }

            } catch (SQLException e) {
                System.err.println("DB error on cart delete: " + e.getMessage());
                out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
            }

        } catch (NumberFormatException e) {
            out.println("{\"status\":\"error\",\"message\":\"ID inválido\"}");
        }
    }

}
