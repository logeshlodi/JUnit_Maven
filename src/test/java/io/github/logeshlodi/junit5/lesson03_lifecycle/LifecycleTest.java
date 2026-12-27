package io.github.logeshlodi.junit5.lesson03_lifecycle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Topic 3: the test lifecycle.
 *
 * <p>Order for each test: {@code @BeforeAll} (once, static) &gt; {@code @BeforeEach} &gt;
 * {@code @Test} &gt; {@code @AfterEach} &gt; ... &gt; {@code @AfterAll} (once, static).
 *
 * <p>JUnit creates a <b>new instance of the class for every test method</b>, so instance
 * fields start fresh each time. That is why {@code events} below always holds one entry when
 * a test starts: tests cannot leak state into each other.
 *
 * <p>JUnit 4 names: {@code @BeforeClass}, {@code @Before}, {@code @After}, {@code @AfterClass}.
 */
class LifecycleTest {

    private static final Logger LOG = LoggerFactory.getLogger(LifecycleTest.class);
    private static int instancesCreated;

    private final List<String> events = new ArrayList<>();

    LifecycleTest() {
        instancesCreated++;
    }

    @BeforeAll
    static void openSharedResource() {
        // Expensive, read-only set-up shared by all tests: a server, a database pool.
        LOG.info("@BeforeAll: once before the first test");
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        events.add("setUp");
        LOG.info("@BeforeEach before '{}'", testInfo.getDisplayName());
    }

    @Test
    void firstTest() {
        assertEquals(List.of("setUp"), events);
    }

    @Test
    void secondTest() {
        // Same list as in firstTest: a fresh instance, so no leftover "setUp" from before.
        assertEquals(List.of("setUp"), events);
        assertTrue(instancesCreated >= 1);
    }

    @AfterEach
    void tearDown() {
        // Clean up what each test made: close the browser, delete the test data.
        LOG.info("@AfterEach");
    }

    @AfterAll
    static void closeSharedResource() {
        LOG.info("@AfterAll: once after the last test, {} instances were created", instancesCreated);
    }
}
