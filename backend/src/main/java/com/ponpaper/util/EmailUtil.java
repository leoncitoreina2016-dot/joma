package com.ponpaper.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class EmailUtil {

    private static Properties emailConfig;
    private static final Logger LOG = Logger.getLogger(EmailUtil.class.getName());
    
    static {
        emailConfig = new Properties();
        try (InputStream is = EmailUtil.class.getClassLoader().getResourceAsStream("email.properties")) {
            if (is != null) {
                emailConfig.load(is);
                LOG.fine("Configuración de email cargada");
            } else {
                LOG.warning("No se encontró email.properties");
            }
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error al cargar email.properties: " + e.getMessage(), e);
        }
    }

    /**
     * Envía un email de notificación de nuevo pedido a los trabajadores
     */
    public static void sendNewOrderNotification(int orderId, String customerName, String customerEmail, 
                                                 double total, String items) {
        String recipients = emailConfig.getProperty("mail.notification.recipients");
        
        if (recipients == null || recipients.isEmpty()) {
            LOG.fine("No hay destinatarios configurados para notificaciones");
            return;
        }

        String subject = "🛒 Nuevo Pedido #" + orderId + " - PONPAPERConnect";
        
        String body = buildOrderNotificationHtml(orderId, customerName, customerEmail, total, items);

        String[] recipientArray = recipients.split(",");
        for (String recipient : recipientArray) {
            sendEmail(recipient.trim(), subject, body);
        }
    }

    /**
     * Envía un email de confirmación de pedido al cliente
     */
    public static void sendOrderConfirmation(String customerEmail, String customerName, 
                                             int orderId, double total, String items) {
        String subject = "✅ Confirmación de Pedido #" + orderId + " - PONPAPERConnect";
        
        String body = buildOrderConfirmationHtml(customerName, orderId, total, items);

        sendEmail(customerEmail, subject, body);
    }

    /**
     * Envía un email genérico
     */
    private static void sendEmail(String to, String subject, String htmlBody) {
        try {
            String host = emailConfig.getProperty("mail.smtp.host");
            String port = emailConfig.getProperty("mail.smtp.port");
            String username = emailConfig.getProperty("mail.smtp.user");
            String password = emailConfig.getProperty("mail.smtp.password");
            String from = emailConfig.getProperty("mail.from");
            String fromName = emailConfig.getProperty("mail.from.name", "PONPAPERConnect");

            if (host == null || username == null || password == null) {
                System.err.println("❌ [EmailUtil] Configuración de email incompleta");
                return;
            }

            // Configurar propiedades de JavaMail
            Properties props = new Properties();
            props.put("mail.smtp.host", host);
            props.put("mail.smtp.port", port);
            props.put("mail.smtp.auth", emailConfig.getProperty("mail.smtp.auth", "true"));
            props.put("mail.smtp.starttls.enable", emailConfig.getProperty("mail.smtp.starttls.enable", "true"));
            props.put("mail.smtp.ssl.trust", host);

            // Crear sesión
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            // Crear mensaje
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from, fromName));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(htmlBody, "text/html; charset=utf-8");

            // Enviar
            Transport.send(message);
            
            LOG.fine("Email enviado a: " + to);

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al enviar email a " + to + ": " + e.getMessage(), e);
        }
    }

    /**
     * Construye el HTML para la notificación a trabajadores
     */
    private static String buildOrderNotificationHtml(int orderId, String customerName, 
                                                      String customerEmail, double total, String items) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #EA5455; color: white; padding: 20px; text-align: center; border-radius: 8px 8px 0 0; }
                    .content { background: #f9f9f9; padding: 20px; border: 1px solid #ddd; }
                    .order-info { background: white; padding: 15px; margin: 15px 0; border-radius: 5px; }
                    .label { font-weight: bold; color: #666; }
                    .value { color: #333; margin-left: 10px; }
                    .total { font-size: 1.5em; color: #EA5455; font-weight: bold; }
                    .footer { text-align: center; padding: 20px; color: #666; font-size: 0.9em; }
                    .btn { display: inline-block; padding: 12px 24px; background: #EA5455; color: white; text-decoration: none; border-radius: 5px; margin: 10px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🛒 Nuevo Pedido Recibido</h1>
                    </div>
                    <div class="content">
                        <p>Se ha recibido un nuevo pedido en PONPAPERConnect:</p>
                        
                        <div class="order-info">
                            <p><span class="label">Pedido #:</span><span class="value">%d</span></p>
                            <p><span class="label">Cliente:</span><span class="value">%s</span></p>
                            <p><span class="label">Email:</span><span class="value">%s</span></p>
                            <p><span class="label">Total:</span><span class="value total">€%.2f</span></p>
                        </div>

                        <h3>Productos:</h3>
                        <div class="order-info">
                            %s
                        </div>

                        <center>
                            <a href="http://localhost:5501/pages/admin-pedidos.html" class="btn">
                                Ver Panel de Pedidos
                            </a>
                        </center>
                    </div>
                    <div class="footer">
                        <p>PONPAPERConnect - Sistema de Gestión de Pedidos</p>
                        <p>Este es un correo automático, por favor no responder.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(orderId, customerName, customerEmail, total, items);
    }

    /**
     * Construye el HTML para la confirmación al cliente
     */
    private static String buildOrderConfirmationHtml(String customerName, int orderId, 
                                                      double total, String items) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #EA5455; color: white; padding: 20px; text-align: center; border-radius: 8px 8px 0 0; }
                    .content { background: #f9f9f9; padding: 20px; border: 1px solid #ddd; }
                    .order-info { background: white; padding: 15px; margin: 15px 0; border-radius: 5px; }
                    .label { font-weight: bold; color: #666; }
                    .value { color: #333; margin-left: 10px; }
                    .total { font-size: 1.5em; color: #EA5455; font-weight: bold; }
                    .footer { text-align: center; padding: 20px; color: #666; font-size: 0.9em; }
                    .success { color: #28a745; font-size: 1.2em; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>✅ Pedido Confirmado</h1>
                    </div>
                    <div class="content">
                        <p class="success">¡Gracias por tu pedido, %s!</p>
                        <p>Hemos recibido tu pedido correctamente y lo estamos procesando.</p>
                        
                        <div class="order-info">
                            <p><span class="label">Número de pedido:</span><span class="value">#%d</span></p>
                            <p><span class="label">Total:</span><span class="value total">€%.2f</span></p>
                        </div>

                        <h3>Resumen del pedido:</h3>
                        <div class="order-info">
                            %s
                        </div>

                        <p><strong>¿Qué sigue?</strong></p>
                        <ul>
                            <li>Procesaremos tu pedido en las próximas 24-48 horas</li>
                            <li>Te enviaremos un email cuando se envíe</li>
                            <li>Puedes ver el estado en tu cuenta</li>
                        </ul>
                    </div>
                    <div class="footer">
                        <p>PONPAPERConnect - Soluciones sostenibles para rotulación</p>
                        <p>Si tienes alguna duda, contáctanos respondiendo a este email.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(customerName, orderId, total, items);
    }
}
