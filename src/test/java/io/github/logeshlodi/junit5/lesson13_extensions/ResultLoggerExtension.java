package io.github.logeshlodi.junit5.lesson13_extensions;

import java.util.Optional;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A {@link TestWatcher} hears every result. Real frameworks use this hook to take a screenshot
 * or attach logs when a test fails; topic 17's {@code BrowserExtension} does exactly that.
 */
public class ResultLoggerExtension implements TestWatcher {

    private static final Logger LOG = LoggerFactory.getLogger(ResultLoggerExtension.class);

    @Override
    public void testSuccessful(ExtensionContext context) {
        LOG.info("PASSED  {}", context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        LOG.warn("FAILED  {}: {}", context.getDisplayName(), cause.getMessage());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        LOG.info("SKIPPED {} (assumption)", context.getDisplayName());
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        LOG.info("DISABLED {}: {}", context.getDisplayName(), reason.orElse("no reason"));
    }
}
