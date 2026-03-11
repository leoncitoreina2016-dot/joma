package com.ponpaper.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.ponpaper.util.Db;
import com.ponpaper.util.JsonUtil;
import com.ponpaper.util.EmailUtil;

@WebServlet(name = "FakePaymentServlet", urlPatterns = {"/api/fakepay/*"})
public class FakePaymentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        String path = req.getPathInfo(); // /create or /capture
        if (path == null) path = "/";

        PrintWriter out = resp.getWriter();

        if (path.equalsIgnoreCase("/create")) {
            handleCreate(req, resp, out);
            return;
        } else if (path.equalsIgnoreCase("/capture")) {
            handleCapture(req, resp, out);
            return;
        }

        out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "Unknown endpoint")));
    }

    private String buildInvoiceHtml(int orderId, double subtotal, double vatAmount, double totalWithVat, String itemsRows, HttpServletRequest req) {
        String companyName = "PONPAPERConnect";
        // Simple invoice HTML
        return "<!doctype html><html><head><meta charset=\"utf-8\"><title>Factura #" + orderId + "</title>" +
               "<style>body{font-family:Arial,Helvetica,sans-serif;color:#333} .container{max-width:800px;margin:0 auto;padding:20px;} .header{display:flex;justify-content:space-between;align-items:center;} table{width:100%;border-collapse:collapse;margin-top:20px} th,td{border:1px solid #ddd;padding:8px;text-align:left} .totals{margin-top:20px;text-align:right}</style></head><body>" +
               "<div class=\"container\">" +
               "<div class=\"header\"><h2>Factura #" + orderId + "</h2><div>" + companyName + "</div></div>" +
               "<h3>Detalle de productos</h3>" +
               "<table><thead><tr><th>Producto</th><th>Cantidad</th><th>Precio</th><th>Importe</th></tr></thead><tbody>" + itemsRows + "</tbody></table>" +
               "<div class=\"totals\"><p>Subtotal: €" + String.format("%.2f", subtotal) + "</p>" +
               "<p>IVA (21%): €" + String.format("%.2f", vatAmount) + "</p>" +
               "<h3>Total: €" + String.format("%.2f", totalWithVat) + "</h3></div>" +
               "<p>Fecha: " + java.time.LocalDate.now().toString() + "</p>" +
               "</div></body></html>";
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        String orderIdStr = req.getParameter("order_id");
        if (orderIdStr == null) {
            out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "order_id missing")));
            return;
        }

        int orderId = Integer.parseInt(orderIdStr);
        String paymentId = "FAKE-" + orderId + "-" + Instant.now().toEpochMilli();

        Connection conn = null;
        try {
            conn = Db.getConnection();
            // Verify order exists
            PreparedStatement ps = conn.prepareStatement("SELECT id, total FROM orders WHERE id = ?");
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "Order not found")));
                return;
            }

            // Mark order as pending_payment
            PreparedStatement upd = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?");
            upd.setString(1, "pending_payment");
            upd.setInt(2, orderId);
            upd.executeUpdate();

            // Return fake approval URL (frontend can call capture directly)
            String approvalUrl = "/api/fakepay/approve?payment_id=" + paymentId + "&order_id=" + orderId;

            out.println(JsonUtil.toJson(java.util.Map.of(
                "status", "ok",
                "payment_id", paymentId,
                "approval_url", approvalUrl
            )));

        } catch (SQLException e) {
            out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "DB error")));
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    private void handleCapture(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        String orderIdStr = req.getParameter("order_id");
        if (orderIdStr == null) {
            out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "order_id missing")));
            return;
        }
        int orderId = Integer.parseInt(orderIdStr);

        Connection conn = null;
        try {
            conn = Db.getConnection();
            // Check order exists
            PreparedStatement ps = conn.prepareStatement("SELECT id, total, status FROM orders WHERE id = ?");
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "Order not found")));
                return;
            }

            String prevStatus = rs.getString("status");

            // Simulate capture processing time
            try { Thread.sleep(800); } catch (InterruptedException e) { /* ignore */ }

            // After marking as paid, build invoice (with VAT), persist as HTML under webapp/invoices,
            // and notify customer + admins via EmailUtil.
            double vatRate = 0.21; // 21% IVA
            double total = rs.getDouble("total");
            double vatAmount = Math.round(total * vatRate * 100.0) / 100.0;
            double grandTotal = Math.round((total + vatAmount) * 100.0) / 100.0;

            // Update order status to paid and store VAT/total_with_vat
            PreparedStatement upd = conn.prepareStatement("UPDATE orders SET status = ?, vat = ?, total_with_vat = ? WHERE id = ?");
            upd.setString(1, "paid");
            upd.setDouble(2, vatAmount);
            upd.setDouble(3, grandTotal);
            upd.setInt(4, orderId);
            upd.executeUpdate();

            // Build items list HTML from order_items
            StringBuilder itemsList = new StringBuilder();
            try (PreparedStatement itemsPs = conn.prepareStatement(
                    "SELECT product_name, quantity, price FROM order_items WHERE order_id = ?")) {
                itemsPs.setInt(1, orderId);
                ResultSet itemsRs = itemsPs.executeQuery();
                while (itemsRs.next()) {
                    String pname = itemsRs.getString("product_name");
                    int qty = itemsRs.getInt("quantity");
                    double price = itemsRs.getDouble("price");
                    double lineTotal = Math.round(qty * price * 100.0) / 100.0;
                    itemsList.append(String.format("<tr><td>%s</td><td>%d</td><td>€%.2f</td><td>€%.2f</td></tr>",
                        pname, qty, price, lineTotal));
                }
            } catch (SQLException e) {
                // ignore items building error, still proceed
            }

            String invoiceHtml = buildInvoiceHtml(orderId, total, vatAmount, grandTotal, itemsList.toString(), req);

            // Save invoice to webapp/invoices so it's accessible via HTTP
            try {
                String invoicesPath = getServletContext().getRealPath("/invoices");
                java.nio.file.Path invoicesDir = java.nio.file.Paths.get(invoicesPath == null ? "invoices" : invoicesPath);
                java.nio.file.Files.createDirectories(invoicesDir);
                java.nio.file.Path file = invoicesDir.resolve("invoice-" + orderId + ".html");
                java.nio.file.Files.writeString(file, invoiceHtml, java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception e) {
                // Log but don't fail
                System.err.println("Error saving invoice: " + e.getMessage());
            }

            // Retrieve user info to notify
            String userName = "Cliente";
            String userEmail = "";
            try (PreparedStatement userPs = conn.prepareStatement("SELECT username, email FROM users WHERE id = (SELECT user_id FROM orders WHERE id = ?)")) {
                userPs.setInt(1, orderId);
                ResultSet ur = userPs.executeQuery();
                if (ur.next()) {
                    userName = ur.getString("username");
                    userEmail = ur.getString("email");
                }
            } catch (SQLException e) {
                // ignore
            }

            // Append invoice link to items HTML for email bodies
            String invoiceLink = "/" + (req.getContextPath().replaceAll("^/", "")) + "/invoices/invoice-" + orderId + ".html";
            String itemsHtmlForEmail = "<table border=\"1\" cellpadding=\"6\"><thead><tr><th>Producto</th><th>Cant</th><th>Precio</th><th>Importe</th></tr></thead><tbody>" + itemsList.toString() + "</tbody></table>" +
                String.format("<p>IVA (21%%): €%.2f</p><p>Total con IVA: €%.2f</p><p><a href=\"%s\">Ver factura</a></p>", vatAmount, grandTotal, invoiceLink);

            try {
                // Email al cliente
                if (userEmail != null && !userEmail.isEmpty()) {
                    EmailUtil.sendOrderConfirmation(userEmail, userName, orderId, grandTotal, itemsHtmlForEmail);
                }
                // Email a los trabajadores
                EmailUtil.sendNewOrderNotification(orderId, userName, userEmail, grandTotal, itemsHtmlForEmail);
            } catch (Exception e) {
                System.err.println("Error sending invoice emails: " + e.getMessage());
            }

            out.println(JsonUtil.toJson(java.util.Map.of(
                "status", "ok",
                "message", "Payment captured",
                "previous_status", prevStatus,
                "invoice_url", invoiceLink
            )));

        } catch (SQLException e) {
            out.println(JsonUtil.toJson(java.util.Map.of("status", "error", "message", "DB error")));
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }
}
