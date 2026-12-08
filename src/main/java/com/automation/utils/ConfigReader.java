package com.automation.utils;

import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads configuration from {@code config.properties} and resolves runtime overrides
 * from JVM system properties (e.g. {@code -Dbrowser=firefox}, {@code -Dheadless=true}).
 */
public final class ConfigReader {

    private static final Logger LOG = LoggerUtil.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
    }

    private static void loadProperties() {
        try (InputStream classPathStream = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (classPathStream != null) {
                PROPERTIES.load(classPathStream);
                LOG.info("Loaded configuration from classpath resource: {}", CONFIG_FILE);
                return;
            }
        } catch (IOException e) {
            LOG.error("Failed to read {} from classpath", CONFIG_FILE, e);
            throw new IllegalStateException("Unable to load configuration from classpath: " + CONFIG_FILE, e);
        }

        Path fallbackPath = Paths.get("src", "test", "resources", CONFIG_FILE);
        if (Files.exists(fallbackPath)) {
            try (InputStream fileStream = Files.newInputStream(fallbackPath)) {
                PROPERTIES.load(fileStream);
                LOG.info("Loaded configuration from file path: {}", fallbackPath.toAbsolutePath());
                return;
            } catch (IOException e) {
                LOG.error("Failed to read {} from file path {}", fallbackPath, CONFIG_FILE, e);
                throw new IllegalStateException("Unable to load configuration file: " + fallbackPath, e);
            }
        }

        throw new IllegalStateException("Configuration file not found on classpath or at " + fallbackPath);
    }

    /**
     * Resolves a property value, giving precedence to non-blank JVM system properties.
     *
     * @param key configuration key
     * @return resolved value, or {@code null} if absent
     */
    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (isValidOverride(sysValue)) {
            return sysValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        return fileValue != null ? fileValue.trim() : null;
    }

    /**
     * Resolves a property value with a fallback default when missing or blank.
     *
     * @param key          configuration key
     * @param defaultValue fallback value
     * @return resolved value or {@code defaultValue}
     */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    public static String getBrowser() {
        return get("browser", "chrome");
    }

    public static String getBaseUrl() {
        return get("baseUrl", "https://www.saucedemo.com");
    }

    public static int getTimeout() {
        return getInt("timeout", 10);
    }

    public static int getPageLoadTimeout() {
        return getInt("pageLoadTimeout", 30);
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }

    public static int getRetryCount() {
        return getInt("retryCount", 1);
    }

    private static int getInt(String key, int defaultValue) {
        String raw = get(key);
        if (raw == null || raw.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid integer for key '{}' ('{}'); falling back to {}", key, raw, defaultValue);
            return defaultValue;
        }
    }

    private static boolean isValidOverride(String value) {
        return value != null && !value.trim().isEmpty() && !value.trim().startsWith("${");
    }
}
