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
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;

@WebServlet(name = "MaterialsServlet", urlPatterns = {"/api/materials"})
public class MaterialsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try (Connection conn = Db.getConnection()) {
            String sql = "SELECT id, name, description FROM materials ORDER BY name";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            List<Map<String, Object>> materials = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> material = new LinkedHashMap<>();
                material.put("id", rs.getInt("id"));
                material.put("name", rs.getString("name"));
                material.put("description", rs.getString("description"));
                materials.add(material);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "ok");
            response.put("materials", materials);
            
            out.println(JsonUtil.toJson(response));

        } catch (SQLException e) {
            System.err.println("❌ [MaterialsServlet] Error DB: " + e.getMessage());
            e.printStackTrace();
            out.println("{\"status\":\"error\",\"message\":\"Error al obtener materiales\"}");
        }
    }
}
