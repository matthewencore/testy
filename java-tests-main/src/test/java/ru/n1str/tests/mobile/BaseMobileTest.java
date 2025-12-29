package ru.n1str.tests.mobile;

import java.time.Duration;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import io.appium.java_client.android.AndroidDriver;
import ru.n1str.config.ConfigurationManager;
import ru.n1str.utils.MobileDriverFactory;
import ru.n1str.utils.ScreenshotHelper;

/**
 * Base class for all mobile tests providing common setup and teardown functionality
 */
public abstract class BaseMobileTest {
    
    protected static final Logger logger = LoggerFactory.getLogger(BaseMobileTest.class);
    protected AndroidDriver driver;
    protected WebDriverWait wait;
    
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logger.info("Setting up mobile test environment");
        
        String appiumUrl = ConfigurationManager.getAppiumServerUrl();
        if (appiumUrl == null || appiumUrl.trim().isEmpty()) {
            appiumUrl = "http://127.0.0.1:4723";
        }
        logger.info("Checking Appium server availability at: {}", appiumUrl);
        
        // Check if Appium server is available before attempting connection
        boolean serverAvailable = MobileDriverFactory.isAppiumServerAvailable();
        logger.info("Appium server availability check result: {}", serverAvailable);
        
        if (!serverAvailable) {
            logger.warn("Appium server is not available at {}. Skipping mobile tests.", appiumUrl);
            throw new SkipException("Appium server is not running at " + appiumUrl + 
                    ". Please start Appium server or skip mobile tests.");
        }
        
        try {
            logger.info("Appium server is available, creating Android driver...");
            logger.info("Device name: {}, Platform: {}, Package: {}, Activity: {}", 
                    ConfigurationManager.getMobileDeviceName(),
                    ConfigurationManager.getMobilePlatformName(),
                    ConfigurationManager.getAppPackage(),
                    ConfigurationManager.getAppActivity());
            driver = MobileDriverFactory.createAndroidDriver();
            wait = new WebDriverWait(driver, 
                    Duration.ofSeconds(ConfigurationManager.getMobileExplicitWait()));
            
            logger.info("Mobile test environment setup completed");
            
            // Wait for app to initialize
            waitFor(3000);
            
            // Handle onboarding if present
            try {
                ru.n1str.pages.mobile.WikipediaOnboardingPage onboardingPage = 
                    new ru.n1str.pages.mobile.WikipediaOnboardingPage(driver, wait);
                onboardingPage.skipOnboardingIfPresent();
                logger.info("Onboarding handling completed");
            } catch (Exception e) {
                logger.info("No onboarding or already skipped");
            }
            
            // Give app time to settle
            waitFor(1000);
            
        } catch (org.openqa.selenium.SessionNotCreatedException e) {
            logger.error("Failed to create Appium session. Possible causes:", e);
            logger.error("1. No Android device/emulator connected");
            logger.error("2. Device/emulator not authorized (check 'adb devices')");
            logger.error("3. App not installed or wrong package/activity");
            logger.error("4. Wrong capabilities configuration");
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception quitEx) {
                    logger.error("Error quitting driver", quitEx);
                }
            }
            throw new SkipException("Failed to create Appium session: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Failed to setup mobile test environment", e);
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception quitEx) {
                    logger.error("Error quitting driver", quitEx);
                }
            }
            throw new SkipException("Failed to initialize mobile driver: " + e.getMessage());
        }
    }
    
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            // Take screenshot on failure
            if (!result.isSuccess() && result.getThrowable() != null) {
                logger.error("Test failed: {}", result.getName());
                ScreenshotHelper.takeScreenshot(driver, result.getName());
            }
            
            logger.info("Closing mobile driver");
            try {
                driver.quit();
            } catch (Exception e) {
                logger.error("Error while closing driver", e);
            }
        }
    }
    
    /**
     * Wait for a specified duration
     * 
     * @param milliseconds duration to wait
     */
    protected void waitFor(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Wait interrupted", e);
        }
    }
}
