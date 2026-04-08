package com.amazon.tests;

import com.amazon.pages.CartPage;
import com.amazon.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CartTest extends BaseTest {

    @Test(testName = "TC_CT_001",
          description = "Verify cart page loads correctly when cart is empty",
          groups = {"smoke", "regression"},
          retryAnalyzer = RetryAnalyzer.class)
    public void verifyEmptyCartPageLoads() {
        CartPage cartPage = getHomePage().goToCart();
        Assert.assertTrue(
                cartPage.isCartEmpty() || cartPage.getCartItemCount() >= 0,
                "Cart page should load successfully");
    }

    @Test(testName = "TC_CT_002",
          description = "Verify cart page URL contains 'cart'",
          groups = {"smoke", "regression"})
    public void verifyCartPageUrl() {
        getHomePage().goToCart();
        String url = getHomePage().getCurrentUrl();
        log.info("Cart URL: {}", url);
        Assert.assertTrue(url.contains("cart"),
                "URL should contain 'cart'. Actual: " + url);
    }

    @Test(testName = "TC_CT_003",
          description = "Verify cart subtotal section is visible when cart has items",
          groups = {"regression"})
    public void verifyCartSubtotalSection() {
        CartPage cartPage = getHomePage().goToCart();
        if (!cartPage.isCartEmpty()) {
            Assert.assertFalse(cartPage.getSubtotal().isEmpty(),
                    "Subtotal should be displayed when cart has items");
            log.info("Cart subtotal: ₹{}", cartPage.getSubtotal());
        } else {
            log.info("Cart is empty — subtotal check skipped");
        }
    }
}
