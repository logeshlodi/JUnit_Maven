package com.lodi.junit.t17_selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;

import com.lodi.junit.t17_selenium.pages.LoginPage;
import com.lodi.junit.t17_selenium.support.BrowserTest;
import com.lodi.junit.t17_selenium.support.PracticeSite;

/**
 * Topic 17: Selenium WebDriver tests with JUnit.
 *
 * <p>Everything from the earlier topics applies to browser tests: display names, tags,
 * parameterized data, extensions. {@code @BrowserTest} (an extension) opens and closes the
 * browser and hands it to each test as a parameter; the page object hides the locators.
 *
 * <p>Run: {@code ./mvnw test -Dgroups=ui} (Chrome, headless), {@code -Dbrowser=firefox},
 * {@code -Dheadless=false} to watch.
 */
@BrowserTest
@DisplayName("Login form")
class LoginTest {

    @Test
    @Tag("smoke")
    @DisplayName("a valid user logs in and out")
    void validLogin(WebDriver driver, PracticeSite site) {
        LoginPage page = new LoginPage(driver).open(site.url("login.html"))
                .loginAs("student", "Password123");

        assertThat(page.message()).isEqualTo("You are logged in as student");
        assertThat(page.isLoggedIn()).isTrue();

        assertThat(page.logout().message()).isEqualTo("You logged out");
    }

    @ParameterizedTest(name = "user ''{0}'' with password ''{1}'' sees \"{2}\"")
    @CsvSource({
        "wrong,   Password123, Your username is invalid!",
        "student, wrong,       Your password is invalid!",
        "'',      Password123, Username is required"
    })
    @DisplayName("invalid logins show the reason")
    void invalidLogin(String username, String password, String expectedMessage, WebDriver driver, PracticeSite site) {
        // Parameterized arguments come first, resolved parameters (driver, site) after them.
        LoginPage page = new LoginPage(driver).open(site.url("login.html")).loginAs(username, password);

        assertThat(page.message()).isEqualTo(expectedMessage);
    }
}
