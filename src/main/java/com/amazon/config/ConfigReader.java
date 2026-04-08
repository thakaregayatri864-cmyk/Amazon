package com.amazon.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Singleton that loads config.properties once.
 *
 * IMPORTANT: Uses getResourceAsStream() to load from CLASSPATH.
 * This works correctly whether you run from Eclipse, Maven CLI, or CI/CD.
 * A relative file path like "src/test/resources/..." breaks in Eclipse
 * because the working directory changes depending on how you launch the test.
 *
 * Usage: ConfigReader.get("base.url")
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;

    // Classpath resource name — Maven copies src/test/resources into classpath automatically
    private static final String CONFIG_FILE = "config.properties";

    private ConfigReader() {}

    private static Properties getProperties() {
        if (properties == null) {
            properties = new Properties();

            // getResourceAsStream loads from classpath — works in Eclipse + Maven + CI/CD
            try (InputStream is = ConfigReader.class
                    .getClassLoader()
                    .getResourceAsStream(CONFIG_FILE)) {

                if (is == null) {
                    throw new RuntimeException(
                        "config.properties not found on classpath! " +
                        "Make sure it exists in src/test/resources/");
                }

                properties.load(is);
                log.info("Config loaded from classpath: {}", CONFIG_FILE);
                log.info("headless = {}", properties.getProperty("headless"));
                log.info("browser  = {}", properties.getProperty("browser"));

            } catch (IOException e) {
                log.error("Failed to load config.properties: {}", e.getMessage());
                throw new RuntimeException("Cannot load config.properties", e);
            }
        }
        return properties;
    }

    /**
     * Returns value for a key.
     * System property (-Dkey=value) takes priority over properties file.
     * This allows CI/CD to override: mvn test -Dheadless=true -Dbrowser=firefox
     */
    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            log.debug("Using system property override: {}={}", key, sysProp);
            return sysProp;
        }
        return getProperties().getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
