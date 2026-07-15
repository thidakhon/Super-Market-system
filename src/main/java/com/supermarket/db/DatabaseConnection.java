package com.supermarket.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Single place that knows how to connect to PostgreSQL.
 * Update the constants below (or set them via environment variables) to match your setup.
 */
public class DatabaseConnection {

    // ---- Edit these to match your local PostgreSQL install ----
    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "5432");
    private static final String DB_NAME = System.getenv().getOrDefault("DB_NAME", "supermarket_db");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "120525");

    private static final String URL =
            "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC driver not found on classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String getDiagnosticInfo() {
        return String.format("URL=%s, USER=%s, DB_NAME=%s, HOST=%s, PORT=%s", URL, USER, DB_NAME, HOST, PORT);
    }
}
