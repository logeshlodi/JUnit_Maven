package io.github.logeshlodi.junit5.lesson14_parallel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/**
 * Topic 14: parallel execution.
 *
 * <p>src/test/resources/junit-platform.properties switches parallel execution on but keeps
 * {@code same_thread} as the default, so nothing runs in parallel unless a class opts in with
 * {@code @Execution(CONCURRENT)}, as this one does. That is the safe way to introduce parallelism
 * into an existing suite. Run everything in parallel with
 * {@code ./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent}.
 *
 * <p>{@code @ResourceLock} keeps tests that share something (here {@code System} properties)
 * from running at the same time, while the rest still run in parallel.
 */
@Execution(ExecutionMode.CONCURRENT)
class ParallelExecutionTest {

    private static final Set<String> THREADS = ConcurrentHashMap.newKeySet();

    @RepeatedTest(8)
    void independentWork() throws InterruptedException {
        THREADS.add(Thread.currentThread().getName());
        Thread.sleep(50);
    }

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    void changesASystemPropertySafely() {
        String old = System.getProperty("browser");
        try {
            System.setProperty("browser", "firefox");
            assertThat(System.getProperty("browser")).isEqualTo("firefox");
        } finally {
            if (old == null) {
                System.clearProperty("browser");
            } else {
                System.setProperty("browser", old);
            }
        }
    }

    @AfterAll
    static void usedMoreThanOneThread() {
        // With one CPU the pool can still have one thread, so only log; do not assert a count.
        org.slf4j.LoggerFactory.getLogger(ParallelExecutionTest.class)
                .info("Ran on {} thread(s): {}", THREADS.size(), THREADS);
    }
}
