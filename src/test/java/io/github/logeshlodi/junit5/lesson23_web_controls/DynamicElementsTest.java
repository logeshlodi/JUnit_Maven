package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: elements that disappear, come back or become enabled, each after a few seconds.
 * Explicit waits for invisibility, visibility, clickability and text. Waiting for new content is
 * in topic 17 ({@code DynamicLoadingTest}).
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/dynamic_controls.
 */
@BrowserTest
@DisplayName("Elements that come and go")
class DynamicElementsTest {

    private static final String PAGE = "https://the-internet.herokuapp.com/dynamic_controls";

    @Test
    @DisplayName("a check box disappears and comes back")
    void disappearAndReturn(WebDriver driver, PracticeSite site) {
        driver.get(site.page(PAGE, "theinternet/dynamic_controls.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        By checkbox = By.id("checkbox");
        By button = By.cssSelector("#checkbox-example button");

        driver.findElement(button).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(checkbox));
        wait.until(ExpectedConditions.textToBe(By.id("message"), "It's gone!"));
        wait.until(ExpectedConditions.textToBe(button, "Add"));
        driver.findElement(button).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(checkbox));
        wait.until(ExpectedConditions.textToBe(By.id("message"), "It's back!"));
    }

    @Test
    @DisplayName("a field becomes enabled")
    void becomesEnabled(WebDriver driver, PracticeSite site) {
        driver.get(site.page(PAGE, "theinternet/dynamic_controls.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement field = driver.findElement(By.cssSelector("#input-example input"));
        assertThat(field.isEnabled()).isFalse();

        driver.findElement(By.cssSelector("#input-example button")).click();
        wait.until(ExpectedConditions.elementToBeClickable(field)).sendKeys("now I can type");
        assertThat(field.getDomProperty("value")).isEqualTo("now I can type");
    }
}
