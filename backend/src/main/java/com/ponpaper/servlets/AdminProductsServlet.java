package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import com.google.gson.Gson;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet(name = "AdminProductsServlet", urlPatterns = {"/api/admin/products", "/api/admin/products/*"})
public class AdminProductsServlet extends HttpServlet {

    private final Gson gson = new Gson();
    private static final Logger LOG = Logger.getLogger(AdminProductsServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Verificar autenticación y rol de admin
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        String roleName = (String) session.getAttribute("roleName");
        if (roleName == null || !roleName.equals("ADMIN")) {
            out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
            return;
        }

        try {
            // Leer JSON del body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            String json = sb.toString();
            
            @SuppressWarnings("unchecked")
            Map<String, Object> productData = gson.fromJson(json, Map.class);

            String name = (String) productData.get("name");
            String description = (String) productData.get("description");
            Double price = getDoubleValue(productData.get("price"));
            Integer stock = getIntegerValue(productData.get("stock"));
            String imageUrl = (String) productData.get("image_url");
            Integer materialId = getIntegerValue(productData.get("material_id"));

            if (name == null || name.isEmpty() || price == null || stock == null) {
                out.println("{\"status\":\"error\",\"message\":\"Faltan campos obligatorios\"}");
                return;
            }

            try (Connection conn = Db.getConnection()) {
                String sql = "INSERT INTO products (material_id, name, description, price, stock, image_url) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                
                if (materialId != null) {
                    stmt.setInt(1, materialId);
                } else {
                    stmt.setNull(1, java.sql.Types.INTEGER);
                }
                stmt.setString(2, name);
                stmt.setString(3, description);
                stmt.setDouble(4, price);
                stmt.setInt(5, stock);
                stmt.setString(6, imageUrl != null && !imageUrl.isEmpty() ? imageUrl : "img/producte1.jpg");

                int affected = stmt.executeUpdate();
                
                if (affected > 0) {
                    ResultSet rs = stmt.getGeneratedKeys();
                    int newId = 0;
                    if (rs.next()) {
                        newId = rs.getInt(1);
                    }
                    
                    LOG.info("Producto creado: " + newId);
                    out.println("{\"status\":\"ok\",\"message\":\"Producto creado correctamente\",\"id\":" + newId + "}");
                } else {
                    out.println("{\"status\":\"error\",\"message\":\"No se pudo crear el producto\"}");
                }
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al crear producto: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al crear producto\"}");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al procesar solicitud POST producto: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al procesar solicitud\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Verificar autenticación y rol de admin
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        String roleName = (String) session.getAttribute("roleName");
        if (roleName == null || !roleName.equals("ADMIN")) {
            out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
            return;
        }

        // Extraer ID del producto de la URL
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            out.println("{\"status\":\"error\",\"message\":\"ID de producto no especificado\"}");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            out.println("{\"status\":\"error\",\"message\":\"ID de producto inválido\"}");
            return;
        }

        try {
            // Leer JSON del body
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            String json = sb.toString();
            
            @SuppressWarnings("unchecked")
            Map<String, Object> productData = gson.fromJson(json, Map.class);

            String name = (String) productData.get("name");
            String description = (String) productData.get("description");
            Double price = getDoubleValue(productData.get("price"));
            Integer stock = getIntegerValue(productData.get("stock"));
            String imageUrl = (String) productData.get("image_url");
            Integer materialId = getIntegerValue(productData.get("material_id"));

            LOG.fine("Product ID: " + productId);
            LOG.fine("name=" + name + ", price=" + price + ", stock=" + stock + ", material_id=" + materialId);

            if (name == null || name.isEmpty() || price == null || stock == null) {
                System.out.println("❌ [AdminProductsServlet PUT] Faltan campos obligatorios");
                out.println("{\"status\":\"error\",\"message\":\"Faltan campos obligatorios\"}");
                return;
            }

            try (Connection conn = Db.getConnection()) {
                String sql = "UPDATE products SET material_id = ?, name = ?, description = ?, price = ?, stock = ?, image_url = ? WHERE id = ?";
                LOG.fine("SQL: " + sql);
                PreparedStatement stmt = conn.prepareStatement(sql);
                
                if (materialId != null) {
                    stmt.setInt(1, materialId);
                } else {
                    stmt.setNull(1, java.sql.Types.INTEGER);
                }
                stmt.setString(2, name);
                stmt.setString(3, description);
                stmt.setDouble(4, price);
                stmt.setInt(5, stock);
                stmt.setString(6, imageUrl != null && !imageUrl.isEmpty() ? imageUrl : "img/producte1.jpg");
                stmt.setInt(7, productId);

                LOG.fine("Ejecutando UPDATE...");
                int affected = stmt.executeUpdate();
                LOG.fine("Filas afectadas: " + affected);
                
                if (affected > 0) {
                    LOG.info("Producto actualizado: " + productId);
                    out.println("{\"status\":\"ok\",\"message\":\"Producto actualizado correctamente\"}");
                } else {
                    LOG.warning("Producto no encontrado: " + productId);
                    out.println("{\"status\":\"error\",\"message\":\"Producto no encontrado\"}");
                }
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "SQLException updating product: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al actualizar producto: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Exception updating product: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error al procesar solicitud: " + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Verificar autenticación y rol de admin
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"status\":\"error\",\"message\":\"Usuario no autenticado\"}");
            return;
        }

        String roleName = (String) session.getAttribute("roleName");
        if (roleName == null || !roleName.equals("ADMIN")) {
            out.println("{\"status\":\"error\",\"message\":\"Acceso denegado: Solo administradores\"}");
            return;
        }

        // Extraer ID del producto de la URL
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            out.println("{\"status\":\"error\",\"message\":\"ID de producto no especificado\"}");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            out.println("{\"status\":\"error\",\"message\":\"ID de producto inválido\"}");
            return;
        }

        try (Connection conn = Db.getConnection()) {
            String sql = "DELETE FROM products WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, productId);

            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                LOG.info("Producto eliminado: " + productId);
                out.println("{\"status\":\"ok\",\"message\":\"Producto eliminado correctamente\"}");
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Producto no encontrado\"}");
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al eliminar producto: " + e.getMessage(), e);
            
            // Mensaje específico si hay constraint violation (producto en pedidos)
            if (e.getMessage().contains("foreign key constraint")) {
                out.println("{\"status\":\"error\",\"message\":\"No se puede eliminar: producto referenciado en pedidos\"}");
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Error al eliminar producto\"}");
            }
        }
    }

    private Double getDoubleValue(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Integer getIntegerValue(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
