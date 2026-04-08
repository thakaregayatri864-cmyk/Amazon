package com.amazon.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * SearchResultsPage - Page Object for Amazon search results.
 *
 * Covers: result titles, prices, ratings, filters, sort, pagination.
 */
public class SearchResultsPage extends BasePage {

    // ==================== Locators ====================

    @FindBy(css = "span.a-color-state.a-text-bold")
    private WebElement searchKeywordLabel;

    @FindBy(css = "div.s-result-item[data-component-type='s-search-result']")
    private List<WebElement> searchResultItems;

    @FindBy(css = "h2.a-size-mini a span.a-text-normal")
    private List<WebElement> productTitles;

    @FindBy(css = "span.a-price-whole")
    private List<WebElement> productPrices;

    @FindBy(css = "span.a-icon-alt")
    private List<WebElement> productRatings;

    @FindBy(css = "div.s-no-outline span.a-text-normal")
    private List<WebElement> resultLinks;

    // Sort dropdown
    @FindBy(id = "s-result-sort-select")
    private WebElement sortDropdown;

    // "No results found" message
    @FindBy(css = "span.a-size-medium.a-color-base")
    private WebElement noResultsMessage;

    // Filters
    @FindBy(css = "span.a-expander-prompt")
    private List<WebElement> filterSections;

    // Pagination
    @FindBy(css = "a.s-pagination-next")
    private WebElement nextPageButton;

    @FindBy(css = "span.s-pagination-selected")
    private WebElement currentPageNumber;

    // Result count
    @FindBy(css = "div[data-component-type='s-result-info-bar'] span")
    private WebElement resultCountText;

    // ==================== Actions ====================

    /**
     * Get all result titles as a list of strings.
     */
    public List<String> getAllProductTitles() {
        waitForAllVisible(By.cssSelector("h2 a.a-link-normal"));
        return productTitles.stream()
                .map(WebElement::getText)
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Click the first product result.
     */
    public ProductDetailPage clickFirstResult() {
        log.info("Clicking first search result");
        waitForAllVisible(By.cssSelector("h2 a.a-link-normal"));
        if (!productTitles.isEmpty()) {
            click(productTitles.get(0));
        }
        return new ProductDetailPage();
    }

    /**
     * Click result by index (0-based).
     */
    public ProductDetailPage clickResultAtIndex(int index) {
        log.info("Clicking search result at index: {}", index);
        waitForAllVisible(By.cssSelector("h2 a.a-link-normal"));
        click(productTitles.get(index));
        return new ProductDetailPage();
    }

    /**
     * Sort results using the sort dropdown.
     */
    public SearchResultsPage sortBy(String sortOption) {
        log.info("Sorting by: {}", sortOption);
        selectByVisibleText(sortDropdown, sortOption);
        return this;
    }

    /**
     * Go to next page.
     */
    public SearchResultsPage goToNextPage() {
        log.info("Navigating to next page");
        scrollToElement(nextPageButton);
        click(nextPageButton);
        return this;
    }

    // ==================== Verifications ====================

    public boolean hasResults() {
        return !searchResultItems.isEmpty();
    }

    public int getResultCount() {
        return searchResultItems.size();
    }

    public String getSearchKeywordDisplayed() {
        return getText(searchKeywordLabel).replace("\"", "").trim();
    }

    public boolean isNoResultsMessageDisplayed() {
        return isElementPresent(By.cssSelector("span.a-size-medium.a-color-base"));
    }

    public boolean areResultsDisplayed() {
        return !productTitles.isEmpty();
    }

    public boolean areAllTitlesContaining(String keyword) {
        return getAllProductTitles().stream()
                .allMatch(title -> title.toLowerCase()
                        .contains(keyword.toLowerCase()));
    }

    public String getCurrentPage() {
        return isDisplayed(currentPageNumber) ? getText(currentPageNumber) : "1";
    }

    public boolean isNextPageAvailable() {
        return isElementPresent(By.cssSelector("a.s-pagination-next"));
    }

    public String getResultCountText() {
        return isDisplayed(resultCountText) ? getText(resultCountText) : "";
    }
}
