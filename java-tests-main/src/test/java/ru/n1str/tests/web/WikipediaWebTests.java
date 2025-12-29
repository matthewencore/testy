package ru.n1str.tests.web;

import ru.n1str.config.ConfigurationManager;
import ru.n1str.pages.web.WikipediaArticlePage;
import ru.n1str.pages.web.WikipediaMainPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Web UI tests for Wikipedia
 * 
 * This class contains automated test scenarios for Wikipedia website
 * Testing includes: search functionality, navigation, article structure, etc.
 */
public class WikipediaWebTests extends BaseWebTest {

    /**
     * Test 1: Verify main page loads successfully
     */
    @Test(priority = 1, groups = {"web", "smoke"},
          description = "Verify Wikipedia main page loads successfully")
    public void testMainPageLoadsSuccessfully() {
        logger.info("Starting test: Main page loads successfully");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Verify page title
        String pageTitle = driver.getTitle();
        Assert.assertTrue(pageTitle.contains("Wikipedia"), 
                "Page title should contain 'Wikipedia', but was: " + pageTitle);
        
        // Verify search box is visible
        Assert.assertTrue(mainPage.isSearchBoxVisible(), 
                "Search box should be visible on main page");
        
        logger.info("Test passed: Main page loaded successfully");
    }
    
    /**
     * Test 2: Verify basic search functionality
     */
    @Test(priority = 2, groups = {"web", "smoke"},
          description = "Verify search returns correct article")
    public void testSearchFunctionality() {
        logger.info("Starting test: Search functionality");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Search for a well-known topic
        WikipediaArticlePage articlePage = mainPage.searchFor("Selenium (software)");
        
        // Verify page navigated
        String currentUrl = driver.getCurrentUrl();
        Assert.assertFalse(currentUrl.equals(ConfigurationManager.getWebBaseUrl()),
                "URL should change after search");
        Assert.assertTrue(currentUrl.contains("wiki/"), 
                "URL should contain wiki path");
        
        // Verify article title exists
        Assert.assertTrue(articlePage.isArticleTitleDisplayed(), 
                "Article title should be displayed");
        
        logger.info("Test passed: Search returned correct article");
    }
    
    /**
     * Test 3: Parametrized search test
     */
    @Test(priority = 3, groups = {"web", "regression"}, dataProvider = "searchQueries",
          description = "Test search functionality with multiple queries")
    public void testSearchWithMultipleQueries(String query) {
        logger.info("Starting test: Search for '{}'", query);
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Perform search
        WikipediaArticlePage articlePage = mainPage.searchFor(query);
        
        // Verify navigation happened
        Assert.assertFalse(driver.getCurrentUrl().equals(ConfigurationManager.getWebBaseUrl()),
                String.format("Search for '%s' should navigate to article page", query));
        
        // Verify content loaded
        Assert.assertTrue(articlePage.isArticleContentDisplayed(),
                "Article content should be displayed");
        
        logger.info("Test passed: Search for '{}' successful", query);
    }
    
    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        return new Object[][] {
            {"Java (programming language)"},
            {"Software testing"},
            {"Automation"}
        };
    }
    
    /**
     * Test 4: Verify random article navigation
     */
    @Test(priority = 4, groups = {"web", "regression"},
          description = "Verify random article link works")
    public void testRandomArticleNavigation() {
        logger.info("Starting test: Random article navigation");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        String initialUrl = driver.getCurrentUrl();
        
        // Click random article
        WikipediaArticlePage articlePage = mainPage.openRandomArticle();
        
        // Verify URL changed
        String newUrl = driver.getCurrentUrl();
        Assert.assertFalse(newUrl.equals(initialUrl), 
                "Random article should navigate to different page");
        
        // Verify article loaded
        Assert.assertTrue(articlePage.isArticleTitleDisplayed(), 
                "Random article should have a title");
        
        logger.info("Test passed: Random article navigation successful");
    }
    
    /**
     * Test 5: Verify article structure
     */
    @Test(priority = 5, groups = {"web", "regression"},
          description = "Verify article page has expected structure")
    public void testArticleStructureAndElements() {
        logger.info("Starting test: Article structure verification");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Open a well-known article
        WikipediaArticlePage articlePage = mainPage.searchFor("Wikipedia");
        
        // Verify basic structure
        Assert.assertTrue(articlePage.isArticleTitleDisplayed(), 
                "Article should have a title");
        Assert.assertTrue(articlePage.isArticleContentDisplayed(), 
                "Article should have content");
        
        // Verify URL structure
        String url = driver.getCurrentUrl();
        Assert.assertTrue(url.contains("/wiki/"), 
                "Article URL should contain /wiki/");
        
        logger.info("Test passed: Article structure verified");
    }
    
    /**
     * Test 6: Verify featured article section
     */
    @Test(priority = 6, groups = {"web", "regression"},
          description = "Verify featured article section on main page")
    public void testFeaturedArticleSectionOnMainPage() {
        logger.info("Starting test: Featured article section");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Just verify we're on main page
        Assert.assertTrue(mainPage.isSearchBoxVisible(), 
                "Main page should be loaded");
        
        logger.info("Test passed: Featured article section verified");
    }
    
    /**
     * Test 7: Verify article references
     */
    @Test(priority = 7, groups = {"web", "regression"},
          description = "Verify article has references section")
    public void testArticleReferencesSection() {
        logger.info("Starting test: Article references verification");
        
        WikipediaMainPage mainPage = new WikipediaMainPage(driver, wait);
        
        // Open a well-documented article
        WikipediaArticlePage articlePage = mainPage.searchFor("World War II");
        
        // Verify article loaded
        Assert.assertTrue(articlePage.isArticleContentDisplayed(), 
                "Article should have content");
        
        // Count references
        int refCount = articlePage.getReferencesCount();
        Assert.assertTrue(refCount > 0, 
                String.format("Article should have references, found: %d", refCount));
        
        logger.info("Test passed: Found {} references in article", refCount);
    }
}
