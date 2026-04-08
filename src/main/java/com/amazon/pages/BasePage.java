package com.amazon.pages;

import com.amazon.config.ConfigReader;
import com.amazon.utils.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * BasePage - Parent class for all Page Objects.
 *
 * Contains reusable, wait-wrapped WebDriver actions.
 * Every Page Object extends this class.
 *
 * Interview Tip: Explain that BasePage prevents code duplication
 * and centralizes wait strategies across all pages.
 */
public class BasePage {

    protected static final Logger log = LogManager.getLogger(BasePage.class);
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;

    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);  // Initializes @FindBy fields
    }

    // ===================== Navigation =====================

    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    // ===================== Click =====================

    public void click(WebElement element) {
        waitForClickable(element);
        log.debug("Clicking element: {}", element);
        element.click();
    }

    public void clickWithJS(WebElement element) {
        log.debug("JS click on element: {}", element);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // ===================== Input =====================

    public void type(WebElement element, String text) {
        waitForVisible(element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    public void typeAndSubmit(WebElement element, String text) {
        type(element, text);
        element.sendKeys(Keys.ENTER);
    }

    // ===================== Waits =====================

    public WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public boolean waitForUrlContains(String urlFragment) {
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean waitForTitleContains(String title) {
        return wait.until(ExpectedConditions.titleContains(title));
    }

    // ===================== Text & Attribute =====================

    public String getText(WebElement element) {
        waitForVisible(element);
        return element.getText().trim();
    }

    public String getAttribute(WebElement element, String attribute) {
        return element.getAttribute(attribute);
    }

    // ===================== Visibility Checks =====================

    public boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public boolean isElementPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    // ===================== Scroll =====================

    public void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver)
                .executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // ===================== Dropdown =====================

    public void selectByVisibleText(WebElement element, String text) {
        new Select(element).selectByVisibleText(text);
    }

    // ===================== Hover =====================

    public void hoverOver(WebElement element) {
        actions.moveToElement(element).perform();
    }

    // ===================== Alert =====================

    public void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    // ===================== Screenshot =====================

    public byte[] takeScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    // ===================== Utility =====================

    public void waitForSeconds(int seconds) {
        try { Thread.sleep(seconds * 1000L); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
