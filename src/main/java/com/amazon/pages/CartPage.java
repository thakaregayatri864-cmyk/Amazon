package com.amazon.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import java.util.List;

/**
 * CartPage - Page Object for Amazon Shopping Cart.
 */
public class CartPage extends BasePage {

    @FindBy(css = "span.sc-product-title")
    private List<WebElement> cartItemTitles;

    @FindBy(css = "span.a-price-whole")
    private WebElement cartSubtotalPrice;

    @FindBy(css = "span[data-name='Active Items'] span.a-size-medium.sc-price")
    private WebElement cartTotal;

    @FindBy(css = "input[value='Delete']")
    private List<WebElement> deleteButtons;

    @FindBy(css = "span.sc-subtotal-amount-activecart span.a-price-whole")
    private WebElement subtotalAmount;

    @FindBy(id = "sc-buy-box-ptc-button")
    private WebElement proceedToCheckoutButton;

    @FindBy(css = "div.sc-list-item")
    private List<WebElement> cartItems;

    // ==================== Actions ====================

    public void removeItemAtIndex(int index) {
        log.info("Removing cart item at index: {}", index);
        if (index < deleteButtons.size()) {
            clickWithJS(deleteButtons.get(index));
        }
    }

    public void removeAllItems() {
        log.info("Removing all cart items");
        while (!deleteButtons.isEmpty()) {
            clickWithJS(deleteButtons.get(0));
            waitForSeconds(1);
        }
    }

    // ==================== Verifications ====================

    public int getCartItemCount() {
        return cartItems.size();
    }

    public boolean isCartEmpty() {
        return isElementPresent(By.cssSelector("div.sc-your-amazon-cart-is-empty"));
    }

    public boolean isProceedToCheckoutDisplayed() {
        return isDisplayed(proceedToCheckoutButton);
    }

    public String getSubtotal() {
        return isDisplayed(subtotalAmount) ? getText(subtotalAmount) : "0";
    }

    public List<String> getCartItemTitles() {
        return cartItemTitles.stream()
                .map(WebElement::getText)
                .collect(java.util.stream.Collectors.toList());
    }
}
