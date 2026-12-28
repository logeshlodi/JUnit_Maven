package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: web tables. A static table: count rows, read a column, find a cell from another cell
 * in its row. A paginated table: walk every page with Next, change the page size, search, and
 * sort by a header; after each click wait for the table to change.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/tables and
 * letcode.in/advancedtable (5 rows a page).
 */
@BrowserTest
@DisplayName("Web tables")
class WebTablesTest {

    private static final By ROWS = By.cssSelector("#advancedtable tbody tr");
    private static final By FIRST_NUMBER = By.cssSelector("#advancedtable tbody tr:first-child td:first-child");

    @Test
    @DisplayName("a static table: rows, a column, a cell found from its row")
    void staticTable(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/tables", "theinternet/tables.html"));
        assertThat(driver.findElements(By.cssSelector("#table1 tbody tr"))).hasSize(4);
        List<String> lastNames = driver.findElements(By.cssSelector("#table1 tbody td:nth-child(1)")).stream()
                .map(WebElement::getText).toList();
        assertThat(lastNames).contains("Smith", "Bach", "Doe", "Conway");
        String bachDue = driver.findElement(By.xpath("//table[@id='table1']//td[text()='Bach']/following-sibling::td[3]")).getText();
        assertThat(bachDue).isEqualTo("$51.00");
    }

    @Test
    @DisplayName("a paginated table: every page, page size, search and sort")
    void paginatedTable(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://letcode.in/advancedtable", "letcode/advancedtable.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 5));

        List<Integer> numbers = new ArrayList<>();
        for (int page = 1; page <= 100; page++) {
            numbers.addAll(column(driver, 1).stream().map(number -> Integer.parseInt(number.trim())).toList());
            WebElement next = driver.findElement(By.xpath("//button[normalize-space()='Next']"));
            if (!next.isEnabled()) {
                break;
            }
            String firstBefore = driver.findElement(FIRST_NUMBER).getText();
            clickInView(driver, next);
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(FIRST_NUMBER, firstBefore)));
        }
        assertThat(numbers).hasSizeGreaterThan(10).startsWith(1, 2, 3, 4, 5, 6).doesNotHaveDuplicates().isSorted();

        new Select(driver.findElement(By.xpath("//span[normalize-space()='Show']/following-sibling::select[1]"))).selectByVisibleText("10");
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 10));
        driver.findElement(By.cssSelector("input[type='search']")).sendKeys("Aberdeen");
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 1));
        assertThat(column(driver, 2)).containsExactly("University of Aberdeen");
    }

    @Test
    @DisplayName("a paginated table sorts by the header you click")
    void sortByHeader(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://letcode.in/advancedtable", "letcode/advancedtable.html"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 5));
        List<String> before = column(driver, 2);

        clickInView(driver, driver.findElement(By.xpath("//table[@id='advancedtable']//th[starts-with(normalize-space(),'UNIVERSITY NAME')]")));
        wait.ignoring(StaleElementReferenceException.class).until(browser -> !column(browser, 2).equals(before));
        List<String> after = column(driver, 2);
        List<String> ascending = after.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        assertThat(after).satisfiesAnyOf(
                names -> assertThat(names).isEqualTo(ascending),
                names -> assertThat(names).isEqualTo(ascending.reversed()));
    }

    private static List<String> column(WebDriver driver, int index) {
        return driver.findElements(By.cssSelector("#advancedtable tbody td:nth-child(" + index + ")")).stream()
                .map(WebElement::getText).toList();
    }

    /**
     * Scrolls the element to the middle of the window, then clicks it. The live page can have a bar
     * lying over the bottom of the window; if one still takes the click, the click is sent with
     * JavaScript as a last resort (a user would scroll the bar away).
     */
    private static void clickInView(WebDriver driver, WebElement element) {
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        javascript.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            javascript.executeScript("arguments[0].click();", element);
        }
    }
}
