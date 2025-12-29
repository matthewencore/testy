package ru.n1str.tests.web;

import ru.n1str.config.ConfigurationManager;
import ru.n1str.utils.ScreenshotHelper;
import ru.n1str.utils.WebDriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Base class for all web tests providing common setup and teardown functionality
 */
public abstract class BaseWebTest {
    
    protected static final Logger logger = LoggerFactory.getLogger(BaseWebTest.class);
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logger.info("Setting up web test environment");
        
        driver = WebDriverFactory.createDriver();
        wait = new WebDriverWait(driver, 
                Duration.ofSeconds(ConfigurationManager.getWebExplicitWait()));
        
        String baseUrl = ConfigurationManager.getWebBaseUrl();
        logger.info("Navigating to base URL: {}", baseUrl);
        driver.get(baseUrl);
        
        logger.info("Web test environment setup completed");
    }
    
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            // Take screenshot on failure
            if (!result.isSuccess()) {
                logger.error("Test failed: {}", result.getName());
                ScreenshotHelper.takeScreenshot(driver, result.getName());
            }
            
            logger.info("Closing browser");
            driver.quit();
        }
    }
    
    /**
     * Navigate to the base URL
     */
    protected void navigateToHomePage() {
        String baseUrl = ConfigurationManager.getWebBaseUrl();
        driver.get(baseUrl);
    }
    
    /**
     * Get current page URL
     * 
     * @return current URL
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Get current page title
     * 
     * @return page title
     */
    protected String getPageTitle() {
        return driver.getTitle();
    }
}


