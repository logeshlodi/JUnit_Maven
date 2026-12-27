package io.github.logeshlodi.junit5.lesson03_lifecycle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Topic 3b: {@code @TestInstance(PER_CLASS)} makes JUnit reuse one instance for all tests.
 *
 * <p>Then {@code @BeforeAll}/{@code @AfterAll} may be non-static, which is handy in Kotlin or
 * when set-up needs instance fields. The price: state is shared, so tests can now depend on
 * each other. This class shows it on purpose with an ordered counter; keep it for cases like
 * an expensive fixture, not as a habit.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PerClassLifecycleTest {

    private int counter;

    @BeforeAll
    void startAtZero() {
        counter = 0;
    }

    @Test
    @Order(1)
    void firstIncrement() {
        counter++;
        assertEquals(1, counter);
    }

    @Test
    @Order(2)
    void secondTestSeesTheFirstTestsChange() {
        counter++;
        assertEquals(2, counter, "shared instance: the field kept its value");
    }

    @AfterAll
    void done() {
        assertEquals(2, counter);
    }
}
