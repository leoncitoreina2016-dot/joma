package com.ponpaper.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import com.ponpaper.util.Db;

@WebServlet(name = "HelloServlet", urlPatterns = {"/api/hello"})
public class HelloServlet extends HttpServlet {

    @Override
    public void init() throws ServletException { /* Config moved to Db util */ }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain");
        try (PrintWriter out = resp.getWriter()) {
            out.println("PONPAPERConnect backend running");

          try (Connection conn = Db.getConnection();
                 Statement st = conn.createStatement()) {

                // Comprovar si la taula 'products' existeix
                ResultSet rsTables = conn.getMetaData().getTables(null, null, "products", null);
                if (!rsTables.next()) {
                    out.println("⚠️ Table 'products' does not exist!");
                } else {
                    ResultSet rs = st.executeQuery("SELECT COUNT(*) AS cnt FROM products");
                    if (rs.next()) {
                        int count = rs.getInt("cnt");
                        out.println("Products in DB: " + count);
                    }
                    rs.close();
                }
                rsTables.close();

            } catch (Exception ex) {
                System.err.println("DB error on hello: " + ex.getMessage());
                out.println("❌ DB error: " + ex.getMessage());
            }
        }
    }
}
