package ru.n1str.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Base Page Object class for mobile pages providing common functionality
 */
public abstract class BaseMobilePage {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected AndroidDriver driver;
    protected WebDriverWait wait;
    
    public BaseMobilePage(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }
    
    /**
     * Wait for element to be visible
     */
    protected WebElement waitForVisibility(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }
    
    /**
     * Wait for element to be clickable
     */
    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }
    
    /**
     * Safe click with wait
     */
    protected void safeClick(WebElement element) {
        try {
            waitForClickable(element).click();
        } catch (Exception e) {
            logger.error("Click failed, attempting direct click", e);
            element.click();
        }
    }
    
    /**
     * Safe send keys with wait and clear
     */
    protected void safeSendKeys(WebElement element, String text) {
        WebElement visibleElement = waitForVisibility(element);
        visibleElement.clear();
        visibleElement.sendKeys(text);
    }
    
    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get text from element safely
     */
    protected String getTextSafely(WebElement element) {
        try {
            return waitForVisibility(element).getText();
        } catch (Exception e) {
            logger.error("Could not get text from element", e);
            return "";
        }
    }
    
    /**
     * Wait for a specified duration
     */
    protected void waitFor(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Wait interrupted", e);
        }
    }
    
    /**
     * Try to dismiss any popups that might appear
     * (like "Wikipedia games", "Customize your toolbar", etc.)
     */
    protected void dismissPopupsIfPresent() {
        try {
            // Try to find and click close button (×)
            org.openqa.selenium.WebElement closeButton = driver.findElement(
                org.openqa.selenium.By.xpath("//*[@content-desc='Close']"));
            if (closeButton.isDisplayed()) {
                logger.info("Found popup close button, dismissing");
                closeButton.click();
                waitFor(500);
            }
        } catch (Exception e) {
            // No popup to dismiss, that's fine
            logger.debug("No popup to dismiss");
        }
    }
}
