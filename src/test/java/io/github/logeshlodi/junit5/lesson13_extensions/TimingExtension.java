package io.github.logeshlodi.junit5.lesson13_extensions;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A custom extension that logs how long each test took.
 *
 * <p>Extensions replace JUnit 4's runners and rules. They hook into lifecycle points (callbacks),
 * and keep per-test data in the {@link ExtensionContext.Store}, never in fields, because one
 * extension instance can serve many tests at the same time.
 */
public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final Logger LOG = LoggerFactory.getLogger(TimingExtension.class);
    private static final String START = "start";

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        store(context).put(START, System.nanoTime());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = store(context).remove(START, long.class);
        long millis = (System.nanoTime() - start) / 1_000_000;
        LOG.info("{} took {} ms", context.getDisplayName(), millis);
    }

    private ExtensionContext.Store store(ExtensionContext context) {
        return context.getStore(ExtensionContext.Namespace.create(getClass(), context.getRequiredTestMethod()));
    }
}
