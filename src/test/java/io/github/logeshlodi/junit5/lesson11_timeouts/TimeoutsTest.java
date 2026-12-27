package io.github.logeshlodi.junit5.lesson11_timeouts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Topic 11: fail a test that takes too long.
 *
 * <ul>
 *   <li>{@code @Timeout}: on a method, a class, or project-wide with
 *       {@code junit.jupiter.execution.timeout.default} in junit-platform.properties.</li>
 *   <li>{@code assertTimeout}: waits for the code to finish, then fails if it was too slow.</li>
 *   <li>{@code assertTimeoutPreemptively}: stops the code when the time is up, but runs it in
 *       another thread, which breaks code that relies on the test thread (Spring transactions,
 *       ThreadLocal).</li>
 * </ul>
 * Timeouts guard against hangs. They are not a performance test: CI machines vary too much.
 */
class TimeoutsTest {

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void finishesWithinTwoSeconds() throws InterruptedException {
        Thread.sleep(50);
    }

    @Test
    void assertTimeoutReturnsTheResult() {
        String result = assertTimeout(Duration.ofSeconds(2), () -> slowGreeting(50));
        assertEquals("hi", result);
    }

    @Test
    void assertTimeoutPreemptivelyStopsTheCode() {
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> slowGreeting(50));
    }

    private static String slowGreeting(long millis) throws InterruptedException {
        Thread.sleep(millis);
        return "hi";
    }
}
