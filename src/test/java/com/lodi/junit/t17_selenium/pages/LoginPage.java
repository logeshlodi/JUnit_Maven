package com.lodi.junit.t17_selenium.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for login.html.
 *
 * <p>The test talks to the page in its own words ({@code loginAs}, {@code message}); only this
 * class knows the locators. When the HTML changes, one class changes, not every test.
 * Methods return a page object so calls chain (a fluent API). Locators prefer ids and
 * {@code data-testid} attributes, which are stable, over long XPath.
 */
public class LoginPage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("[data-testid='login-button']");
    private static final By FLASH = By.id("flash");
    private static final By LOGOUT = By.id("logout");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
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

    public LoginPage logout() {
        driver.findElement(LOGOUT).click();
        return this;
    }

    /** Waits for the message box and returns its text. */
    public String message() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(FLASH)).getText();
    }

    public boolean isLoggedIn() {
        return driver.findElement(LOGOUT).isDisplayed();
    }

    private void type(By locator, String text) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(text);
    }
}
