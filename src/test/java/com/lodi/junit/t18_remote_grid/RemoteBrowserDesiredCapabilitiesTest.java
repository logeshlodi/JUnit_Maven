package com.lodi.junit.t18_remote_grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.SessionId;

/**
 * Topic 18, second approach: one remote browser session shared by the whole class.
 *
 * <p>From Logesh's laptop work: his {@code desiredCapabilities.java} moved from JUnit 4 to
 * JUnit 5 by turning {@code @Before}/{@code @After} into {@code @BeforeAll}/{@code @AfterAll}.
 * Jupiter only allows that on instance methods with {@code @TestInstance(PER_CLASS)}; without it
 * the class fails before any test runs. With it, the class opens <em>one</em> Grid session for
 * all its tests, which saves start-up time on a paid cloud Grid but means tests share the
 * browser.
 *
 * <p>How it differs from the other two versions:
 * <ul>
 *   <li>{@link RemoteBrowserTest}: a new session per test ({@code @BeforeEach}); tests are isolated.</li>
 *   <li>{@code t19_junit4_migration.RemoteBrowserJUnit4Test}: the JUnit 4 original with
 *       {@code DesiredCapabilities}.</li>
 * </ul>
 * Modernized like {@link RemoteBrowserTest}: the Grid address comes from
 * {@code SELENIUM_REMOTE_URL} or {@code -Dselenium.remote.url} (the CrossBrowserTesting hub and
 * its key in the URL are gone, and CrossBrowserTesting is retired); browser options classes
 * replace {@code DesiredCapabilities}; no pinned browser version; the class is skipped, not
 * failed, when no Grid is set.
 */
@Tag("remote")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RemoteBrowserDesiredCapabilitiesTest {

    private static final String PAGE = "https://www.selenium.dev/selenium/web/web-form.html";

    private RemoteWebDriver driver;
    private SessionId firstSession;

    @BeforeAll
    void setUp() throws Exception {
        String hub = setting("selenium.remote.url", "SELENIUM_REMOTE_URL");
        assumeTrue(!hub.isBlank(), "Set SELENIUM_REMOTE_URL to run this test on a Selenium Grid");

        Capabilities options = RemoteBrowserTest.optionsFor(setting("browser", "BROWSER", "chrome"))
                .merge(new MutableCapabilities(Map.of(
                        // Like the old caps.setCapability("name", "CBT Java"): Selenium Grid shows
                        // "se:name" as the session name. Cloud vendors use their own prefixed block,
                        // as the original did with "cbt:options".
                        "se:name", "JUnit 5 shared session")));

        URL hubUrl = URI.create(hub).toURL();
        driver = new RemoteWebDriver(hubUrl, options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        firstSession = driver.getSessionId();
    }

    @Test
    @Order(1)
    @DisplayName("opens a page in the shared remote browser and reads its title")
    void testToDo() {
        driver.get(PAGE);
        assertEquals("Web form", driver.getTitle());
    }

    @Test
    @Order(2)
    @DisplayName("the second test reuses the same Grid session")
    void reusesTheSameSession() {
        assertEquals(firstSession, driver.getSessionId());
        assertEquals("Web form", driver.getTitle(), "the page from the first test is still open");
    }

    @AfterAll
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private static String setting(String property, String envVar) {
        return setting(property, envVar, "");
    }

    private static String setting(String property, String envVar, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        return (value == null || value.isBlank()) ? fallback : value.strip();
    }
}
