package io.github.logeshlodi.junit5.lesson17_selenium.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for the-internet.herokuapp.com/dynamic_loading/2 (or its local copy
 * dynamic-loading.html): "Hello World!" is added to the page about five seconds after Start.
 *
 * <p>An explicit wait ({@link WebDriverWait}) polls until a condition holds or the time is up.
 * {@code Thread.sleep(2000)} would always cost two seconds and still fail on a slow machine;
 * implicit waits apply to every lookup and hide timing problems. Use explicit waits.
 *
 * <p>Dec 2026: moved from a made-up local page (one second) to the live the-internet page, so
 * the wait covers a real five-second gap. Start is the button inside {@code #start}, and the wait
 * is 15 seconds to leave room for a slow network.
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
        driver.findElement(By.cssSelector("#start button")).click();
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")))
                .getText();
    }
}
