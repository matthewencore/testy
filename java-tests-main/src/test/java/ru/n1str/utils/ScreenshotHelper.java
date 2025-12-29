package ru.n1str.utils;

import ru.n1str.config.ConfigurationManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for taking and managing screenshots
 */
public class ScreenshotHelper {
    
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotHelper.class);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
    
    /**
     * Takes a screenshot and saves it to the configured folder
     * 
     * @param driver WebDriver instance
     * @param testName name of the test (used in filename)
     * @return path to the saved screenshot file
     */
    public static String takeScreenshot(WebDriver driver, String testName) {
        if (!ConfigurationManager.isScreenshotOnFailure()) {
            return null;
        }
        
        try {
            TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
            File screenshot = screenshotDriver.getScreenshotAs(OutputType.FILE);
            
            String timestamp = dateFormat.format(new Date());
            String fileName = String.format("%s_%s.png", 
                    testName.replaceAll("[^a-zA-Z0-9]", "_"), timestamp);
            
            String folderPath = ConfigurationManager.getScreenshotFolder();
            File folder = new File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            
            File destination = new File(folder, fileName);
            FileUtils.copyFile(screenshot, destination);
            
            logger.info("Screenshot saved: {}", destination.getAbsolutePath());
            return destination.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to take screenshot for test: {}", testName, e);
            return null;
        }
    }
    
    /**
     * Takes a screenshot with a custom file name
     * 
     * @param driver WebDriver instance
     * @param fileName custom file name
     * @return path to the saved screenshot file
     */
    public static String takeScreenshot(WebDriver driver, String fileName, boolean appendTimestamp) {
        if (!ConfigurationManager.isScreenshotOnFailure()) {
            return null;
        }
        
        try {
            TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
            File screenshot = screenshotDriver.getScreenshotAs(OutputType.FILE);
            
            if (appendTimestamp) {
                String timestamp = dateFormat.format(new Date());
                fileName = fileName + "_" + timestamp;
            }
            
            if (!fileName.endsWith(".png")) {
                fileName += ".png";
            }
            
            String folderPath = ConfigurationManager.getScreenshotFolder();
            File folder = new File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            
            File destination = new File(folder, fileName);
            FileUtils.copyFile(screenshot, destination);
            
            logger.info("Screenshot saved: {}", destination.getAbsolutePath());
            return destination.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to take screenshot: {}", fileName, e);
            return null;
        }
    }
}


