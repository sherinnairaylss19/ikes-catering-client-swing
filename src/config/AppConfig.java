package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Central configuration for the Swing client. */
public final class AppConfig {
    private static final String DEFAULT_API_BASE_URL =
            "http://localhost/ikes-catering-application-php/public";
    private static final Properties PROPERTIES = loadProperties();

    private AppConfig() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        Path path = Path.of("app.properties");
        if (Files.isRegularFile(path)) {
            try (InputStream input = Files.newInputStream(path)) {
                properties.load(input);
            } catch (IOException ex) {
                System.err.println("Tidak dapat membaca app.properties: " + ex.getMessage());
            }
        }
        return properties;
    }

    public static String apiBaseUrl() {
        String value = System.getProperty("ikes.api.baseUrl");
        if (value == null || value.isBlank()) {
            value = System.getenv("IKES_API_BASE_URL");
        }
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty("api.baseUrl", DEFAULT_API_BASE_URL);
        }
        return trimTrailingSlash(value.trim());
    }

    public static String endpoint(String path) {
        String cleanPath = path == null ? "" : path.trim().replaceAll("^/+", "");
        return cleanPath.isEmpty() ? apiBaseUrl() : apiBaseUrl() + "/" + cleanPath;
    }

    public static String websocketUrl() {
        String value = System.getProperty("ikes.websocket.url");
        if (value == null || value.isBlank()) {
            value = System.getenv("IKES_WEBSOCKET_URL");
        }
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty("websocket.url", "ws://localhost:8080");
        }
        return value.trim();
    }

    private static String trimTrailingSlash(String value) {
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }
}
