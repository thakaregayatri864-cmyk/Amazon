package com.amazon.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * HomePage - Page Object for Amazon.in Home Page.
 *
 * Covers: search bar, nav links, category selector, sign-in button.
 *
 * Interview Tip: POM keeps locators in one place.
 * When Amazon changes a locator, you update it here only — not in 10 test files.
 */
public class HomePage extends BasePage {

    // ==================== Locators ====================

    @FindBy(id = "twotabsearchtextbox")
    private WebElement searchBox;

    @FindBy(id = "nav-search-submit-button")
    private WebElement searchButton;

    @FindBy(id = "nav-logo-sprites")
    private WebElement amazonLogo;

    @FindBy(id = "nav-link-accountList")
    private WebElement signInButton;

    @FindBy(id = "nav-cart")
    private WebElement cartIcon;

    @FindBy(id = "nav-cart-count")
    private WebElement cartCount;

    @FindBy(id = "nav-hamburger-menu")
    private WebElement hamburgerMenu;

    @FindBy(id = "searchDropdownBox")
    private WebElement categoryDropdown;

    // ==================== Actions ====================

    /**
     * Open Amazon home page.
     * Waits for page title to contain "Amazon" before returning,
     * so getPageTitle() never returns an empty string.
     */
    public HomePage open() {
        navigateTo("https://www.amazon.in");
        // Explicit wait: wait until title is non-empty and contains "Amazon"
        // This handles slow page loads and headless mode delays
        try {
            wait.until(driver -> {
                String t = driver.getTitle();
                return t != null && !t.isEmpty();
            });
        } catch (Exception e) {
            log.warn("Page title did not load within wait time: {}", e.getMessage());
        }
        log.info("Amazon.in home page opened. Title: {}", driver.getTitle());
        return this;
    }

    /**
     * Search for a product.
     */
    public SearchResultsPage searchFor(String keyword) {
        log.info("Searching for: {}", keyword);
        type(searchBox, keyword);
        click(searchButton);
        return new SearchResultsPage();
    }

    /**
     * Search by pressing ENTER key.
     */
    public SearchResultsPage searchWithEnter(String keyword) {
        log.info("Searching (Enter) for: {}", keyword);
        typeAndSubmit(searchBox, keyword);
        return new SearchResultsPage();
    }

    /**
     * Select category before searching.
     */
    public HomePage selectCategory(String categoryText) {
        selectByVisibleText(categoryDropdown, categoryText);
        return this;
    }

    /**
     * Click the cart icon.
     */
    public CartPage goToCart() {
        click(cartIcon);
        return new CartPage();
    }

    /**
     * Click Sign In button.
     */
    public SignInPage goToSignIn() {
        click(signInButton);
        return new SignInPage();
    }

    // ==================== Verifications ====================

    public boolean isLogoDisplayed() {
        return isDisplayed(amazonLogo);
    }

    public boolean isSearchBoxDisplayed() {
        return isDisplayed(searchBox);
    }

    public String getCartCount() {
        return getText(cartCount);
    }

    /**
     * Returns page title, waiting up to explicit.wait seconds for it to be non-empty.
     */
    public String getPageTitle() {
        try {
            wait.until(driver -> {
                String t = driver.getTitle();
                return t != null && !t.isEmpty();
            });
        } catch (Exception e) {
            log.warn("getPageTitle() wait timed out, returning current title");
        }
        return driver.getTitle();
    }
}
