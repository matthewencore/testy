package ru.n1str.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for Wikipedia main page
 */
public class WikipediaMainPage extends BaseWebPage {
    
    // Main page elements
    @FindBy(id = "searchInput")
    private WebElement searchInput;
    
    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;
    
    @FindBy(id = "mp-welcome")
    private WebElement welcomeSection;
    
    @FindBy(id = "n-randompage")
    private WebElement randomArticleLink;
    
    @FindBy(css = "#mp-tfa")
    private WebElement featuredArticleSection;
    
    @FindBy(css = ".central-featured a")
    private List<WebElement> featuredLinks;
    
    @FindBy(id = "p-lang-btn")
    private WebElement languageButton;
    
    @FindBy(css = ".interlanguage-link")
    private List<WebElement> languageLinks;
    
    @FindBy(css = "#mp-itn b a")
    private List<WebElement> newsLinks;
    
    @FindBy(id = "footer")
    private WebElement footer;
    
    @FindBy(css = "#p-navigation a")
    private List<WebElement> navigationLinks;
    
    public WikipediaMainPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        PageFactory.initElements(driver, this);
    }
    
    /**
     * Check if search box is visible
     * @return true if search input is visible
     */
    public boolean isSearchBoxVisible() {
        try {
            return searchInput.isDisplayed();
        } catch (Exception e) {
            logger.error("Search box not visible", e);
            return false;
        }
    }
    
    /**
     * Check if the welcome section is displayed
     * 
     * @return true if welcome section is visible
     */
    public boolean isWelcomeSectionVisible() {
        try {
            return waitForVisibility(welcomeSection).isDisplayed();
        } catch (Exception e) {
            logger.error("Welcome section not found", e);
            return false;
        }
    }
    
    /**
     * Perform search by entering query and submitting
     * 
     * @param query search query
     * @return ArticlePage object
     */
    public WikipediaArticlePage searchFor(String query) {
        logger.info("Searching for: {}", query);
        safeSendKeys(searchInput, query);
        searchInput.sendKeys(Keys.ENTER);
        return new WikipediaArticlePage(driver, wait);
    }
    
    /**
     * Type in search without submitting
     * 
     * @param query search query
     */
    public void typeInSearch(String query) {
        logger.info("Typing in search: {}", query);
        safeSendKeys(searchInput, query);
    }
    
    /**
     * Check if search suggestions appear
     * 
     * @return true if suggestions are visible
     */
    public boolean areSearchSuggestionsVisible() {
        try {
            WebElement suggestions = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".cdx-menu, .suggestions, .search-suggestions")));
            return suggestions.isDisplayed();
        } catch (Exception e) {
            logger.warn("Search suggestions not found");
            return false;
        }
    }
    
    /**
     * Click on random article link
     * 
     * @return ArticlePage object
     */
    public WikipediaArticlePage openRandomArticle() {
        logger.info("Opening random article");
        
        try {
            safeClick(randomArticleLink);
        } catch (Exception e) {
            // Fallback: navigate directly
            logger.warn("Random link not clickable, using direct navigation");
            driver.navigate().to("https://en.wikipedia.org/wiki/Special:Random");
        }
        
        return new WikipediaArticlePage(driver, wait);
    }
    
    /**
     * Check if featured article section is displayed
     * 
     * @return true if featured article section is visible
     */
    public boolean isFeaturedArticleSectionVisible() {
        try {
            return waitForVisibility(featuredArticleSection).isDisplayed();
        } catch (Exception e) {
            logger.error("Featured article section not found", e);
            return false;
        }
    }
    
    /**
     * Get the title of the featured article
     * 
     * @return featured article title
     */
    public String getFeaturedArticleTitle() {
        try {
            WebElement titleElement = featuredArticleSection.findElement(By.cssSelector("b a"));
            return titleElement.getText();
        } catch (Exception e) {
            logger.error("Could not get featured article title", e);
            return "";
        }
    }
    
    /**
     * Open the featured article
     * 
     * @return ArticlePage object
     */
    public WikipediaArticlePage openFeaturedArticle() {
        logger.info("Opening featured article");
        WebElement titleLink = featuredArticleSection.findElement(By.cssSelector("b a"));
        safeClick(titleLink);
        return new WikipediaArticlePage(driver, wait);
    }
    
    /**
     * Check if footer is displayed
     * 
     * @return true if footer is visible
     */
    public boolean isFooterVisible() {
        try {
            return footer.isDisplayed();
        } catch (Exception e) {
            logger.error("Footer not found", e);
            return false;
        }
    }
    
    /**
     * Get count of news links
     * 
     * @return number of news links
     */
    public int getNewsLinksCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(newsLinks));
            return newsLinks.size();
        } catch (Exception e) {
            logger.warn("Could not count news links", e);
            return 0;
        }
    }
    
    /**
     * Check if navigation menu is present
     * 
     * @return true if navigation links are visible
     */
    public boolean isNavigationMenuVisible() {
        try {
            return !navigationLinks.isEmpty() && navigationLinks.get(0).isDisplayed();
        } catch (Exception e) {
            logger.error("Navigation menu not found", e);
            return false;
        }
    }
    
    /**
     * Check if search input is enabled and displayed
     * 
     * @return true if search input is ready for interaction
     */
    public boolean isSearchInputReady() {
        try {
            WebElement input = waitForVisibility(searchInput);
            return input.isDisplayed() && input.isEnabled();
        } catch (Exception e) {
            logger.error("Search input not ready", e);
            return false;
        }
    }
}


