package ru.n1str.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for Wikipedia app onboarding screens
 */
public class WikipediaOnboardingPage extends BaseMobilePage {
    
    @AndroidFindBy(id = "org.wikipedia.alpha:id/fragment_onboarding_skip_button")
    private WebElement skipButton;
    
    @AndroidFindBy(id = "org.wikipedia.alpha:id/fragment_onboarding_forward_button")
    private WebElement nextButton;
    
    @AndroidFindBy(id = "org.wikipedia.alpha:id/fragment_onboarding_done_button")
    private WebElement doneButton;
    
    @AndroidFindBy(id = "org.wikipedia.alpha:id/primaryTextView")
    private WebElement onboardingTitle;
    
    public WikipediaOnboardingPage(AndroidDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }
    
    /**
     * Check if onboarding screen is displayed
     * 
     * @return true if onboarding is visible
     */
    public boolean isOnboardingDisplayed() {
        return isElementDisplayed(skipButton) || isElementDisplayed(nextButton);
    }
    
    /**
     * Skip onboarding if present
     */
    public void skipOnboardingIfPresent() {
        try {
            if (isElementDisplayed(skipButton)) {
                logger.info("Onboarding detected, skipping");
                safeClick(skipButton);
                waitFor(1000);
            }
        } catch (Exception e) {
            logger.info("No onboarding screen detected or already passed");
        }
    }
    
    /**
     * Complete onboarding by clicking through all screens
     */
    public void completeOnboarding() {
        logger.info("Completing onboarding");
        
        try {
            // Click through onboarding screens
            for (int i = 0; i < 3; i++) {
                if (isElementDisplayed(nextButton)) {
                    safeClick(nextButton);
                    waitFor(500);
                }
            }
            
            // Click done on final screen
            if (isElementDisplayed(doneButton)) {
                safeClick(doneButton);
            }
            
        } catch (Exception e) {
            logger.warn("Could not complete onboarding", e);
        }
    }
}


