package com.ponpaper.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import java.util.logging.Logger;

public final class Db {
    private static final Logger LOG = Logger.getLogger(Db.class.getName());
    private static String url;
    private static String user;
    private static String pass;

    static {
        try {
            // 1) Cargar desde properties si existe
            Properties props = new Properties();
            try (InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            }

            // 2) Variables de entorno tienen prioridad
            String envJdbcUrl = System.getenv("JDBC_URL");
            String envHost = System.getenv("DB_HOST");
            String envPort = System.getenv("DB_PORT");
            String envName = System.getenv("DB_NAME");
            String envUser = System.getenv("DB_USER");
            String envPass = System.getenv("DB_PASS");

            // URL de conexión
            if (envJdbcUrl != null && !envJdbcUrl.isBlank()) {
                url = envJdbcUrl;
            } else if (envHost != null && !envHost.isBlank()) {
                String host = envHost;
                String port = (envPort == null || envPort.isBlank()) ? "3306" : envPort;
                String dbName = (envName == null || envName.isBlank()) ? "ponpaperconnect" : envName;
                url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC", host, port, dbName);
            } else {
                url = props.getProperty("jdbc.url", "jdbc:mysql://localhost:3307/ponpaperconnect?useSSL=false&serverTimezone=UTC");
            }

            // Usuario y password
            user = firstNonBlank(envUser, props.getProperty("jdbc.user", "root"));
            pass = firstNonBlank(envPass, props.getProperty("jdbc.password", "1234"));

            // Cargar driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error inicializando configuración de base de datos", e);
        }
    }

    private static String firstNonBlank(String a, String b) {
        return (a != null && !a.isBlank()) ? a : Objects.requireNonNullElse(b, "");
    }

    private Db() {}

    public static Connection getConnection() {
        try {
            // Log básico de conexión (sin exponer contraseña)
            LOG.info(() -> "Connecting to DB: url=" + url + ", user=" + user);
            Connection conn = DriverManager.getConnection(url, user, pass);
            return conn;
        } catch (SQLException e) {
            // Log con detalles útiles
            LOG.severe("DB connection failed: message=" + e.getMessage() + ", sqlState=" + e.getSQLState() + ", errorCode=" + e.getErrorCode() + ", url=" + url + ", user=" + user);
            throw new RuntimeException("No se pudo obtener la conexión a la BD", e);
        }
    }
}
