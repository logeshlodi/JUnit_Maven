package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: the keyboard. Single keys with {@code sendKeys(Keys.X)}, a key held down with
 * {@code Actions.keyDown/keyUp}, a shortcut with {@code Keys.chord}.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/key_presses (#result names the
 * last key).
 */
@BrowserTest
@DisplayName("Keyboard")
class KeyboardTest {

    private static final String KEY_PRESSES = "https://the-internet.herokuapp.com/key_presses";

    @Test
    @DisplayName("the page names each key pressed")
    void singleKeys(WebDriver driver, PracticeSite site) {
        driver.get(site.page(KEY_PRESSES, "theinternet/key_presses.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement input = driver.findElement(By.id("target"));

        input.sendKeys("a");
        wait.until(ExpectedConditions.textToBe(By.id("result"), "You entered: A"));
        input.sendKeys(Keys.SPACE);
        wait.until(ExpectedConditions.textToBe(By.id("result"), "You entered: SPACE"));
        input.sendKeys(Keys.ESCAPE);
        wait.until(ExpectedConditions.textToBe(By.id("result"), "You entered: ESCAPE"));
    }

    @Test
    @DisplayName("Shift held down, and select all")
    void heldKeysAndShortcuts(WebDriver driver, PracticeSite site) {
        driver.get(site.page(KEY_PRESSES, "theinternet/key_presses.html"));
        WebElement input = driver.findElement(By.id("target"));

        new Actions(driver).click(input).keyDown(Keys.SHIFT).sendKeys("b").keyUp(Keys.SHIFT).sendKeys("c").perform();
        assertThat(input.getDomProperty("value")).isEqualTo("Bc");

        Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
        input.sendKeys(Keys.chord(selectAll, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        assertThat(input.getDomProperty("value")).isEmpty();
    }
}
