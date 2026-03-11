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
import com.ponpaper.util.JsonUtil;

@WebServlet(name = "UserServlet", urlPatterns = {"/api/user"})
public class UserServlet extends HttpServlet {

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            out.println("{\"authenticated\":false}");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        String roleName = (String) session.getAttribute("roleName");

        try (Connection conn = Db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, username, email FROM users WHERE id = ?"
            );
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("username");
                String email = rs.getString("email");

                var res = new java.util.LinkedHashMap<String, Object>();
                res.put("authenticated", true);
                var user = new java.util.LinkedHashMap<String, Object>();
                user.put("id", id);
                user.put("name", name);
                user.put("email", email);
                user.put("role", roleName != null ? roleName : "CLIENT");
                res.put("user", user);
                out.println(JsonUtil.toJson(res));
                System.out.println("✅ User info retrieved for: " + name + " (Role: " + roleName + ")");
            } else {
                out.println("{\"authenticated\":false}");
                System.out.println("❌ User not found in database");
            }

        } catch (SQLException e) {
            System.err.println("DB error on user info: " + e.getMessage());
            out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
        }
    }
}
