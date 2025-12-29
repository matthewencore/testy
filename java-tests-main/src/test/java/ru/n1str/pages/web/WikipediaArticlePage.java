package ru.n1str.pages.web;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for Wikipedia article page
 */
public class WikipediaArticlePage extends BaseWebPage {
    
    @FindBy(id = "firstHeading")
    private WebElement articleTitle;
    
    @FindBy(id = "mw-content-text")
    private WebElement articleContent;
    
    @FindBy(css = "#toc, .toc")
    private WebElement tableOfContents;
    
    @FindBy(css = ".mw-editsection")
    private List<WebElement> editSections;
    
    @FindBy(id = "ca-talk")
    private WebElement talkTab;
    
    @FindBy(id = "ca-edit")
    private WebElement editTab;
    
    @FindBy(id = "ca-history")
    private WebElement historyTab;
    
    @FindBy(css = "#mw-content-text p")
    private List<WebElement> paragraphs;
    
    @FindBy(css = ".infobox")
    private WebElement infobox;
    
    @FindBy(css = "#p-lang-btn")
    private WebElement languageSwitcher;
    
    @FindBy(css = ".reference")
    private List<WebElement> references;
    
    @FindBy(id = "footer")
    private WebElement footer;
    
    public WikipediaArticlePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
        PageFactory.initElements(driver, this);
    }
    
    /**
     * Get article title text
     * 
     * @return article title
     */
    public String getArticleTitle() {
        try {
            // Re-find element to avoid stale element reference after navigation
            WebElement titleElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("firstHeading")));
            return titleElement.getText();
        } catch (Exception e) {
            logger.error("Could not get article title", e);
            return "";
        }
    }
    
    /**
     * Check if article title is displayed
     * 
     * @return true if title is visible
     */
    public boolean isArticleTitleDisplayed() {
        try {
            // Re-find element to avoid stale element reference after navigation
            WebElement titleElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstHeading")));
            return titleElement.isDisplayed();
        } catch (Exception e) {
            logger.error("Article title not displayed", e);
            return false;
        }
    }
    
    /**
     * Check if article content is displayed
     * 
     * @return true if content is visible
     */
    public boolean isArticleContentDisplayed() {
        try {
            // Re-find element to avoid stale element reference after navigation
            WebElement contentElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("mw-content-text")));
            return contentElement.isDisplayed();
        } catch (Exception e) {
            logger.error("Article content not displayed", e);
            return false;
        }
    }
    
    /**
     * Check if table of contents is present
     * 
     * @return true if TOC is visible
     */
    public boolean isTableOfContentsPresent() {
        try {
            return tableOfContents.isDisplayed();
        } catch (Exception e) {
            logger.info("Table of contents not present (may be a short article)");
            return false;
        }
    }
    
    /**
     * Check if edit sections are present
     * 
     * @return true if edit sections are visible
     */
    public boolean areEditSectionsPresent() {
        try {
            return !editSections.isEmpty() && editSections.get(0).isDisplayed();
        } catch (Exception e) {
            logger.error("Edit sections not found", e);
            return false;
        }
    }
    
    /**
     * Get count of paragraphs in the article
     * 
     * @return number of paragraphs
     */
    public int getParagraphsCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(paragraphs));
            // Filter out empty paragraphs
            return (int) paragraphs.stream()
                    .filter(p -> p.getText() != null && !p.getText().trim().isEmpty())
                    .count();
        } catch (Exception e) {
            logger.error("Could not count paragraphs", e);
            return 0;
        }
    }
    
    /**
     * Check if infobox is present
     * 
     * @return true if infobox is visible
     */
    public boolean isInfoboxPresent() {
        try {
            return infobox.isDisplayed();
        } catch (Exception e) {
            logger.info("Infobox not present");
            return false;
        }
    }
    
    /**
     * Check if history tab is present
     * 
     * @return true if history tab is visible
     */
    public boolean isHistoryTabPresent() {
        try {
            return historyTab.isDisplayed();
        } catch (Exception e) {
            logger.error("History tab not found", e);
            return false;
        }
    }
    
    /**
     * Check if edit tab is present
     * 
     * @return true if edit tab is visible
     */
    public boolean isEditTabPresent() {
        try {
            return editTab.isDisplayed();
        } catch (Exception e) {
            logger.error("Edit tab not found", e);
            return false;
        }
    }
    
    /**
     * Get references count
     * 
     * @return number of references
     */
    public int getReferencesCount() {
        try {
            return references.size();
        } catch (Exception e) {
            logger.error("Could not count references", e);
            return 0;
        }
    }
    
    /**
     * Check if article URL contains the expected path
     * 
     * @param expectedPath expected URL path
     * @return true if URL contains the path
     */
    public boolean urlContains(String expectedPath) {
        return getCurrentUrl().contains(expectedPath);
    }
    
    /**
     * Verify article title contains expected text
     * 
     * @param expectedText expected text in title
     * @return true if title contains expected text
     */
    public boolean titleContains(String expectedText) {
        String title = getArticleTitle();
        return title.toLowerCase().contains(expectedText.toLowerCase());
    }
    
    /**
     * Check if footer is visible 
     * 
     * @return true if footer is visible
     */
    public boolean isFooterVisible() {
        try {
            return footer.isDisplayed();
        } catch (Exception e) {
            logger.error("Footer not visible", e);
            return false;
        }
    }
}


