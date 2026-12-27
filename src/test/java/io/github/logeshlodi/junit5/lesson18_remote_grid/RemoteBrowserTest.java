package io.github.logeshlodi.junit5.lesson18_remote_grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs a browser on a remote Selenium Grid instead of this machine.
 *
 * <p>This was {@code desiredCapabilities.java}, a JUnit 4 test against CrossBrowserTesting's
 * hub. SmartBear has since retired CrossBrowserTesting (its customers moved to BitBar), the
 * hub used plain {@code http://} with the access key inside the URL, and it asked for
 * Chrome 84. What changed and why:
 * <ul>
 *   <li>The hub comes from {@code SELENIUM_REMOTE_URL} (environment variable) or
 *       {@code -Dselenium.remote.url}, so the same test runs on a local Docker Grid, a company
 *       Grid or a cloud provider. No address or key is in the code.</li>
 *   <li>Browser options classes ({@code ChromeOptions}) replace {@code DesiredCapabilities}:
 *       they are type safe and are what Selenium 4 documents.</li>
 *   <li>No pinned browser version or OS: the Grid picks its current one. Cloud vendors take
 *       their extra settings under a prefixed key, such as {@code "bstack:options"} or
 *       {@code "LT:Options"}, exactly as {@code "cbt:options"} was used before.</li>
 *   <li>Without a Grid address the test is <em>skipped</em> by an assumption, not failed, so
 *       {@code ./mvnw verify} stays green on a laptop.</li>
 *   <li>The page is Selenium's own test form instead of whatsmybrowser.org.</li>
 * </ul>
 *
 * <p>Try it: {@code docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-chrome}, then
 * {@code SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dtest=RemoteBrowserTest}.
 */
@Tag("remote")
class RemoteBrowserTest {

    private static final Logger LOG = LoggerFactory.getLogger(RemoteBrowserTest.class);
    private static final String PAGE = "https://www.selenium.dev/selenium/web/web-form.html";

    private RemoteWebDriver driver;

    @BeforeEach
    void startRemoteBrowser() throws Exception {
        String hub = setting("selenium.remote.url", "SELENIUM_REMOTE_URL", "");
        assumeTrue(!hub.isBlank(), "Set SELENIUM_REMOTE_URL to run this test on a Selenium Grid");

        URL hubUrl = URI.create(hub).toURL();
        Capabilities options = optionsFor(setting("browser", "BROWSER", "chrome"));
        LOG.info("Starting {} on {}", options.getBrowserName(), hubUrl.getHost());
        driver = new RemoteWebDriver(hubUrl, options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @Test
    @DisplayName("opens a page in a remote browser and reads its title")
    void readsTitleRemotely() {
        driver.get(PAGE);
        assertEquals("Web form", driver.getTitle());
    }

    @AfterEach
    void quitRemoteBrowser() {
        if (driver != null) {
            // quit() ends the Grid session; without it the slot stays busy until it times out.
            driver.quit();
        }
    }

    static Capabilities optionsFor(String browser) {
        return switch (browser.toLowerCase(java.util.Locale.ROOT)) {
            case "chrome" -> new ChromeOptions();
            case "firefox" -> new FirefoxOptions();
            case "edge" -> new EdgeOptions();
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + browser + "'. Use chrome, firefox or edge.");
        };
    }

    private static String setting(String property, String envVar, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        return (value == null || value.isBlank()) ? fallback : value.strip();
    }
}
