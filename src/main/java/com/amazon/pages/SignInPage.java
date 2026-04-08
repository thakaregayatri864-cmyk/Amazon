package com.amazon.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * SignInPage - Page Object for Amazon Sign In flow.
 */
public class SignInPage extends BasePage {

    @FindBy(id = "ap_email")
    private WebElement emailField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "ap_password")
    private WebElement passwordField;

    @FindBy(id = "signInSubmit")
    private WebElement signInButton;

    @FindBy(id = "auth-error-message-box")
    private WebElement errorMessage;

    @FindBy(css = "h1.a-spacing-small")
    private WebElement signInHeading;

    // ==================== Actions ====================

    public SignInPage enterEmail(String email) {
        log.info("Entering email: {}", email);
        type(emailField, email);
        return this;
    }

    public SignInPage clickContinue() {
        click(continueButton);
        return this;
    }

    public SignInPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    public void clickSignIn() {
        click(signInButton);
    }

    public HomePage signIn(String email, String password) {
        enterEmail(email);
        clickContinue();
        enterPassword(password);
        clickSignIn();
        return new HomePage();
    }

    // ==================== Verifications ====================

    public boolean isSignInHeadingDisplayed() {
        return isDisplayed(signInHeading);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return isErrorMessageDisplayed() ? getText(errorMessage) : "";
    }
}
