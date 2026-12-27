package io.github.logeshlodi.junit5.lesson19_junit4_migration;

import static org.junit.Assume.assumeTrue;

import java.net.URI;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * The original remote test, kept in JUnit 4 style to compare with
 * {@code io.github.logeshlodi.junit5.lesson18_remote_grid.RemoteBrowserTest}.
 *
 * <p>It still shows {@code @Before}/{@code @After} and {@code DesiredCapabilities} with a
 * vendor block (the original sent {@code "cbt:options"} to CrossBrowserTesting, which has been
 * retired). Two fixes from the original: the Grid address comes from
 * {@code SELENIUM_REMOTE_URL} instead of a hub URL with the key inside it, and
 * {@code Assume} skips the test when no Grid is set instead of failing with a
 * {@code NullPointerException} on the missing environment variable.
 */
public class RemoteBrowserJUnit4Test {

    private RemoteWebDriver driver;

    @Before
    public void setUp() throws Exception {
        String hub = System.getenv("SELENIUM_REMOTE_URL");
        assumeTrue("Set SELENIUM_REMOTE_URL to run this test on a Selenium Grid",
                hub != null && !hub.isBlank());

        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setBrowserName("chrome");
        // A cloud provider reads its own settings from a prefixed key, as CBT did with "cbt:options".
        // A plain Selenium Grid ignores extension capabilities it does not know, such as this one.
        caps.setCapability("lodi:options", Map.of("name", "JUnit 4 remote example"));

        driver = new RemoteWebDriver(URI.create(hub).toURL(), caps);
    }

    @Test
    public void readsTitleRemotely() {
        driver.get("https://www.selenium.dev/selenium/web/web-form.html");
        Assert.assertEquals("Web form", driver.getTitle());
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
