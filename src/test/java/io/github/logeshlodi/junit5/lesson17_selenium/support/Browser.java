package io.github.logeshlodi.junit5.lesson17_selenium.support;

import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * The browsers the examples support, and how to start each one (a small factory).
 *
 * <p>Choose with {@code -Dbrowser=firefox} or the {@code BROWSER} environment variable.
 * Headless is the default so the tests run on CI servers; watch them with {@code -Dheadless=false}.
 * Selenium Manager finds or downloads the matching driver, so there is no
 * {@code System.setProperty("webdriver.chrome.driver", ...)} and no WebDriverManager.
 */
public enum Browser {
    CHROME {
        @Override
        WebDriver start(boolean headless) {
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1280,900");
            options.setExperimentalOption("prefs", NO_PASSWORD_MANAGER);
            return new ChromeDriver(options);
        }
    },
    FIREFOX {
        @Override
        WebDriver start(boolean headless) {
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            options.addArguments("-width=1280", "-height=900");
            return new FirefoxDriver(options);
        }
    },
    EDGE {
        @Override
        WebDriver start(boolean headless) {
            EdgeOptions options = new EdgeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1280,900");
            options.setExperimentalOption("prefs", NO_PASSWORD_MANAGER);
            return new EdgeDriver(options);
        }
    };

    /**
     * Dec 2026: the login test now runs on the live the-internet.herokuapp.com page, whose demo
     * password is public. After such a login Chrome and Edge open their own "Change your password"
     * dialog, which can take the next click (Logout). The test browser does not save passwords.
     */
    private static final Map<String, Object> NO_PASSWORD_MANAGER = Map.of(
            "credentials_enable_service", false,
            "profile.password_manager_enabled", false,
            "profile.password_manager_leak_detection", false);

    abstract WebDriver start(boolean headless);

    /** Reads {@code browser} and {@code headless}: system property first, then environment variable. */
    public static WebDriver startConfigured() {
        Browser browser = fromName(setting("browser", "BROWSER", "chrome"));
        boolean headless = Boolean.parseBoolean(setting("headless", "HEADLESS", "true"));
        return browser.start(headless);
    }

    public static Browser fromName(String name) {
        try {
            return valueOf(name.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown browser '" + name + "'. Use chrome, firefox or edge.", e);
        }
    }

    static String setting(String property, String envVar, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        return (value == null || value.isBlank()) ? fallback : value.strip();
    }
}
