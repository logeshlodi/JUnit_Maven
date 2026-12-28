package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: mouse actions with {@link Actions}: double click, right click, hover, drag and drop,
 * a hover menu and a right click that opens the site's own menu. Build the steps, then
 * {@code perform()}.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/mouse_interaction.html (the
 * Selenium documentation's mouse page) and the-internet.herokuapp.com/hovers and /context_menu.
 */
@BrowserTest
@DisplayName("Mouse actions")
class MouseActionsTest {

    private static final String MOUSE_PAGE = "https://www.selenium.dev/selenium/web/mouse_interaction.html";

    @Test
    @DisplayName("double click, right click, hover, drag and drop")
    void actions(WebDriver driver, PracticeSite site) {
        driver.get(site.page(MOUSE_PAGE, "seleniumdev/mouse_interaction.html"));
        WebElement clickable = driver.findElement(By.id("clickable"));

        new Actions(driver).doubleClick(clickable).perform();
        assertThat(driver.findElement(By.id("click-status")).getText()).isEqualTo("double-clicked");
        new Actions(driver).contextClick(clickable).perform();
        assertThat(driver.findElement(By.id("click-status")).getText()).isEqualTo("context-clicked");
        new Actions(driver).moveToElement(driver.findElement(By.id("hover"))).perform();
        assertThat(driver.findElement(By.id("move-status")).getText()).isEqualTo("hovered");
        new Actions(driver).dragAndDrop(driver.findElement(By.id("draggable")), driver.findElement(By.id("droppable"))).perform();
        assertThat(driver.findElement(By.id("drop-status")).getText()).isEqualTo("dropped");
    }

    @Test
    @DisplayName("hover shows a hidden caption")
    void hoverMenu(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/hovers", "theinternet/hovers.html"));
        List<WebElement> figures = driver.findElements(By.cssSelector(".figure"));
        WebElement caption = figures.get(1).findElement(By.cssSelector(".figcaption h5"));
        assertThat(caption.isDisplayed()).isFalse();

        new Actions(driver).moveToElement(figures.get(1)).perform();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.visibilityOf(caption));
        assertThat(caption.getText()).isEqualTo("name: user2");
    }

    @Test
    @DisplayName("a right click opens the site's own menu")
    void contextMenu(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/context_menu", "theinternet/context_menu.html"));
        new Actions(driver).contextClick(driver.findElement(By.id("hot-spot"))).perform();
        Alert alert = new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());
        assertThat(alert.getText()).isEqualTo("You selected a context menu");
        alert.accept();
    }
}
