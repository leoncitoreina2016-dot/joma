package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LogoutServlet", urlPatterns = {"/api/logout"})
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        
        if (session != null) {
            String username = (String) session.getAttribute("username");
            System.out.println("🚪 [LogoutServlet] Cerrando sesión para: " + username);
            session.invalidate();
            
            // Eliminar cookies de sesión
            String path = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
            resp.addHeader("Set-Cookie", "JSESSIONID=deleted; Path=" + path + "; Max-Age=0; SameSite=None");
            resp.addHeader("Set-Cookie", "JSESSIONID=deleted; Path=/; Max-Age=0; SameSite=None");
            
            System.out.println("✅ [LogoutServlet] Sesión cerrada correctamente");
            out.println("{\"status\":\"ok\",\"message\":\"Sesión cerrada correctamente\"}");
        } else {
            System.out.println("⚠️ [LogoutServlet] No había sesión activa");
            out.println("{\"status\":\"ok\",\"message\":\"No había sesión activa\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Permitir GET también para facilitar logout desde navegador
        doPost(req, resp);
    }
}
