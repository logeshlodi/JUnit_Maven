package io.github.logeshlodi.junit5.lesson12_order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Topic 12: control the order of test methods.
 *
 * <p>By default the order is deterministic but intentionally not obvious, because unit tests
 * should not depend on each other. Order matters for integration flows written as steps (create,
 * update, delete), so JUnit lets you choose: {@code OrderAnnotation} (this class),
 * {@code MethodName}, {@code DisplayName} or {@code Random} (good for finding hidden
 * dependencies). {@code @TestClassOrder} does the same for classes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderedStepsTest {

    private static final List<String> STEPS = new ArrayList<>();

    @Test
    @Order(3)
    void deleteOrder() {
        STEPS.add("delete");
    }

    @Test
    @Order(1)
    void createOrder() {
        STEPS.add("create");
    }

    @Test
    @Order(2)
    void updateOrder() {
        STEPS.add("update");
    }

    @AfterAll
    static void stepsRanInOrder() {
        assertEquals(List.of("create", "update", "delete"), STEPS);
    }
}
