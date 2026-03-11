package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet(name = "ProductsServlet", urlPatterns = {"/api/products"})
public class ProductsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ProductsServlet.class.getName());

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        String origin = req.getHeader("Origin");
        if (origin != null && !origin.isEmpty()) {
            resp.setHeader("Access-Control-Allow-Origin", origin);
            resp.setHeader("Vary", "Origin");
            resp.setHeader("Access-Control-Allow-Credentials", "true");
        }

        PrintWriter out = resp.getWriter();

        try (Connection conn = Db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, name, description, price, stock, material, image_url FROM products ORDER BY name"
            );
            ResultSet rs = stmt.executeQuery();

            List<Object> products = new ArrayList<>();
            while (rs.next()) {
                var map = new java.util.LinkedHashMap<String, Object>();
                map.put("id", rs.getInt("id"));
                map.put("name", rs.getString("name"));
                map.put("description", rs.getString("description"));
                map.put("price", rs.getDouble("price"));
                map.put("stock", rs.getInt("stock"));
                map.put("material", rs.getString("material"));
                map.put("image_url", rs.getString("image_url"));
                products.add(map);
            }

            var res = new java.util.LinkedHashMap<String, Object>();
            res.put("status", "ok");
            res.put("products", products);
            out.println(JsonUtil.toJson(res));
            LOG.fine("Lista de productos obtenida. Count=" + products.size());

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "DB error on products get: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
        }
    }
}
