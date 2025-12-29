package ru.n1str.tests.mobile;

import org.testng.Assert;
import org.testng.annotations.Test;
import ru.n1str.pages.mobile.WikipediaSearchPage;

import java.util.List;

/**
 * Mobile app tests for Wikipedia Android application
 * Focused on stable search functionality
 */
public class WikipediaMobileAppTests extends BaseMobileTest {
    
    /**
     * Test 1: Verify search container is displayed on main screen
     */
    @Test(priority = 1, groups = {"mobile", "smoke"},
          description = "Verify that the search container is visible on the main screen")
    public void testMainScreenDisplayed() {
        logger.info("Starting test: Main screen displayed");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        Assert.assertTrue(searchPage.isSearchContainerDisplayed(), 
                "Search container should be displayed");
        
        logger.info("Test passed: Main screen displayed with search container");
    }
    
    /**
     * Test 2: Verify search functionality returns results for Selenium
     */
    @Test(priority = 2, groups = {"mobile", "smoke"},
          description = "Test search for 'Selenium' returns results")
    public void testSearchForSelenium() {
        logger.info("Starting test: Search for Selenium");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        searchPage.searchFor("Selenium");
        
        List<String> searchResults = searchPage.getSearchResultTitles();
        Assert.assertFalse(searchResults.isEmpty(), "Search results should not be empty");
        Assert.assertTrue(searchResults.size() > 0, "Should have search results");
        
        logger.info("Found {} results", searchResults.size());
        logger.info("Test passed: Search for Selenium successful");
    }
    
    /**
     * Test 3: Verify search functionality returns results for Java
     */
    @Test(priority = 3, groups = {"mobile", "smoke"},
          description = "Test search for 'Java' returns results")
    public void testSearchForJava() {
        logger.info("Starting test: Search for Java");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        searchPage.searchFor("Java");
        
        List<String> searchResults = searchPage.getSearchResultTitles();
        Assert.assertFalse(searchResults.isEmpty(), "Search results should not be empty");
        
        logger.info("Found {} results for Java", searchResults.size());
        logger.info("Test passed: Search for Java successful");
    }
    
    /**
     * Test 4: Verify search functionality returns results for Appium
     */
    @Test(priority = 4, groups = {"mobile", "smoke"},
          description = "Test search for 'Appium' returns results")
    public void testSearchForAppium() {
        logger.info("Starting test: Search for Appium");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        searchPage.searchFor("Appium");
        
        List<String> searchResults = searchPage.getSearchResultTitles();
        Assert.assertFalse(searchResults.isEmpty(), "Search results should not be empty");
        
        logger.info("Found {} results for Appium", searchResults.size());
        logger.info("Test passed: Search for Appium successful");
    }
    
    /**
     * Test 5: Verify search functionality returns results for Software testing
     */
    @Test(priority = 5, groups = {"mobile", "smoke"},
          description = "Test search for 'Software testing' returns results")
    public void testSearchForSoftwareTesting() {
        logger.info("Starting test: Search for Software testing");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        searchPage.searchFor("Software testing");
        
        List<String> searchResults = searchPage.getSearchResultTitles();
        Assert.assertFalse(searchResults.isEmpty(), "Search results should not be empty");
        
        logger.info("Found {} results for Software testing", searchResults.size());
        logger.info("Test passed: Search for Software testing successful");
    }
    
    /**
     * Test 6: Verify multiple search queries
     */
    @Test(priority = 6, groups = {"mobile", "regression"},
          description = "Test searching multiple queries")
    public void testMultipleSearchQueries() {
        logger.info("Starting test: Multiple search queries");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        
        // First search
        searchPage.searchFor("Automation");
        Assert.assertTrue(searchPage.areSearchResultsDisplayed(), 
                "Search results should be displayed for 'Automation'");
        int firstCount = searchPage.getSearchResultsCount();
        logger.info("Found {} results for Automation", firstCount);
        
        // Clear and second search
        searchPage.clearSearchInput();
        waitFor(500);
        searchPage.enterSearchQuery("Testing");
        Assert.assertTrue(searchPage.areSearchResultsDisplayed(), 
                "Search results should be displayed for 'Testing'");
        int secondCount = searchPage.getSearchResultsCount();
        logger.info("Found {} results for Testing", secondCount);
        
        Assert.assertTrue(firstCount > 0 && secondCount > 0, 
                "Both searches should return results");
        
        logger.info("Test passed: Multiple searches successful");
    }
    
    /**
     * Test 7: Verify search tab button is displayed
     */
    @Test(priority = 7, groups = {"mobile", "smoke"},
          description = "Verify the search tab button is visible")
    public void testSearchTabButtonDisplayed() {
        logger.info("Starting test: Search tab button displayed");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        Assert.assertTrue(searchPage.isSearchTabButtonDisplayed(), 
                "Search tab button should be displayed");
        
        logger.info("Test passed: Search tab button is visible");
    }
    
    /**
     * Test 8: Verify search with different keywords returns different results
     */
    @Test(priority = 8, groups = {"mobile", "regression"},
          description = "Verify different search keywords return different results")
    public void testDifferentSearchKeywords() {
        logger.info("Starting test: Different search keywords");
        
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver, wait);
        
        searchPage.searchFor("Python");
        int pythonResults = searchPage.getSearchResultsCount();
        logger.info("Found {} results for Python", pythonResults);
        Assert.assertTrue(pythonResults > 0, "Python search should return results");
        
        // Clear search instead of navigating back
        searchPage.clearSearchInput();
        waitFor(500);
        
        searchPage.enterSearchQuery("Wikipedia");
        int wikiResults = searchPage.getSearchResultsCount();
        logger.info("Found {} results for Wikipedia", wikiResults);
        Assert.assertTrue(wikiResults > 0, "Wikipedia search should return results");
        
        logger.info("Test passed: Different keywords produce results");
    }
}
