package ru.n1str.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for Wikipedia Alpha app search functionality
 */
public class WikipediaSearchPage extends BaseMobilePage {
    
    // Main screen search container (clickable to open search)
    @AndroidFindBy(id = "org.wikipedia.alpha:id/search_container")
    private WebElement searchContainer;
    
    // Search input field (appears after clicking search container)
    @AndroidFindBy(id = "org.wikipedia.alpha:id/search_src_text")
    private WebElement searchInput;
    
    // Search results
    @AndroidFindBy(id = "org.wikipedia.alpha:id/page_list_item_title")
    private List<WebElement> searchResultTitles;
    
    // Search tab in bottom navigation
    @AndroidFindBy(id = "org.wikipedia.alpha:id/nav_tab_search")
    private WebElement searchTabButton;
    
    public WikipediaSearchPage(AndroidDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }
    
    /**
     * Check if search container is displayed on main screen
     */
    public boolean isSearchContainerDisplayed() {
        return isElementDisplayed(searchContainer);
    }
    
    /**
     * Open search by clicking search container
     */
    public void openSearch() {
        logger.info("Opening search");
        dismissPopupsIfPresent(); // Dismiss any popups first
        safeClick(searchContainer);
        waitFor(1000);
        dismissPopupsIfPresent(); // Dismiss popups that might appear after opening
    }
    
    /**
     * Enter search query
     */
    public void enterSearchQuery(String query) {
        logger.info("Entering search query: {}", query);
        safeSendKeys(searchInput, query);
        waitFor(1000); // Wait for results to load
    }
    
    /**
     * Search for a query
     */
    public void searchFor(String query) {
        openSearch();
        enterSearchQuery(query);
    }
    
    /**
     * Get search result titles
     */
    public List<String> getSearchResultTitles() {
        logger.info("Getting search result titles");
        try {
            waitFor(1500); // Wait for results
            return searchResultTitles.stream()
                    .map(WebElement::getText)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.warn("Could not get search results", e);
            return List.of();
        }
    }
    
    /**
     * Get count of search results
     */
    public int getSearchResultsCount() {
        return searchResultTitles.size();
    }
    
    /**
     * Check if search results are displayed
     */
    public boolean areSearchResultsDisplayed() {
        return !searchResultTitles.isEmpty();
    }
    
    /**
     * Click first search result
     */
    public void clickFirstSearchResult() {
        logger.info("Clicking first search result");
        if (!searchResultTitles.isEmpty()) {
            safeClick(searchResultTitles.get(0));
            waitFor(1500); // Wait for article to load
        } else {
            logger.warn("No search results to click");
        }
    }
    
    /**
     * Click search result by title
     */
    public void clickSearchResultByTitle(String title) {
        logger.info("Looking for search result: {}", title);
        for (WebElement result : searchResultTitles) {
            String resultText = result.getText();
            if (resultText.toLowerCase().contains(title.toLowerCase())) {
                logger.info("Found and clicking: {}", resultText);
                safeClick(result);
                waitFor(1500);
                return;
            }
        }
        logger.warn("Search result not found: {}", title);
    }
    
    /**
     * Check if search tab button is displayed
     */
    public boolean isSearchTabButtonDisplayed() {
        return isElementDisplayed(searchTabButton);
    }
    
    /**
     * Click search tab button
     */
    public void clickSearchTabButton() {
        logger.info("Clicking search tab");
        safeClick(searchTabButton);
        waitFor(500);
    }
    
    /**
     * Get text from search input
     */
    public String getSearchInputText() {
        return getTextSafely(searchInput);
    }
    
    /**
     * Clear search input
     */
    public void clearSearchInput() {
        logger.info("Clearing search input");
        try {
            searchInput.clear();
        } catch (Exception e) {
            logger.warn("Could not clear search input", e);
        }
    }
}
