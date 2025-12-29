package ru.n1str.pages.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base Page Object class providing common functionality for all web pages
 */
public abstract class BaseWebPage {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    public BaseWebPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }
    
    /**
     * Wait for element to be visible
     * 
     * @param element WebElement to wait for
     * @return the visible element
     */
    protected WebElement waitForVisibility(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }
    
    /**
     * Wait for element to be clickable
     * 
     * @param element WebElement to wait for
     * @return the clickable element
     */
    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }
    
    /**
     * Safe click on element with wait
     * 
     * @param element element to click
     */
    protected void safeClick(WebElement element) {
        waitForClickable(element).click();
    }
    
    /**
     * Safe send keys with wait and clear
     * 
     * @param element input element
     * @param text text to send
     */
    protected void safeSendKeys(WebElement element, String text) {
        WebElement visibleElement = waitForVisibility(element);
        visibleElement.clear();
        visibleElement.sendKeys(text);
    }
    
    /**
     * Get current page URL
     * 
     * @return current URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Get page title
     * 
     * @return page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
}


