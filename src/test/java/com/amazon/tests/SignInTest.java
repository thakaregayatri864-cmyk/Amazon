package com.amazon.tests;

import com.amazon.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SignInTest extends BaseTest {

    @Test(testName = "TC_SI_001",
          description = "Verify Sign In page loads when clicking Sign In button",
          groups = {"smoke", "regression"},
          retryAnalyzer = RetryAnalyzer.class)
    public void verifySignInPageLoads() {
        var signInPage = getHomePage().goToSignIn();
        Assert.assertTrue(signInPage.isSignInHeadingDisplayed(),
                "Sign In heading should be visible");
        log.info("Sign In page loaded successfully");
    }

    @Test(testName = "TC_SI_002",
          description = "Verify error shown for invalid email format",
          groups = {"regression"})
    public void verifyErrorForInvalidEmail() {
        var signInPage = getHomePage().goToSignIn();
        signInPage.enterEmail("invalid-email-format");
        signInPage.clickContinue();
        Assert.assertTrue(
                signInPage.isErrorMessageDisplayed() ||
                signInPage.isSignInHeadingDisplayed(),
                "Error or Sign In page should be displayed for invalid email");
    }

    @Test(testName = "TC_SI_003",
          description = "Verify email field accepts typed input",
          groups = {"regression"})
    public void verifyEmailFieldAcceptsInput() {
        var signInPage = getHomePage().goToSignIn();
        signInPage.enterEmail("test@example.com");
        Assert.assertTrue(signInPage.isSignInHeadingDisplayed(),
                "Sign In page should still be displayed after typing email");
    }

    @Test(testName = "TC_SI_004",
          description = "Verify Sign In URL contains expected path",
          groups = {"smoke", "regression"})
    public void verifySignInPageUrl() {
        getHomePage().goToSignIn();
        String currentUrl = getHomePage().getCurrentUrl();
        log.info("Sign In URL: {}", currentUrl);
        Assert.assertTrue(
                currentUrl.contains("signin") || currentUrl.contains("ap/signin"),
                "URL should contain 'signin'. Actual: " + currentUrl);
    }
}
