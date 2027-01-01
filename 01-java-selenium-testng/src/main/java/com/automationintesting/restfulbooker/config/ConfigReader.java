package com.automationintesting.restfulbooker.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads configuration properties with system-property overrides (-Dkey=value)
 * and environment-aware baseUrl resolution (-Denv=dev|qa).
 */
public final class ConfigReader {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream stream = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (stream != null) {
                PROPERTIES.load(stream);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        return System.getProperty(key, PROPERTIES.getProperty(key));
    }

    public static String getEnvironment() {
        String env = get("env");
        return (env == null || env.isBlank()) ? "dev" : env.trim().toLowerCase();
    }

    public static String getBaseUrl() {
        String override = System.getProperty("baseUrl");
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String envUrl = get("baseUrl." + getEnvironment());
        if (envUrl != null && !envUrl.isBlank()) {
            return envUrl.trim();
        }
        return get("baseUrl");
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Integer.parseInt(value.trim());
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value.trim());
    }
}
