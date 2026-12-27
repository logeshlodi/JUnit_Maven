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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Topic 3, second approach: the lifecycle told as a UI test suite.
 *
 * <p>From Logesh's laptop work ({@code JUnit_Maven/LoginLifecycleTest.java} on the laptop-files branch;
 * his {@code GreeterTest} edit had the same content). {@link LifecycleTest} shows the order with
 * neutral names and proves that each test gets a fresh instance. This class maps each hook to
 * the job it usually has in a Selenium suite:
 * <ul>
 *   <li>{@code @BeforeAll} (static, once): open a shared, expensive resource, such as a
 *       database connection for test data.</li>
 *   <li>{@code @BeforeEach}: open a fresh browser, so tests never share cookies or pages.</li>
 *   <li>{@code @AfterEach}: close the browser, even when the test failed.</li>
 *   <li>{@code @AfterAll} (static, once): close the shared resource.</li>
 * </ul>
 * Nothing real is opened: the hooks record what they would do, so the class runs offline in
 * {@code ./mvnw verify}. For a real browser with the same hooks see
 * {@code io.github.logeshlodi.junit5.lesson17_selenium.LoginTest}.
 *
 * <p>Changes from the laptop copy: it lived in {@code src/main/java}, where Maven does not run
 * tests; it logs through SLF4J instead of {@code System.out}; and each test asserts something,
 * so it can fail.
 */
class LoginLifecycleTest {

    private static final Logger LOG = LoggerFactory.getLogger(LoginLifecycleTest.class);
    private static boolean dbConnectionOpen;

    private final List<String> events = new ArrayList<>();

    @BeforeAll
    static void beforeAll() {
        dbConnectionOpen = true;
        LOG.info("DB connection created");
    }

    @BeforeEach
    void beforeEach() {
        events.add("browser opened");
        LOG.info("Opening browser");
    }

    @Test
    void validLoginTest() {
        LOG.info("Executing valid login test");
        assertTrue(dbConnectionOpen, "@BeforeAll runs before the first test");
        assertEquals(List.of("browser opened"), events);
    }

    @Test
    void invalidLoginTest() {
        LOG.info("Executing invalid login test");
        // Still one entry: a new instance per test means a new browser per test.
        assertEquals(List.of("browser opened"), events);
    }

    @AfterEach
    void afterEach() {
        events.add("browser closed");
        LOG.info("Closing browser");
    }

    @AfterAll
    static void afterAll() {
        dbConnectionOpen = false;
        LOG.info("DB connection closed");
    }
}
