package com.vehiclerental.config;

import com.vehiclerental.exceptions.DatabaseConnectionException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {

    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = AppConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new DatabaseConnectionException(
                    "Missing src/main/resources/config.properties. Copy config.properties.example and set your PostgreSQL password."
                );
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new DatabaseConnectionException("Failed to load config.properties: " + e.getMessage(), e);
        }
    }

    private AppConfig() {
    }

    public static String getDbUrl() {
        return getRequiredProperty("db.url");
    }

    public static String getDbUsername() {
        return getRequiredProperty("db.username");
    }

    public static String getDbPassword() {
        return getRequiredProperty("db.password");
    }

    public static String getImagesDirectory() {
        return PROPERTIES.getProperty("app.images.dir", "vehicle-images").trim();
    }

    private static String getRequiredProperty(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DatabaseConnectionException("Missing required property '" + key + "' in config.properties.");
        }
        return value.trim();
    }
}