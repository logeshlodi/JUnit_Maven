package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: a slider ({@code <input type="range">}). A drag lands on a different value for each
 * window width; the keyboard sets exact values (Home, End, one step per arrow key).
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/horizontal_slider.
 */
@BrowserTest
@DisplayName("Slider")
class SliderTest {

    @Test
    @DisplayName("move the slider with the keyboard")
    void keyboard(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/horizontal_slider", "theinternet/horizontal_slider.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement slider = driver.findElement(By.cssSelector("input[type='range']"));
        By value = By.id("range");

        slider.click();
        slider.sendKeys(Keys.HOME);
        wait.until(ExpectedConditions.textToBe(value, "0"));
        slider.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
        wait.until(ExpectedConditions.textToBe(value, "1.5"));
        slider.sendKeys(Keys.END);
        wait.until(ExpectedConditions.textToBe(value, "5"));
        assertThat(slider.getDomProperty("value")).isEqualTo("5");
    }
}
