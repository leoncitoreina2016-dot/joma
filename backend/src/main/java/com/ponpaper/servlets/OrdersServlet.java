package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;

@WebServlet(name = "OrdersServlet", urlPatterns = {"/api/orders"})
public class OrdersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        System.out.println("📦 [OrdersServlet GET] Obteniendo pedidos para usuario: " + userId);

        try (Connection conn = Db.getConnection()) {
            // Consulta para obtener los pedidos del usuario con sus items
            String sql = "SELECT o.id, o.total, o.status, o.created_at, " +
                        "o.shipping_name, o.shipping_address, o.shipping_city, " +
                        "oi.product_id, oi.product_name, oi.quantity, oi.price, " +
                        "p.image_url " +
                        "FROM orders o " +
                        "LEFT JOIN order_items oi ON o.id = oi.order_id " +
                        "LEFT JOIN products p ON oi.product_id = p.id " +
                        "WHERE o.user_id = ? " +
                        "ORDER BY o.created_at DESC, oi.id ASC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            // Agrupar items por order_id
            Map<Integer, Map<String, Object>> ordersMap = new LinkedHashMap<>();
            
            while (rs.next()) {
                int orderId = rs.getInt("id");
                
                // Si es un nuevo pedido, crear la entrada
                if (!ordersMap.containsKey(orderId)) {
                    Map<String, Object> order = new LinkedHashMap<>();
                    order.put("id", orderId);
                    order.put("total", rs.getDouble("total"));
                    order.put("status", rs.getString("status"));
                    order.put("created_at", rs.getTimestamp("created_at").toString());
                    order.put("shipping_name", rs.getString("shipping_name"));
                    order.put("shipping_address", rs.getString("shipping_address"));
                    order.put("shipping_city", rs.getString("shipping_city"));
                    order.put("items", new ArrayList<Map<String, Object>>());
                    ordersMap.put(orderId, order);
                }
                
                // Agregar item al pedido
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("product_id", rs.getInt("product_id"));
                item.put("product_name", rs.getString("product_name"));
                item.put("quantity", rs.getInt("quantity"));
                item.put("price", rs.getDouble("price"));
                item.put("image_url", rs.getString("image_url"));
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> items = (List<Map<String, Object>>) ordersMap.get(orderId).get("items");
                items.add(item);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "ok");
            response.put("orders", new ArrayList<>(ordersMap.values()));
            
            out.println(JsonUtil.toJson(response));
            System.out.println("✅ [OrdersServlet GET] Pedidos obtenidos: " + ordersMap.size());

        } catch (SQLException e) {
            System.err.println("❌ [OrdersServlet GET] Error DB: " + e.getMessage());
            e.printStackTrace();
            out.println("{\"status\":\"error\",\"message\":\"Error al obtener pedidos\"}");
        }
    }
}
