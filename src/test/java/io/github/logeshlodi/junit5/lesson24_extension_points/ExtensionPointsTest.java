package io.github.logeshlodi.junit5.lesson24_extension_points;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestInstancePostProcessor;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * Topic 24: extension points beyond topic 13, each one a small class below.
 * <ul>
 *   <li>{@link ClassLog}: {@code BeforeAllCallback} / {@code AfterAllCallback}, once per class.</li>
 *   <li>{@link InjectSettings}: {@code TestInstancePostProcessor} fills a field of every new test
 *       instance (a framework would inject a page object or a configured client this way).</li>
 *   <li>{@link CallCounter}: {@code InvocationInterceptor} wraps each call of a test method (time
 *       it, run it on another thread, or retry it).</li>
 *   <li>{@link IgnoreKnownFlakyError}: {@code TestExecutionExceptionHandler} decides what a thrown
 *       exception means; this one swallows one known, harmless error and rethrows everything else.</li>
 *   <li>{@code @Isolated}: no other test runs at the same time as this class, even when parallel
 *       execution is on (topic 14); use it for tests that change global state.</li>
 * </ul>
 *
 * <p>Dec 2026 (coverage round): new.
 */
@Isolated
@ExtendWith({ ExtensionPointsTest.ClassLog.class, ExtensionPointsTest.InjectSettings.class,
        ExtensionPointsTest.CallCounter.class, ExtensionPointsTest.IgnoreKnownFlakyError.class })
@DisplayName("More extension points")
class ExtensionPointsTest {

    static final List<String> EVENTS = new ArrayList<>();

    /** Filled by {@link InjectSettings} before any test method runs. */
    String baseUrl;

    @Test
    @DisplayName("a TestInstancePostProcessor filled the field")
    void fieldWasInjected() {
        assertThat(baseUrl).isEqualTo("https://the-internet.herokuapp.com");
    }

    @Test
    @DisplayName("BeforeAllCallback ran before the tests; the interceptor saw this call")
    void callbacksAndInterceptorRan() {
        assertThat(EVENTS).first().isEqualTo("before all ExtensionPointsTest");
        assertThat(EVENTS).contains("calling callbacksAndInterceptorRan");
    }

    @Test
    @DisplayName("a known harmless error is handled by the exception handler")
    void knownErrorIsHandled() {
        throw new IllegalStateException("known flaky: cache warming");
    }

    public static class ClassLog implements BeforeAllCallback, AfterAllCallback {
        @Override
        public void beforeAll(ExtensionContext context) {
            EVENTS.add("before all " + context.getRequiredTestClass().getSimpleName());
        }

        @Override
        public void afterAll(ExtensionContext context) {
            EVENTS.add("after all " + context.getRequiredTestClass().getSimpleName());
        }
    }

    public static class InjectSettings implements TestInstancePostProcessor {
        @Override
        public void postProcessTestInstance(Object testInstance, ExtensionContext context) {
            if (testInstance instanceof ExtensionPointsTest test) {
                test.baseUrl = "https://the-internet.herokuapp.com";
            }
        }
    }

    public static class CallCounter implements InvocationInterceptor {
        @Override
        public void interceptTestMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext,
                ExtensionContext context) throws Throwable {
            EVENTS.add("calling " + invocationContext.getExecutable().getName());
            invocation.proceed();   // without this call the test method would not run at all
        }
    }

    public static class IgnoreKnownFlakyError implements TestExecutionExceptionHandler {
        @Override
        public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
            if (throwable instanceof IllegalStateException && String.valueOf(throwable.getMessage()).startsWith("known flaky")) {
                EVENTS.add("handled " + throwable.getMessage());
                return;   // swallowed: the test counts as passed
            }
            throw throwable;
        }
    }
}
