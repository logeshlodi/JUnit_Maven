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
 * Topic 23: text fields, a password field, a text area, disabled and read-only fields, and a
 * submit button. Read what a field holds from its {@code value} property; {@code getText()} is
 * for text between tags.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/web-form.html, the form
 * the Selenium documentation starts with.
 */
@BrowserTest
@DisplayName("Text fields and buttons")
class TextInputsTest {

    private static final String WEB_FORM = "https://www.selenium.dev/selenium/web/web-form.html";

    @Test
    @DisplayName("type into fields, check disabled and read-only ones, and submit")
    void typeAndSubmit(WebDriver driver, PracticeSite site) {
        driver.get(site.page(WEB_FORM, "seleniumdev/web-form.html"));

        WebElement text = driver.findElement(By.name("my-text"));
        text.sendKeys("Selenium");
        text.sendKeys(" with JUnit");          // sendKeys adds to what is there
        assertThat(text.getDomProperty("value")).isEqualTo("Selenium with JUnit");
        text.clear();
        assertThat(text.getDomProperty("value")).isEmpty();

        driver.findElement(By.name("my-password")).sendKeys("Not-a-real-password-1");
        WebElement textArea = driver.findElement(By.name("my-textarea"));
        textArea.sendKeys("first line\nsecond line");
        assertThat(textArea.getDomProperty("value")).isEqualTo("first line\nsecond line");

        assertThat(driver.findElement(By.name("my-disabled")).isEnabled()).isFalse();
        WebElement readOnly = driver.findElement(By.name("my-readonly"));
        assertThat(readOnly.getDomProperty("value")).isEqualTo("Readonly input");
        assertThat(readOnly.getDomAttribute("readonly")).isNotNull();

        driver.findElement(By.cssSelector("button[type='submit']")).click();
        // Submit opens another page: wait for it before reading.
        assertThat(new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("message"))).getText()).isEqualTo("Received!");
        assertThat(driver.findElement(By.tagName("h1")).getText()).isEqualTo("Form submitted");
    }
}
