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
import org.mindrot.jbcrypt.BCrypt;
import jakarta.servlet.http.Cookie;
import java.util.logging.Logger;
import java.util.logging.Level;

@WebServlet(name = "LoginServlet", urlPatterns = {"/api/login"})
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        String usernameOrEmail = req.getParameter("username");
        String password = req.getParameter("password");

        if (usernameOrEmail == null || password == null ||
            usernameOrEmail.isEmpty() || password.isEmpty()) {
            out.println("{\"status\":\"error\",\"message\":\"Faltan datos obligatorios\"}");
            return;
        }

    try (Connection conn = Db.getConnection()) {

            LOG.fine("Login attempt - username/email: " + usernameOrEmail);

            // ✅ Usa los nombres reales de las columnas: username, password, email
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, username, email, password FROM users WHERE (email = ? OR username = ?)"
            );
            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("username");
                String email = rs.getString("email");
                String stored = rs.getString("password");
                
                // Determinar rol basado en el email/username (temporal hasta tener tabla roles)
                String roleName = "CLIENT"; // Por defecto
                int roleId = 4; // CLIENT
                
                if (email != null && (email.contains("admin") || name.toLowerCase().contains("admin"))) {
                    roleName = "ADMIN";
                    roleId = 1;
                } else if (email != null && email.contains("commercial")) {
                    roleName = "COMMERCIAL";
                    roleId = 2;
                } else if (email != null && email.contains("tech")) {
                    roleName = "TECHNICIAN";
                    roleId = 3;
                }

                boolean ok;
                if (stored != null && stored.startsWith("$2a$")) {
                    // BCrypt hash
                    ok = BCrypt.checkpw(password, stored);
                } else {
                    // Compatibilidad con contraseñas antiguas en claro
                    ok = stored != null && stored.equals(password);
                }

                if (ok) {
                    // Si la contraseña era texto plano, migrar a BCrypt
                    if (stored != null && !stored.startsWith("$2a$") && password != null && !password.isEmpty()) {
                        String newHash = BCrypt.hashpw(password, BCrypt.gensalt(10));
                        try (PreparedStatement update = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
                            update.setString(1, newHash);
                            update.setInt(2, id);
                            update.executeUpdate();
                            LOG.fine("Contraseña migrada a BCrypt para usuario: " + name);
                        } catch (SQLException ex) {
                            LOG.log(Level.WARNING, "Error migrando contraseña a BCrypt: " + ex.getMessage(), ex);
                        }
                    }

                    HttpSession session = req.getSession(true);
                    session.setAttribute("userId", id);
                    session.setAttribute("username", name);
                    session.setAttribute("roleId", roleId);
                    session.setAttribute("roleName", roleName);
                    
                    LOG.fine("Session created: " + session.getId());
                    LOG.fine("UserId set: " + id);
                    LOG.fine("Username set: " + name);
                    LOG.fine("Role set: " + roleName + " (ID: " + roleId + ")");

                    // Crear cookie de sesión (sin Max-Age para que expire al cerrar navegador)
                    String sessionId = session.getId();
                    String path = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
                    String setCookie = "JSESSIONID=" + sessionId + "; Path=" + path + "; SameSite=None; HttpOnly";
                    
                    boolean isHttps = "https".equalsIgnoreCase(req.getScheme()) ||
                                       "https".equalsIgnoreCase(req.getHeader("X-Forwarded-Proto"));
                    if (isHttps) {
                        setCookie += "; Secure";
                    }
                    
                    // 1) Borrar posible cookie previa con Path=/ que cause conflicto
                    String deleteRoot = "JSESSIONID=deleted; Path=/; Max-Age=0; SameSite=None";
                    resp.addHeader("Set-Cookie", deleteRoot);
                    
                    // 2) Enviar cookie de sesión con el Path del context path (SIN Max-Age)
                    resp.addHeader("Set-Cookie", setCookie);
                    
                    LOG.fine("Delete root cookie: " + deleteRoot);
                    LOG.fine("Set-Cookie (session): " + setCookie);

                    var res = new java.util.LinkedHashMap<String, Object>();
                    res.put("status", "ok");
                    res.put("message", "Login correcto");
                    var user = new java.util.LinkedHashMap<String, Object>();
                    user.put("id", id);
                    user.put("name", name);
                    user.put("email", email);
                    res.put("user", user);
                    out.println(JsonUtil.toJson(res));
                    LOG.info("Login correcto para usuario: " + name);
                } else {
                    out.println("{\"status\":\"error\",\"message\":\"Usuario o contraseña incorrectos\"}");
                    LOG.warning("Login fallido: credenciales incorrectas for " + usernameOrEmail);
                }
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Usuario o contraseña incorrectos\"}");
                LOG.warning("Login fallido: user not found - " + usernameOrEmail);
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "DB error on login: " + e.getMessage(), e);
            out.println("{\"status\":\"error\",\"message\":\"Error de conexión con la base de datos\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            Integer id = (Integer) session.getAttribute("userId");
            String name = (String) session.getAttribute("username");
            out.println("{\"authenticated\":true,\"user\":{\"id\":" + id + ",\"name\":\"" + name + "\"}}");
        } else {
            out.println("{\"authenticated\":false}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        try (PrintWriter out = resp.getWriter()) {
            out.println("{\"status\":\"ok\",\"message\":\"Sesión cerrada\"}");
        }
    }
}
