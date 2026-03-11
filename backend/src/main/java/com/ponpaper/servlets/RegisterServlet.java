package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/api/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        // CORS handled by CorsFilter
        PrintWriter out = resp.getWriter();

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String email = req.getParameter("email");

        try (Connection conn = Db.getConnection()) {
            PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE email = ?");
            check.setString(1, email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                out.println("{\"status\":\"error\",\"message\":\"El correo ya está registrado\"}");
            } else {
        PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO users (username, email, password) VALUES (?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS
            );
            insert.setString(1, username);
            insert.setString(2, email);
            String hashed = BCrypt.hashpw(password, BCrypt.gensalt(10));
            insert.setString(3, hashed);
                int affected = insert.executeUpdate();

                if (affected == 0) {
                    out.println("{\"status\":\"error\",\"message\":\"No se pudo crear el usuario\"}");
                    return;
                }

                ResultSet keys = insert.getGeneratedKeys();
                int newId = -1;
                if (keys.next()) newId = keys.getInt(1);

                jakarta.servlet.http.HttpSession session = req.getSession();
                session.setAttribute("userId", newId);
                session.setAttribute("username", username);

                var res = new java.util.LinkedHashMap<String, Object>();
                res.put("status", "ok");
                res.put("message", "Usuario registrado correctamente");
                var user = new java.util.LinkedHashMap<String, Object>();
                user.put("id", newId);
                user.put("name", username);
                user.put("email", email);
                res.put("user", user);
                out.println(JsonUtil.toJson(res));
            }

        } catch (Exception e) {
            System.err.println("DB error on register: " + e.getMessage());
            out.println("{\"status\":\"error\",\"message\":\"Error al registrar usuario\"}");
        }
    }
}
