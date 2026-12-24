package com.lodi.junit.t17_selenium.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for dynamic-loading.html, which shows its text about a second after Start.
 *
 * <p>An explicit wait ({@link WebDriverWait}) polls until a condition holds or the time is up.
 * {@code Thread.sleep(2000)} would always cost two seconds and still fail on a slow machine;
 * implicit waits apply to every lookup and hide timing problems. Use explicit waits.
 */
public class DynamicLoadingPage {

    private final WebDriver driver;

    public DynamicLoadingPage(WebDriver driver) {
        this.driver = driver;
    }

    public DynamicLoadingPage open(String url) {
        driver.get(url);
        return this;
    }

    public String startAndWaitForText() {
        driver.findElement(By.id("start")).click();
        return new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")))
                .getText();
    }
}
