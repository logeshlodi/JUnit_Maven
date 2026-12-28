package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: links and images. Find a link by its text; check every link's address with one HTTP
 * request each (a broken link answers 4xx or 5xx; a browser hides the code); find pictures that
 * did not load ({@code naturalWidth} 0).
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/status_codes (links answering
 * 200, 301, 404, 500; the local copy has 200 and 404) and /broken_images.
 */
@BrowserTest
@DisplayName("Links and broken images")
class LinksAndImagesTest {

    private static final String STATUS_CODES = "https://the-internet.herokuapp.com/status_codes";

    @Test
    @DisplayName("find and follow a link by its text")
    void linkText(WebDriver driver, PracticeSite site) {
        driver.get(site.page(STATUS_CODES, "theinternet/status_codes.html"));
        assertThat(driver.findElements(By.partialLinkText("0"))).hasSizeGreaterThanOrEqualTo(2);
        driver.findElement(By.linkText("200")).click();
        assertThat(driver.findElement(By.cssSelector(".example p")).getText()).contains("This page returned a 200 status code.");
    }

    @Test
    @DisplayName("broken links answer with an error code")
    void brokenLinks(WebDriver driver, PracticeSite site) throws IOException, InterruptedException {
        driver.get(site.page(STATUS_CODES, "theinternet/status_codes.html"));
        HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(10)).build();
        List<WebElement> links = driver.findElements(By.cssSelector(".example ul a"));
        assertThat(links).hasSizeGreaterThanOrEqualTo(2);
        for (WebElement link : links) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(link.getDomProperty("href"))).timeout(Duration.ofSeconds(20)).build();
            int status = http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            String text = link.getText();
            assertThat(status >= 400).as("link %s answered %d", text, status).isEqualTo(text.startsWith("4") || text.startsWith("5"));
        }
    }

    @Test
    @DisplayName("two of three images are broken")
    void brokenImages(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/broken_images", "theinternet/broken_images.html"));
        List<WebElement> images = driver.findElements(By.cssSelector(".example img"));
        long broken = images.stream().filter(image -> !(Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0;", image)).count();
        assertThat(images).hasSize(3);
        assertThat(broken).isEqualTo(2);
    }
}
