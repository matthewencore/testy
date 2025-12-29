package ru.n1str.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration manager for loading and providing test configuration properties
 */
public class ConfigurationManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationManager.class);
    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties;
    
    static {
        loadProperties();
    }
    
    private static void loadProperties() {
        properties = new Properties();
        try (InputStream input = ConfigurationManager.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                logger.error("Unable to find {}", CONFIG_FILE);
                return;
            }
            properties.load(input);
            logger.info("Configuration loaded successfully from {}", CONFIG_FILE);
        } catch (IOException ex) {
            logger.error("Error loading configuration file", ex);
        }
    }
    
    // Web Configuration
    public static String getWebBaseUrl() {
        return getProperty("web.base.url", "https://en.wikipedia.org");
    }
    
    public static String getWebBrowser() {
        return System.getProperty("browser", 
                getProperty("web.browser", "chrome"));
    }
    
    public static boolean isHeadless() {
        return Boolean.parseBoolean(
                System.getProperty("headless", 
                        getProperty("web.headless", "false")));
    }
    
    public static int getWebImplicitWait() {
        return Integer.parseInt(getProperty("web.implicit.wait", "10"));
    }
    
    public static int getWebExplicitWait() {
        return Integer.parseInt(getProperty("web.explicit.wait", "15"));
    }
    
    public static int getPageLoadTimeout() {
        return Integer.parseInt(getProperty("web.page.load.timeout", "30"));
    }
    
    // Mobile Configuration
    public static String getAppiumServerUrl() {
        return System.getProperty("appiumUrl",
                getProperty("appium.server.url", "http://127.0.0.1:4723"));
    }
    
    public static String getMobilePlatformName() {
        return getProperty("mobile.platform.name", "Android");
    }
    
    public static String getMobilePlatformVersion() {
        return getProperty("mobile.platform.version", "11.0");
    }
    
    public static String getMobileDeviceName() {
        return getProperty("mobile.device.name", "Android Emulator");
    }
    
    public static String getAppPackage() {
        return getProperty("mobile.app.package", "org.wikipedia");
    }
    
    public static String getAppActivity() {
        return getProperty("mobile.app.activity", "org.wikipedia.main.MainActivity");
    }
    
    public static String getAutomationName() {
        return getProperty("mobile.automation.name", "UiAutomator2");
    }
    
    public static int getMobileImplicitWait() {
        return Integer.parseInt(getProperty("mobile.implicit.wait", "10"));
    }
    
    public static int getMobileExplicitWait() {
        return Integer.parseInt(getProperty("mobile.explicit.wait", "15"));
    }
    
    // Screenshot Configuration
    public static boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(getProperty("screenshot.on.failure", "true"));
    }
    
    public static String getScreenshotFolder() {
        return getProperty("screenshot.folder", "target/screenshots");
    }
    
    private static String getProperty(String key, String defaultValue) {
        if (properties == null) {
            logger.warn("Properties not loaded, using default value for {}", key);
            return defaultValue;
        }
        String value = properties.getProperty(key, defaultValue);
        logger.debug("Property {} = {}", key, value);
        return value;
    }
}


