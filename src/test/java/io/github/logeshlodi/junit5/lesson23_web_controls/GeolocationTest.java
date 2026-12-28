package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: geolocation. Chrome and Edge take a position through the DevTools protocol
 * ({@link HasCdp}): grant the permission so no prompt blocks the test, then set the position.
 * Firefox gets a small JavaScript stand-in for {@code navigator.geolocation}.
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/geolocation.
 */
@BrowserTest
@DisplayName("Geolocation")
class GeolocationTest {

    @Test
    @DisplayName("the page shows the position we set")
    void fakePosition(WebDriver driver, PracticeSite site) {
        driver.get(site.page("https://the-internet.herokuapp.com/geolocation", "theinternet/geolocation.html"));
        if (driver instanceof HasCdp devTools) {
            devTools.executeCdpCommand("Browser.grantPermissions", Map.of("permissions", List.of("geolocation")));
            devTools.executeCdpCommand("Emulation.setGeolocationOverride",
                    Map.of("latitude", 51.5072, "longitude", -0.1276, "accuracy", 100));
        } else {
            ((JavascriptExecutor) driver).executeScript(
                    "const position = { coords: { latitude: arguments[0], longitude: arguments[1], accuracy: 100 } };"
                            + "navigator.geolocation.getCurrentPosition = function (success) { success(position); };",
                    51.5072, -0.1276);
        }
        driver.findElement(By.xpath("//button[normalize-space()='Where am I?']")).click();
        assertThat(new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("lat-value"))).getText()).isEqualTo("51.5072");
        assertThat(driver.findElement(By.id("long-value")).getText()).isEqualTo("-0.1276");
    }
}
