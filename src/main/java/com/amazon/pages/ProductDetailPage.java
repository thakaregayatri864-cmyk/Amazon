package com.amazon.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * ProductDetailPage - Page Object for Amazon product detail page (PDP).
 *
 * Covers: product title, price, rating, add to cart, buy now, images.
 */
public class ProductDetailPage extends BasePage {

    // ==================== Locators ====================

    @FindBy(id = "productTitle")
    private WebElement productTitle;

    @FindBy(css = "span.a-price-whole")
    private WebElement productPriceWhole;

    @FindBy(css = "span.a-price-fraction")
    private WebElement productPriceFraction;

    @FindBy(css = "span#acrCustomerReviewText")
    private WebElement reviewCount;

    @FindBy(css = "span.a-icon-alt")
    private WebElement starRating;

    @FindBy(id = "add-to-cart-button")
    private WebElement addToCartButton;

    @FindBy(id = "buy-now-button")
    private WebElement buyNowButton;

    @FindBy(id = "availability")
    private WebElement availabilityText;

    @FindBy(css = "#feature-bullets ul li span.a-list-item")
    private java.util.List<WebElement> bulletFeatures;

    @FindBy(id = "landingImage")
    private WebElement mainProductImage;

    @FindBy(css = "div#imgTagWrapperId img")
    private WebElement productImage;

    @FindBy(id = "sellerProfileTriggerId")
    private WebElement sellerName;

    @FindBy(css = "a#brandByline_feature_div a")
    private WebElement brandName;

    // ==================== Actions ====================

    /**
     * Click Add to Cart button.
     */
    public CartPage addToCart() {
        log.info("Adding product to cart: {}", getProductTitle());
        scrollToElement(addToCartButton);
        click(addToCartButton);
        return new CartPage();
    }

    /**
     * Click Buy Now button.
     */
    public void clickBuyNow() {
        log.info("Clicking Buy Now");
        scrollToElement(buyNowButton);
        click(buyNowButton);
    }

    // ==================== Verifications ====================

    public String getProductTitle() {
        return getText(productTitle).trim();
    }

    public String getProductPrice() {
        try {
            String whole = getText(productPriceWhole);
            String fraction = isDisplayed(productPriceFraction)
                    ? getText(productPriceFraction) : "00";
            return "₹" + whole + "." + fraction;
        } catch (Exception e) {
            return "Price not available";
        }
    }

    public String getStarRating() {
        return isDisplayed(starRating)
                ? getText(starRating).split(" ")[0] : "No rating";
    }

    public String getReviewCount() {
        return isDisplayed(reviewCount) ? getText(reviewCount) : "0";
    }

    public boolean isAddToCartButtonDisplayed() {
        return isDisplayed(addToCartButton);
    }

    public boolean isBuyNowButtonDisplayed() {
        return isDisplayed(buyNowButton);
    }

    public boolean isProductInStock() {
        if (!isElementPresent(By.id("availability"))) return true;
        String avail = getText(availabilityText).toLowerCase();
        return avail.contains("in stock") || avail.contains("available");
    }

    public boolean isProductImageDisplayed() {
        return isDisplayed(mainProductImage);
    }

    public int getBulletFeatureCount() {
        return bulletFeatures.size();
    }

    public boolean isTitleDisplayed() {
        return isDisplayed(productTitle);
    }
}
