package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: scrolling, with the mouse wheel ({@code Actions.scrollByAmount}) and with JavaScript,
 * on an "infinite scroll" page that adds content each time you reach the bottom. Wait for the new
 * content.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/infinite_scroll.
 */
@BrowserTest
@DisplayName("Scrolling")
class ScrollTest {

    @Test
    @DisplayName("more content loads when you reach the bottom")
    void infiniteScroll(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/infinite_scroll", "theinternet/infinite_scroll.html"));
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        By blocks = By.cssSelector(".jscroll-added");
        wait.until(browser -> !browser.findElements(blocks).isEmpty());

        int before = driver.findElements(blocks).size();
        wait.until(browser -> {
            javascript.executeScript("window.scrollTo(0, document.body.scrollHeight)");
            return browser.findElements(blocks).size() >= before + 2;
        });
        assertThat(driver.findElements(blocks).size()).isGreaterThanOrEqualTo(before + 2);

        // Back to the top, then the mouse wheel. (Done after loading more, so the page is surely taller
        // than the window.)
        javascript.executeScript("window.scrollTo(0, 0)");
        new Actions(driver).scrollByAmount(0, 300).perform();
        wait.until(browser -> ((Number) javascript.executeScript("return window.scrollY")).longValue() > 0);
    }
}
