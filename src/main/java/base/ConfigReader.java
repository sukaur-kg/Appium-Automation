package base;

import java.io.InputStream;
import java.util.Properties;

/**
 * Loads framework configuration from config.properties on the classpath.
 */
public class ConfigReader {

    private static final Properties props = new Properties();

    static {
        try (InputStream stream = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (stream == null) {
                throw new RuntimeException(
                        "config.properties NOT FOUND on classpath");
            }
            props.load(stream);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize ConfigReader", e);
        }
    }

    /**
     * Returns the value for key, or null if absent.
     */
    public static String get(String key) {
        return props.getProperty(key);
    }

    public static String getOrThrow(String key) {
        String envKey = key.replace(".", "_").replace("-", "_").toUpperCase();
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = props.getProperty(key);
        if (propVal != null && !propVal.isBlank()) {
            return propVal.trim();
        }
        throw new RuntimeException(
                "Config key '" + key + "' not found in config.properties " +
                        "and env var '" + envKey + "' is not set.");
    }
}