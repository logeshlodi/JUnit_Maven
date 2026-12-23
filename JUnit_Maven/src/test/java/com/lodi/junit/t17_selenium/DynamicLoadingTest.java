package com.lodi.junit.t17_selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import com.lodi.junit.t17_selenium.pages.DynamicLoadingPage;
import com.lodi.junit.t17_selenium.support.BrowserTest;
import com.lodi.junit.t17_selenium.support.PracticeSite;

/** Topic 17b: waiting for content that appears later, with an explicit wait in the page object. */
@BrowserTest
class DynamicLoadingTest {

    @Test
    void textAppearsAfterLoading(WebDriver driver, PracticeSite site) {
        String text = new DynamicLoadingPage(driver).open(site.url("dynamic-loading.html")).startAndWaitForText();

        assertThat(text).isEqualTo("Hello World!");
    }
}
