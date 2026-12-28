package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: drop-downs. A real {@code <select>} is driven with {@link Select} (by visible text,
 * value or index; a multi-select can also deselect). A custom drop-down drawn by JavaScript over
 * a hidden {@code <select>} (jQuery UI, React-Select, Material UI) is clicked like a user would.
 *
 * <p>Dec 2026 (coverage round): new, on www.selenium.dev/selenium/web/formPage.html (several
 * selects and a multi-select) and jQuery UI's selectmenu demo.
 */
@BrowserTest
@DisplayName("Drop-downs")
class DropdownsTest {

    private static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

    @Test
    @DisplayName("a single select, by text, value and index")
    void singleSelect(WebDriver driver, PracticeSite site) {
        driver.get(site.page(FORM_PAGE, "seleniumdev/formPage.html"));
        Select numbers = new Select(driver.findElement(By.name("selectomatic")));

        assertThat(numbers.getOptions()).hasSize(4);
        assertThat(numbers.isMultiple()).isFalse();
        numbers.selectByVisibleText("Four");
        assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("Four");
        numbers.selectByValue("two");
        assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("Two");
        numbers.selectByIndex(0);
        assertThat(numbers.getFirstSelectedOption().getText()).isEqualTo("One");
    }

    @Test
    @DisplayName("a multi-select: choose several, then deselect")
    void multiSelect(WebDriver driver, PracticeSite site) {
        driver.get(site.page(FORM_PAGE, "seleniumdev/formPage.html"));
        Select breakfast = new Select(driver.findElement(By.id("multi")));

        assertThat(breakfast.isMultiple()).isTrue();
        assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Eggs", "Sausages");
        breakfast.deselectAll();
        breakfast.selectByVisibleText("Ham");
        breakfast.selectByValue("onion gravy");
        assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Ham", "Onion gravy");
        breakfast.deselectByVisibleText("Ham");
        assertThat(breakfast.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Onion gravy");
    }

    @Test
    @DisplayName("a custom drop-down: click it open, click the option")
    void customDropdown(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://jqueryui.com/resources/demos/selectmenu/default.html", "jqueryui/selectmenu-default.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement speed = wait.until(ExpectedConditions.elementToBeClickable(By.id("speed-button")));
        assertThat(speed.getText()).isEqualTo("Medium");
        speed.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//ul[@id='speed-menu']//div[normalize-space()='Fast']"))).click();

        assertThat(speed.getText()).isEqualTo("Fast");
        // The hidden <select> follows. getText() of a hidden element is "", so read its value.
        assertThat(driver.findElement(By.id("speed")).getDomProperty("value")).isEqualTo("Fast");
    }
}
