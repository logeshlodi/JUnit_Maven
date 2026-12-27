package io.github.logeshlodi.junit5.lesson17_selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.junit5.lesson17_selenium.pages.LoginPage;
import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 17: Selenium WebDriver tests with JUnit.
 *
 * <p>Everything from the earlier topics applies to browser tests: display names, tags,
 * parameterized data, extensions. {@code @BrowserTest} (an extension) opens and closes the
 * browser and hands it to each test as a parameter; the page object hides the locators.
 *
 * <p>Run: {@code ./mvnw test -Dgroups=ui} (Chrome, headless), {@code -Dbrowser=firefox},
 * {@code -Dheadless=false} to watch, {@code -Dpractice.site=local} for the offline copy.
 *
 * <p>Dec 2026: the tests opened only a made-up local login page (user {@code student}), so they
 * never showed that the lesson works on a real site. They now open the live
 * the-internet.herokuapp.com login page by default, with the demo login that page prints for
 * everyone ({@code tomsmith} / {@code SuperSecretPassword!}) and its own messages. An empty user
 * name gets the same message as a wrong one there. The local copy follows the live page.
 */
@BrowserTest
@DisplayName("Login form")
class LoginTest {

    @Test
    @Tag("smoke")
    @DisplayName("a valid user logs in and out")
    void validLogin(WebDriver driver, PracticeSite site) {
        LoginPage page = new LoginPage(driver).open(site.url("login.html"))
                .loginAs("tomsmith", "SuperSecretPassword!");

        assertThat(page.message()).isEqualTo("You logged into a secure area!");
        assertThat(page.isLoggedIn()).isTrue();

        assertThat(page.logout().message()).isEqualTo("You logged out of the secure area!");
    }

    @ParameterizedTest(name = "user ''{0}'' with password ''{1}'' sees \"{2}\"")
    @CsvSource({
        "wrong,    SuperSecretPassword!, Your username is invalid!",
        "tomsmith, wrong,                Your password is invalid!",
        "'',       SuperSecretPassword!, Your username is invalid!"
    })
    @DisplayName("invalid logins show the reason")
    void invalidLogin(String username, String password, String expectedMessage, WebDriver driver, PracticeSite site) {
        // Parameterized arguments come first, resolved parameters (driver, site) after them.
        LoginPage page = new LoginPage(driver).open(site.url("login.html")).loginAs(username, password);

        assertThat(page.message()).isEqualTo(expectedMessage);
    }
}
