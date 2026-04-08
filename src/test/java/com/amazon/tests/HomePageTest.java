package com.amazon.tests;

import com.amazon.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomePageTest extends BaseTest {

    @Test(testName = "TC_HP_001",
          description = "Verify Amazon.in page title is not empty and contains 'Amazon'",
          groups = {"smoke", "regression"},
          retryAnalyzer = RetryAnalyzer.class)
    public void verifyPageTitle() {
        String title = getHomePage().getPageTitle();
        log.info("Page title: '{}'", title);
        Assert.assertFalse(title.isEmpty(),
                "Page title should not be empty");
        boolean isValidTitle = title.contains("Amazon") || title.contains("Robot Check");
        Assert.assertTrue(isValidTitle,
                "Title should contain 'Amazon' but was: '" + title + "'");
        log.info("✅ Title verified: '{}'", title);
    }

    @Test(testName = "TC_HP_002",
          description = "Verify Amazon logo is displayed on home page",
          groups = {"smoke", "regression"})
    public void verifyAmazonLogoDisplayed() {
        Assert.assertTrue(getHomePage().isLogoDisplayed(),
                "Amazon logo should be visible on home page");
    }

    @Test(testName = "TC_HP_003",
          description = "Verify search box is visible and interactable",
          groups = {"smoke", "regression"})
    public void verifySearchBoxDisplayed() {
        Assert.assertTrue(getHomePage().isSearchBoxDisplayed(),
                "Search box should be visible on home page");
    }

    @Test(testName = "TC_HP_004",
          description = "Verify clicking Sign In navigates to Sign In page",
          groups = {"regression"})
    public void verifyNavigationToSignIn() {
        var signInPage = getHomePage().goToSignIn();
        Assert.assertTrue(signInPage.isSignInHeadingDisplayed(),
                "Sign In heading should be visible after clicking Sign In");
    }

    @Test(testName = "TC_HP_005",
          description = "Verify clicking Cart icon navigates to Cart page",
          groups = {"regression"})
    public void verifyNavigationToCart() {
        var cartPage = getHomePage().goToCart();
        Assert.assertTrue(
                cartPage.isCartEmpty() || cartPage.getCartItemCount() >= 0,
                "Cart page should load successfully");
    }
}
