package io.github.logeshlodi.junit5.lesson23_web_controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 23: HTTP basic authentication, cookies and the browser's storage.
 * <ul>
 *   <li>The browser's own login pop-up is not part of the page; put the login in the address
 *       ({@code https://user:password@host/...}) and the browser sends it when the site asks.</li>
 *   <li>Cookies through {@code driver.manage()}; local and session storage through JavaScript.
 *       Both belong to the open site, so open one of its pages first.</li>
 * </ul>
 *
 * <p>Dec 2026 (coverage round): new, on the-internet.herokuapp.com/basic_auth (demo login
 * admin / admin, printed by the site) and its home page.
 */
@BrowserTest
@DisplayName("Basic auth, cookies and storage")
class BasicAuthAndCookiesTest {

    private static final String HOME = "https://the-internet.herokuapp.com/";

    @Test
    @DisplayName("log in through the address")
    void basicAuth(WebDriver driver, PracticeSite site) {
        String address = site.page("https://the-internet.herokuapp.com/basic_auth", "theinternet/basic_auth.html");
        driver.get(address.replaceFirst("://", "://admin:admin@"));
        assertThat(driver.findElement(By.cssSelector(".example p")).getText())
                .startsWith("Congratulations! You must have the proper credentials.");
    }

    @Test
    @DisplayName("add, read and delete cookies")
    void cookies(WebDriver driver, PracticeSite site) {
        driver.get(site.page(HOME, "index.html"));
        driver.manage().addCookie(new Cookie("lesson", "cookies"));
        driver.navigate().refresh();
        assertThat(driver.manage().getCookieNamed("lesson").getValue()).isEqualTo("cookies");

        driver.manage().deleteCookieNamed("lesson");
        assertThat(driver.manage().getCookieNamed("lesson")).isNull();
        driver.manage().deleteAllCookies();
        assertThat(driver.manage().getCookies()).isEmpty();
    }

    @Test
    @DisplayName("local and session storage survive a reload")
    void storage(WebDriver driver, PracticeSite site) {
        driver.get(site.page(HOME, "index.html"));
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        javascript.executeScript("localStorage.setItem('theme', 'dark'); sessionStorage.setItem('step', '2');");
        driver.navigate().refresh();
        assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isEqualTo("dark");
        assertThat(javascript.executeScript("return sessionStorage.getItem('step');")).isEqualTo("2");
        javascript.executeScript("localStorage.clear(); sessionStorage.clear();");
        assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isNull();
    }
}
