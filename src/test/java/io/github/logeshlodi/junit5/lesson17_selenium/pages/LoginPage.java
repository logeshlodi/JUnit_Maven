package io.github.logeshlodi.junit5.lesson17_selenium.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for the login page: the-internet.herokuapp.com/login, or its local copy login.html.
 *
 * <p>The test talks to the page in its own words ({@code loginAs}, {@code message}); only this
 * class knows the locators. When the HTML changes, one class changes, not every test.
 * Methods return a page object so calls chain (a fluent API). Locators prefer ids and stable
 * attributes, which survive restyling, over long XPath.
 *
 * <p>Dec 2026: moved from a made-up local page to the live the-internet login page (kept by
 * Sauce Labs), so the lesson runs on a real site. The live form has no {@code data-testid}, so the
 * button is found as the form's submit button, and Logout by its {@code /logout} link. The live
 * site loads a new page after Login and Logout, so both wait for that page before the next step.
 */
public class LoginPage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("#login button[type='submit']");
    private static final By FLASH = By.id("flash");
    private static final By LOGOUT = By.cssSelector("a[href$='/logout']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public LoginPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    public LoginPage loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        driver.findElement(SUBMIT).click();
        return this;
    }

    /** Clicks Logout and waits until the login form is back (on the live site: a new page). */
    public LoginPage logout() {
        wait.until(ExpectedConditions.elementToBeClickable(LOGOUT)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    /**
     * Waits for the message box and returns its text, without the box's close mark (the "×"
     * link the-internet puts at its end).
     */
    public String message() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(FLASH)).getText();
        return text.replace("×", "").strip();
    }

    public boolean isLoggedIn() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT)).isDisplayed();
    }

    private void type(By locator, String text) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(text);
    }
}
