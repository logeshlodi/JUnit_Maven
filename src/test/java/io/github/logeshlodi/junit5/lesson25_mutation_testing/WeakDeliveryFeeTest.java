package io.github.logeshlodi.junit5.lesson25_mutation_testing;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.logeshlodi.junit5.domain.DeliveryFee;
import org.junit.jupiter.api.Test;

/**
 * A bad example, kept on purpose. These tests pass and run every line and branch, so a coverage report is
 * all green. But they check very little: change 5 to 6 in DeliveryFee and they still pass.
 */
class WeakDeliveryFeeTest {

    private final DeliveryFee delivery = new DeliveryFee();

    @Test
    void smallOrderCostsSomething() {
        assertTrue(delivery.feeFor(20, false) > 0); // how much? And what happens at exactly 50?
    }

    @Test
    void bigExpressOrder() {
        assertTrue(delivery.feeFor(80, true) >= 0); // true for almost any answer
    }

    @Test
    void negativeOrder() {
        assertThrows(IllegalArgumentException.class, () -> delivery.feeFor(-10, false));
    }
}
