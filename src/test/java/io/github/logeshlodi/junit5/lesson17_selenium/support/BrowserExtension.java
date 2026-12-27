package io.github.logeshlodi.junit5.lesson17_selenium.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gives a test a ready {@link WebDriver} and a running {@link PracticeSite}, then cleans up.
 *
 * <ul>
 *   <li>{@link ParameterResolver}: declare {@code WebDriver driver} or {@code PracticeSite site}
 *       as a test parameter and it is filled in. No base class to extend.</li>
 *   <li>{@link AfterTestExecutionCallback}: runs before {@code @AfterEach}, while the browser is
 *       still open, so a failed test gets a screenshot in target/screenshots.</li>
 *   <li>{@link AfterEachCallback}: always quits the browser, even when the test failed.</li>
 *   <li>The site is started once for the whole run and kept in the root store; JUnit closes it
 *       at the end because it is {@code AutoCloseable}.</li>
 * </ul>
 * One browser per test keeps tests isolated, which is what makes parallel runs safe.
 */
public class BrowserExtension implements ParameterResolver, AfterTestExecutionCallback, AfterEachCallback {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserExtension.class);
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(BrowserExtension.class);
    private static final String DRIVER = "driver";

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        Class<?> type = parameter.getParameter().getType();
        return type == WebDriver.class || type == PracticeSite.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        if (parameter.getParameter().getType() == PracticeSite.class) {
            return site(context);
        }
        return context.getStore(NAMESPACE).computeIfAbsent(DRIVER, key -> Browser.startConfigured(), WebDriver.class);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).get(DRIVER, WebDriver.class);
        if (driver != null && context.getExecutionException().isPresent()) {
            saveScreenshot(driver, context);
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).remove(DRIVER, WebDriver.class);
        if (driver != null) {
            driver.quit();
        }
    }

    private static PracticeSite site(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE)
                .computeIfAbsent(PracticeSite.class, key -> PracticeSite.start(), PracticeSite.class);
    }

    private static void saveScreenshot(WebDriver driver, ExtensionContext context) {
        try {
            Path folder = Files.createDirectories(Path.of("target", "screenshots"));
            String name = context.getRequiredTestClass().getSimpleName() + "-"
                    + context.getDisplayName().replaceAll("[^A-Za-z0-9._-]+", "_") + ".png";
            Path shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Path target = folder.resolve(name);
            Files.copy(shot, target, StandardCopyOption.REPLACE_EXISTING);
            LOG.warn("Test failed, screenshot saved to {}", target);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not save a screenshot: {}", e.getMessage());
        }
    }
}
