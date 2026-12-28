package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: shadow DOM. Elements inside a shadow root are hidden from normal searches. Get the
 * root with {@code getShadowRoot()} and search inside it with CSS selectors (XPath does not work
 * there).
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/shadowRootPage.html.
 */
@BrowserTest
@DisplayName("Shadow DOM")
class ShadowDomTest {

    @Test
    @DisplayName("click a check box inside a shadow root")
    void insideAShadowRoot(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://www.selenium.dev/selenium/web/shadowRootPage.html", "seleniumdev/shadowRootPage.html"));
        assertThat(driver.findElements(By.cssSelector("custom-checkbox-element input"))).isEmpty();

        SearchContext root = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();
        WebElement checkbox = root.findElement(By.cssSelector("input[type='checkbox']"));
        checkbox.click();
        assertThat(checkbox.isSelected()).isTrue();

        assertThatThrownBy(() -> root.findElement(By.xpath(".//input")))
                .isInstanceOfAny(InvalidArgumentException.class, InvalidSelectorException.class);
    }
}
