package com.placement.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }

        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "3306");
        String db   = System.getenv().getOrDefault("DB_NAME", "defaultdb");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String pass = System.getenv().getOrDefault("DB_PASSWORD", "");
        String ssl  = System.getenv().getOrDefault("DB_SSL_MODE", "PREFERRED");

        String url = String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=true&requireSSL=%s&serverTimezone=UTC",
            host, port, db, "REQUIRED".equalsIgnoreCase(ssl)
        );
        return DriverManager.getConnection(url, user, pass);
    }
}
