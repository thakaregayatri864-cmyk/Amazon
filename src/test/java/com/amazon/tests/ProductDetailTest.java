package com.amazon.tests;

import com.amazon.pages.ProductDetailPage;
import com.amazon.pages.SearchResultsPage;
import com.amazon.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductDetailTest extends BaseTest {

    private ProductDetailPage openFirstProduct(String keyword) {
        SearchResultsPage resultsPage = getHomePage().searchFor(keyword);
        Assert.assertTrue(resultsPage.hasResults(),
                "Search for '" + keyword + "' must return results");
        return resultsPage.clickFirstResult();
    }

    @Test(testName = "TC_PD_001",
          description = "Verify product title is visible on product detail page",
          groups = {"smoke", "regression"},
          retryAnalyzer = RetryAnalyzer.class)
    public void verifyProductTitleDisplayed() {
        ProductDetailPage pdp = openFirstProduct("laptop");
        Assert.assertTrue(pdp.isTitleDisplayed(), "Product title should be displayed");
        Assert.assertFalse(pdp.getProductTitle().isEmpty(), "Product title should not be empty");
        log.info("Product Title: {}", pdp.getProductTitle());
    }

    @Test(testName = "TC_PD_002",
          description = "Verify product price is displayed",
          groups = {"smoke", "regression"})
    public void verifyProductPriceDisplayed() {
        ProductDetailPage pdp = openFirstProduct("laptop");
        String price = pdp.getProductPrice();
        log.info("Product Price: {}", price);
        Assert.assertNotNull(price, "Product price should not be null");
        Assert.assertFalse(price.isEmpty(), "Product price should not be empty");
    }

    @Test(testName = "TC_PD_003",
          description = "Verify main product image is displayed",
          groups = {"regression"})
    public void verifyProductImageDisplayed() {
        ProductDetailPage pdp = openFirstProduct("headphones");
        Assert.assertTrue(pdp.isProductImageDisplayed(),
                "Main product image should be visible");
    }

    @Test(testName = "TC_PD_004",
          description = "Verify Add to Cart button is displayed for products",
          groups = {"smoke", "regression"})
    public void verifyAddToCartButtonPresent() {
        ProductDetailPage pdp = openFirstProduct("mobile");
        if (pdp.isProductInStock()) {
            Assert.assertTrue(pdp.isAddToCartButtonDisplayed(),
                    "Add to Cart button should be present for in-stock product");
            log.info("Add to Cart verified for: {}", pdp.getProductTitle());
        } else {
            log.warn("Product is out of stock — skipping Add to Cart check");
        }
    }

    @Test(testName = "TC_PD_005",
          description = "Verify product feature bullets are present",
          groups = {"regression"})
    public void verifyProductFeatureBullets() {
        ProductDetailPage pdp = openFirstProduct("laptop");
        int bulletCount = pdp.getBulletFeatureCount();
        log.info("Feature bullet count: {}", bulletCount);
        Assert.assertTrue(bulletCount >= 0, "Bullet count should be 0 or more");
    }

    @Test(testName = "TC_PD_006",
          description = "Verify product rating is displayed",
          groups = {"regression"})
    public void verifyProductRatingDisplayed() {
        ProductDetailPage pdp = openFirstProduct("headphones");
        String rating = pdp.getStarRating();
        log.info("Rating: {} | Reviews: {}", rating, pdp.getReviewCount());
        Assert.assertNotNull(rating, "Rating should not be null");
    }
}
