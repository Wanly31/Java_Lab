package ua.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final String CONFIG_FILE = "config.properties";

    private final Properties properties;

    public AppConfig() {
        this.properties = new Properties();
        loadConfiguration();
        logger.info("Configuration loaded successfully");
    }

    public AppConfig(Properties properties) {
        this.properties = new Properties(properties);
        logger.debug("Configuration created with custom properties");
    }

    private void loadConfiguration() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                logger.warn("Configuration file '{}' not found, using defaults", CONFIG_FILE);
                loadDefaults();
                return;
            }

            properties.load(input);
            logger.info("Loaded configuration from '{}'", CONFIG_FILE);

        } catch (IOException e) {
            logger.error("Failed to load configuration file '{}': {}", CONFIG_FILE, e.getMessage());
            loadDefaults();
        }
    }

    private void loadDefaults() {
        properties.setProperty("data.json.users", "data/users.json");
        properties.setProperty("data.yaml.users", "data/users.yaml");
        properties.setProperty("data.json.posts", "data/posts.json");
        properties.setProperty("data.yaml.posts", "data/posts.yaml");
        properties.setProperty("data.json.comments", "data/comments.json");
        properties.setProperty("data.yaml.comments", "data/comments.yaml");
        properties.setProperty("data.json.friendrequests", "data/friend_requests.json");
        properties.setProperty("data.yaml.friendrequests", "data/friend_requests.yaml");
        properties.setProperty("test.data.user.count", "5");
        properties.setProperty("test.data.post.count", "3");
        properties.setProperty("test.data.comment.count", "4");
        properties.setProperty("app.name", "Jackson Serialization Demo");
        properties.setProperty("app.version", "1.0.0");
        logger.info("Default configuration loaded");
    }

    public String getJsonFilePath(String entityType) {
        String key = "data.json." + entityType.toLowerCase();
        String path = properties.getProperty(key);
        if (path == null) {
            path = "data/" + entityType.toLowerCase() + ".json";
            logger.warn("No configuration found for '{}', using default: {}", key, path);
        }
        return path;
    }

    public String getYamlFilePath(String entityType) {
        String key = "data.yaml." + entityType.toLowerCase();
        String path = properties.getProperty(key);
        if (path == null) {
            path = "data/" + entityType.toLowerCase() + ".yaml";
            logger.warn("No configuration found for '{}', using default: {}", key, path);
        }
        return path;
    }

    public int getTestDataCount(String entityType) {
        String key = "test.data." + entityType.toLowerCase() + ".count";
        String countStr = properties.getProperty(key, "5");
        try {
            int count = Integer.parseInt(countStr);
            if (count <= 0) {
                logger.warn("Invalid count '{}' for '{}', using default: 5", count, key);
                return 5;
            }
            return count;
        } catch (NumberFormatException e) {
            logger.error("Invalid number format '{}' for '{}', using default: 5", countStr, key);
            return 5;
        }
    }

    public String getAppName() {
        return properties.getProperty("app.name", "Jackson Serialization Demo");
    }

    public String getAppVersion() {
        return properties.getProperty("app.version", "1.0.0");
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public void logConfiguration() {
        logger.info("=== Current Configuration ===");
        logger.info("Application: {} v{}", getAppName(), getAppVersion());
        logger.info("JSON Users file: {}", getJsonFilePath("users"));
        logger.info("YAML Users file: {}", getYamlFilePath("users"));
        logger.info("JSON Posts file: {}", getJsonFilePath("posts"));
        logger.info("YAML Posts file: {}", getYamlFilePath("posts"));
        logger.info("Test user count: {}", getTestDataCount("user"));
        logger.info("Test post count: {}", getTestDataCount("post"));
        logger.info("============================");
    }
}