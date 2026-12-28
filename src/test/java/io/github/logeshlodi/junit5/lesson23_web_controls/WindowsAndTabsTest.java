package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: windows and tabs. Every window has a handle: keep the first one, switch to the new
 * one, close it, and switch back. Selenium 4 opens a tab itself with {@code newWindow}.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/windows ("Click Here" opens
 * "New Window").
 */
@BrowserTest
@DisplayName("Windows and tabs")
class WindowsAndTabsTest {

    @Test
    @DisplayName("switch to a tab a link opened, and back")
    void tabOpenedByALink(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/windows", "theinternet/windows.html"));
        String original = driver.getWindowHandle();

        driver.findElement(By.linkText("Click Here")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));
        driver.getWindowHandles().stream().filter(handle -> !handle.equals(original)).findFirst()
                .ifPresent(handle -> driver.switchTo().window(handle));
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleIs("New Window"));
        assertThat(driver.findElement(By.tagName("h3")).getText()).isEqualTo("New Window");

        driver.close();
        driver.switchTo().window(original);
        assertThat(driver.findElement(By.linkText("Click Here")).isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("open a new tab with Selenium 4")
    void newTab(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/windows", "theinternet/windows.html"));
        driver.switchTo().newWindow(WindowType.TAB)
                .get(site.page("https://the-internet.herokuapp.com/tables", "theinternet/tables.html"));
        assertThat(driver.getWindowHandles()).hasSize(2);
        assertThat(driver.findElement(By.tagName("h3")).getText()).startsWith("Data Tables");
    }
}
