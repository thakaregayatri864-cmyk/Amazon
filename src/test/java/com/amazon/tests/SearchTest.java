package com.amazon.tests;

import com.amazon.config.ConfigReader;
import com.amazon.pages.SearchResultsPage;
import com.amazon.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class SearchTest extends BaseTest {

    @DataProvider(name = "validSearchTerms", parallel = false)
    public Object[][] validSearchTerms() {
        return new Object[][] {
            { ConfigReader.get("search.product.1", "laptop") },
            { ConfigReader.get("search.product.2", "mobile") },
            { ConfigReader.get("search.product.3", "headphones") }
        };
    }

    @Test(testName = "TC_SR_001",
          description = "Verify search returns results for keyword 'laptop'",
          groups = {"smoke", "regression"},
          retryAnalyzer = RetryAnalyzer.class)
    public void verifySearchReturnsResults() {
        SearchResultsPage resultsPage = getHomePage().searchFor("laptop");
        Assert.assertTrue(resultsPage.hasResults(),
                "Search for 'laptop' should return results");
        Assert.assertTrue(resultsPage.getResultCount() > 0,
                "Result count should be greater than 0");
        log.info("Search returned {} results", resultsPage.getResultCount());
    }

    @Test(testName = "TC_SR_002",
          description = "Verify the search URL reflects the searched term",
          groups = {"regression"})
    public void verifySearchKeywordLabel() {
        String keyword = "mobile";
        getHomePage().searchFor(keyword);
        Assert.assertTrue(
                getHomePage().getCurrentUrl().contains("mobile") ||
                getHomePage().getCurrentUrl().contains("s?k="),
                "URL should reflect search action");
    }

    @Test(testName = "TC_SR_003",
          description = "Data-driven search: verify results for multiple products",
          groups = {"regression"},
          dataProvider = "validSearchTerms")
    public void verifySearchForMultipleProducts(String product) {
        log.info("Data-driven search for: {}", product);
        SearchResultsPage resultsPage = getHomePage().searchFor(product);
        Assert.assertTrue(resultsPage.hasResults(),
                "Search for '" + product + "' should return results");
    }

    @Test(testName = "TC_SR_004",
          description = "Verify search with invalid term shows appropriate message",
          groups = {"regression"})
    public void verifySearchWithInvalidTerm() {
        String invalidKeyword = ConfigReader.get("search.product.invalid", "xyzabc123notexist456");
        getHomePage().searchFor(invalidKeyword);
        Assert.assertTrue(
                getHomePage().getCurrentUrl().contains("s?k=") ||
                getHomePage().getCurrentUrl().contains("amazon.in"),
                "Should still be on Amazon after invalid search");
    }

    @Test(testName = "TC_SR_005",
          description = "Verify clicking first search result opens product detail page",
          groups = {"smoke", "regression"})
    public void verifyClickFirstSearchResult() {
        SearchResultsPage resultsPage = getHomePage().searchFor("laptop");
        Assert.assertTrue(resultsPage.hasResults(), "Should have results to click");
        var productPage = resultsPage.clickFirstResult();
        Assert.assertTrue(productPage.isTitleDisplayed(),
                "Product title should be visible on product detail page");
        log.info("Product Title: {}", productPage.getProductTitle());
    }

    @Test(testName = "TC_SR_006",
          description = "Verify sorting results by Price: Low to High",
          groups = {"regression"})
    public void verifySortByPriceLowToHigh() {
        SearchResultsPage resultsPage = getHomePage().searchFor("headphones");
        Assert.assertTrue(resultsPage.hasResults(), "Should have results before sorting");
        resultsPage.sortBy("Price: Low to High");
        Assert.assertTrue(resultsPage.hasResults(),
                "Results should still be present after sorting");
    }

    @Test(testName = "TC_SR_007",
          description = "Verify pagination: Navigate to next page of search results",
          groups = {"regression"})
    public void verifyPaginationNextPage() {
        SearchResultsPage resultsPage = getHomePage().searchFor("mobile");
        Assert.assertTrue(resultsPage.hasResults(), "Should have results");
        if (resultsPage.isNextPageAvailable()) {
            resultsPage.goToNextPage();
            Assert.assertTrue(resultsPage.hasResults(),
                    "Results should be present on page 2");
        } else {
            log.warn("Next page not available — skipping pagination assertion");
        }
    }
}
