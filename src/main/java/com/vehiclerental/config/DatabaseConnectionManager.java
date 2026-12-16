package com.vehiclerental.config;

import com.vehiclerental.exceptions.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnectionManager {

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("PostgreSQL JDBC Driver not found in classpath.", e);
        }
    }

    private DatabaseConnectionManager() {
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                AppConfig.getDbUrl(),
                AppConfig.getDbUsername(),
                AppConfig.getDbPassword()
            );
        } catch (SQLException e) {
            throw new DatabaseConnectionException(
                "Unable to connect to PostgreSQL database at " + AppConfig.getDbUrl()
                + ". Verify PostgreSQL service is running and credentials in config.properties are valid.",
                e
            );
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed() && conn.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }
}