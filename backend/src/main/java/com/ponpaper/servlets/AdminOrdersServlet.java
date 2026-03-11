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
import java.util.HashMap;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet(name = "AdminOrdersServlet", urlPatterns = {"/api/admin/orders"})
public class AdminOrdersServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminOrdersServlet.class.getName());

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

        // Verificar que el usuario tenga rol de ADMIN
        String roleName = (String) session.getAttribute("roleName");
        if (roleName == null || !roleName.equals("ADMIN")) {
            LOG.warning("Acceso denegado - Rol: " + roleName);
            out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
            return;
        }

        LOG.fine("Obteniendo todos los pedidos");

        try (Connection conn = Db.getConnection()) {
            // Consulta para obtener todos los pedidos con información del usuario
            String sql = "SELECT o.id, o.user_id, o.total, o.vat, o.total_with_vat, o.status, o.created_at, " +
                        "o.shipping_name, o.shipping_address, o.shipping_city, " +
                        "o.shipping_postal_code, o.shipping_phone, " +
                        "u.username as user_name, u.email as user_email " +
                        "FROM orders o " +
                        "LEFT JOIN users u ON o.user_id = u.id " +
                        "ORDER BY o.created_at DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            List<Map<String, Object>> orders = new ArrayList<>();
            
            while (rs.next()) {
                Map<String, Object> order = new LinkedHashMap<>();
                int orderId = rs.getInt("id");
                order.put("id", orderId);
                order.put("user_id", rs.getInt("user_id"));
                order.put("user_name", rs.getString("user_name"));
                order.put("user_email", rs.getString("user_email"));
                double total = rs.getDouble("total");
                double vat = rs.getDouble("vat");
                double totalWithVat = rs.getDouble("total_with_vat");
                String status = rs.getString("status");
                order.put("total", total);
                order.put("status", status);
                // Si vat no está rellenado (0), calcular fallback al 21%
                if (vat == 0) {
                    vat = Math.round(total * 0.21 * 100.0) / 100.0;
                }
                if (totalWithVat == 0) {
                    totalWithVat = Math.round((total + vat) * 100.0) / 100.0;
                }
                order.put("vat", vat);
                order.put("total_with_vat", totalWithVat);
                // Indicador simplificado de pago
                order.put("is_paid", "paid".equalsIgnoreCase(status));
                order.put("created_at", rs.getTimestamp("created_at").toString());
                order.put("shipping_name", rs.getString("shipping_name"));
                order.put("shipping_address", rs.getString("shipping_address"));
                order.put("shipping_city", rs.getString("shipping_city"));
                order.put("shipping_postal_code", rs.getString("shipping_postal_code"));
                order.put("shipping_phone", rs.getString("shipping_phone"));

                // Obtener items del pedido
                String itemsSql = "SELECT oi.product_name, oi.quantity, oi.price, " +
                                 "oi.quantity * oi.price as subtotal " +
                                 "FROM order_items oi " +
                                 "WHERE oi.order_id = ?";
                PreparedStatement itemsStmt = conn.prepareStatement(itemsSql);
                itemsStmt.setInt(1, orderId);
                ResultSet itemsRs = itemsStmt.executeQuery();

                List<Map<String, Object>> items = new ArrayList<>();
                while (itemsRs.next()) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("product_name", itemsRs.getString("product_name"));
                    item.put("quantity", itemsRs.getInt("quantity"));
                    item.put("price", itemsRs.getDouble("price"));
                    item.put("subtotal", itemsRs.getDouble("subtotal"));
                    items.add(item);
                }
                order.put("items", items);
                
                orders.add(order);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "ok");
            response.put("orders", orders);
            
            out.println(JsonUtil.toJson(response));
            LOG.info("Pedidos obtenidos: " + orders.size());

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error DB retrieving orders: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al obtener pedidos: " + e.getMessage() + "\"}");
        }
    }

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

        // Verificar que el usuario tenga rol de ADMIN
        String roleName = (String) session.getAttribute("roleName");
        if (roleName == null || !roleName.equals("ADMIN")) {
            System.out.println("⛔ [AdminOrdersServlet PUT] Acceso denegado - Rol: " + roleName);
            out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String orderId = null;
        String newStatus = null;

        // Para PUT, algunos contenedores no mapean automáticamente parámetros.
        // Primero intentamos parsear el cuerpo manualmente; si no hay cuerpo/CT, caemos a getParameter.
        String method = req.getMethod();
        String ctHeader = req.getContentType();
        
        LOG.fine("Método: " + method + ", Content-Type: " + ctHeader);
        
        if ("PUT".equalsIgnoreCase(method) && ctHeader != null) {
            String ct = ctHeader.toLowerCase();
            try {
                // Leer el cuerpo completo
                StringBuilder sb = new StringBuilder();
                java.io.BufferedReader reader = req.getReader();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                String body = sb.toString();
                
                LOG.fine("Cuerpo recibido (length=" + body.length() + ")");
                
                if (body != null && !body.isEmpty()) {
                    if (ct.contains("application/x-www-form-urlencoded")) {
                        Map<String, String> form = parseUrlEncoded(body);
                        LOG.fine("Form parseado: " + form);
                        orderId = form.get("order_id");
                        newStatus = form.get("status");
                    } else if (ct.contains("application/json")) {
                        orderId = extractJsonValue(body, "order_id");
                        newStatus = extractJsonString(body, "status");
                    }
                }
            } catch (IOException ex) {
                LOG.log(Level.WARNING, "Error leyendo cuerpo: " + ex.getMessage(), ex);
            }
        }

        if (orderId == null || newStatus == null) {
            orderId = req.getParameter("order_id");
            newStatus = req.getParameter("status");
            // Sinónimos comunes por si el cliente envía otros nombres
            if (orderId == null) orderId = req.getParameter("orderId");
            if (newStatus == null) newStatus = req.getParameter("new_status");
            LOG.fine("Fallback getParameter - orderId: " + orderId + ", status: " + newStatus);
        }

        // Fallback adicional: parámetros en la query string
        if (orderId == null || newStatus == null) {
            String qs = req.getQueryString();
            if (qs != null && !qs.isEmpty()) {
                Map<String, String> q = parseUrlEncoded(qs);
                if (orderId == null) orderId = q.getOrDefault("order_id", q.get("orderId"));
                if (newStatus == null) newStatus = q.getOrDefault("status", q.get("new_status"));
                LOG.fine("Fallback QueryString - orderId: " + orderId + ", status: " + newStatus);
            }
        }

        if (orderId == null || newStatus == null || orderId.isEmpty() || newStatus.isEmpty()) {
            LOG.warning("Faltan parámetros - CT: " + ctHeader + ", method: " + method + ", QS: " + req.getQueryString());
            out.println("{\"status\":\"error\",\"message\":\"Faltan parámetros\"}");
            return;
        }

        // Normalizar estado: la BD usa 'pending' en lugar de 'received'
        if ("received".equalsIgnoreCase(newStatus)) {
            newStatus = "pending";
        }
        // Validar estados permitidos
        List<String> allowed = java.util.Arrays.asList("pending","processing","shipped","delivered","cancelled");
        if (!allowed.contains(newStatus)) {
            out.println("{\"status\":\"error\",\"message\":\"Estado no válido\"}");
            return;
        }

        LOG.fine("Actualizando pedido " + orderId + " a estado: " + newStatus);

        try (Connection conn = Db.getConnection()) {
            String sql = "UPDATE orders SET status = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newStatus);
            stmt.setInt(2, Integer.parseInt(orderId));
            
            int updated = stmt.executeUpdate();
            
                if (updated > 0) {
                out.println("{\"status\":\"ok\",\"message\":\"Estado actualizado correctamente\"}");
                LOG.info("Pedido " + orderId + " actualizado a: " + newStatus);
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Pedido no encontrado\"}");
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error DB updating order status: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al actualizar estado\"}");
        }
    }

    private static Map<String, String> parseUrlEncoded(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private static String extractJsonValue(String json, String key) {
        // Extrae números u objetos simples sin comillas para keys numéricas
        try {
            String pattern = "\"" + key + "\"\s*:\s*([0-9]+)";
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
            if (m.find()) return m.group(1);
        } catch (Exception ignored) {}
        return null;
    }

    private static String extractJsonString(String json, String key) {
        try {
            String pattern = "\"" + key + "\"\s*:\s*\"([^\"]*)\"";
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
            if (m.find()) return m.group(1);
        } catch (Exception ignored) {}
        return null;
    }
}
