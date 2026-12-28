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
 * Topic 23: a date picker drawn as a table: open it, find the day's cell inside the calendar
 * ({@code .//} searches inside an element, {@code //} the whole page), click it, read the field.
 *
 * <p>Dec 2026 (coverage round): new, on jQuery UI's date picker demo.
 */
@BrowserTest
@DisplayName("Date picker")
class DatePickerTest {

    @Test
    @DisplayName("pick the 11th of the shown month")
    void pickADay(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://jqueryui.com/resources/demos/datepicker/default.html", "jqueryui/datepicker-default.html"));
        driver.findElement(By.id("datepicker")).click();

        WebElement calendar = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.className("ui-datepicker-calendar")));
        calendar.findElement(By.xpath(".//td/a[text()='11']")).click();

        assertThat(driver.findElement(By.id("datepicker")).getDomProperty("value")).matches("\\d{2}/11/\\d{4}");
    }
}
