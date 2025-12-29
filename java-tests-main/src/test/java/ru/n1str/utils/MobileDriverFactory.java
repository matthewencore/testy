package ru.n1str.utils;

import java.net.MalformedURLException;
import java.net.Socket;
import java.net.URL;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import ru.n1str.config.ConfigurationManager;

/**
 * Factory class for creating Appium AndroidDriver instances
 */
public class MobileDriverFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(MobileDriverFactory.class);
    
    /**
     * Creates an AndroidDriver instance based on configuration
     * 
     * @return configured AndroidDriver instance
     * @throws MalformedURLException if Appium server URL is invalid
     */
    public static AndroidDriver createAndroidDriver() throws MalformedURLException {
        logger.info("Creating Android driver for Wikipedia app");
        
        UiAutomator2Options options = new UiAutomator2Options();
        
        // Basic capabilities
        options.setPlatformName(ConfigurationManager.getMobilePlatformName());
        options.setPlatformVersion(ConfigurationManager.getMobilePlatformVersion());
        options.setDeviceName(ConfigurationManager.getMobileDeviceName());
        options.setAutomationName(ConfigurationManager.getAutomationName());
        
        // App capabilities
        options.setAppPackage(ConfigurationManager.getAppPackage());
        options.setAppActivity(ConfigurationManager.getAppActivity());
        
        // Additional capabilities for stability
        options.setFullReset(false);
        options.setAutoGrantPermissions(true);
        options.setNewCommandTimeout(Duration.ofSeconds(120));
        
        // Ensure app starts
        options.setCapability("autoLaunch", true);
        options.setCapability("appWaitActivity", "*");  // Wait for any activity
        
        // Performance settings
        options.setCapability("uiautomator2ServerLaunchTimeout", 60000);
        options.setCapability("adbExecTimeout", 60000);
        options.setCapability("androidInstallTimeout", 90000);
        
        String appiumUrl = ConfigurationManager.getAppiumServerUrl();
        logger.info("Raw Appium URL from config: '{}'", appiumUrl);
        
        if (appiumUrl == null || appiumUrl.trim().isEmpty()) {
            appiumUrl = "http://127.0.0.1:4723";
            logger.warn("Appium URL was empty, using default: {}", appiumUrl);
        }
        
        URL appiumServerUrl = new URL(appiumUrl);
        logger.info("Connecting to Appium server at {}", appiumServerUrl);
        
        AndroidDriver driver = new AndroidDriver(appiumServerUrl, options);
        
        // Set timeouts
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigurationManager.getMobileImplicitWait()));
        
        logger.info("Android driver created successfully");
        return driver;
    }
    
    /**
     * Checks if Appium server is available
     * 
     * @return true if Appium server is accessible
     */
    public static boolean isAppiumServerAvailable() {
        try {
            String appiumUrl = ConfigurationManager.getAppiumServerUrl();
            
            // Handle empty or null URL
            if (appiumUrl == null || appiumUrl.trim().isEmpty()) {
                appiumUrl = "http://127.0.0.1:4723";
                logger.info("Appium URL was empty, using default: {}", appiumUrl);
            }
            
            // Ensure URL has protocol
            if (!appiumUrl.startsWith("http://") && !appiumUrl.startsWith("https://")) {
                appiumUrl = "http://" + appiumUrl;
            }
            
            // Remove trailing slash if present
            if (appiumUrl.endsWith("/")) {
                appiumUrl = appiumUrl.substring(0, appiumUrl.length() - 1);
            }
            
            // Try multiple endpoints for different Appium versions (Appium 3.x uses root endpoint)
            String[] endpoints = {"/", "/status", "/wd/hub/status", "/sessions"};
            boolean serverAvailable = false;
            String lastError = null;
            
            for (String endpoint : endpoints) {
                try {
                    URL url = new URL(appiumUrl + endpoint);
                    java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(2000);
                    connection.setReadTimeout(2000);
                    connection.setInstanceFollowRedirects(true);
                    
                    int responseCode = connection.getResponseCode();
                    connection.disconnect();
                    
                    // Accept any response code except connection errors
                    // 200 = OK, 404 = endpoint not found but server is up, 405 = method not allowed but server is up
                    // 500 = server error but server is running
                    if (responseCode >= 200 && responseCode < 600) {
                        logger.info("Appium server is available at {} (endpoint: {}, response: {})", appiumUrl, endpoint, responseCode);
                        serverAvailable = true;
                        break;
                    }
                } catch (java.net.ConnectException e) {
                    // Connection refused - server is not running
                    lastError = "Connection refused: " + e.getMessage();
                    logger.debug("Connection refused for endpoint {}: {}", endpoint, e.getMessage());
                    continue;
                } catch (java.net.SocketTimeoutException e) {
                    lastError = "Connection timeout: " + e.getMessage();
                    logger.debug("Connection timeout for endpoint {}: {}", endpoint, e.getMessage());
                    continue;
                } catch (Exception e) {
                    // For other exceptions, check if it's a connection-related error
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && (errorMsg.contains("Connection refused") || 
                                             errorMsg.contains("Connection timed out") ||
                                             errorMsg.contains("No route to host"))) {
                        lastError = errorMsg;
                        logger.debug("Connection error for endpoint {}: {}", endpoint, errorMsg);
                        continue;
                    } else {
                        // Other errors might mean server is running but endpoint doesn't exist
                        // Try next endpoint
                        logger.debug("Error checking endpoint {}: {}", endpoint, e.getMessage());
                        continue;
                    }
                }
            }
            
            // If HTTP check failed, try simple TCP socket connection as fallback
            if (!serverAvailable) {
                try {
                    URL url = new URL(appiumUrl);
                    String host = url.getHost();
                    int port = url.getPort() != -1 ? url.getPort() : 4723;
                    
                    try (Socket socket = new Socket()) {
                        socket.connect(new java.net.InetSocketAddress(host, port), 2000);
                        logger.info("Appium server is reachable via TCP at {}:{}", host, port);
                        serverAvailable = true;
                    }
                } catch (Exception e) {
                    logger.warn("Appium server is not available at {}. Last error: {}", appiumUrl, lastError);
                }
            }
            
            return serverAvailable;
        } catch (Exception e) {
            logger.warn("Appium server is not available: {}", e.getMessage());
            return false;
        }
    }
}


