package io.github.logeshlodi.junit5.lesson17_selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.junit5.lesson17_selenium.pages.DynamicLoadingPage;
import io.github.logeshlodi.junit5.lesson17_selenium.support.BrowserTest;
import io.github.logeshlodi.junit5.lesson17_selenium.support.PracticeSite;

/**
 * Topic 17b: waiting for content that appears later, with an explicit wait in the page object.
 *
 * <p>Dec 2026: opens the live the-internet.herokuapp.com/dynamic_loading/2 page by default
 * (the text appears five seconds after Start) instead of only a local page;
 * {@code -Dpractice.site=local} opens the local copy, which behaves the same.
 */
@BrowserTest
class DynamicLoadingTest {

    @Test
    void textAppearsAfterLoading(WebDriver driver, PracticeSite site) {
        String text = new DynamicLoadingPage(driver).open(site.url("dynamic-loading.html")).startAndWaitForText();

        assertThat(text).isEqualTo("Hello World!");
    }
}
