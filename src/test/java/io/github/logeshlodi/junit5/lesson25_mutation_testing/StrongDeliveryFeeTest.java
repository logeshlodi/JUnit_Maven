package io.github.logeshlodi.junit5.lesson25_mutation_testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.logeshlodi.junit5.domain.DeliveryFee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The same class, tested well: exact answers, and the values on both sides of every limit. */
class StrongDeliveryFeeTest {

    private final DeliveryFee delivery = new DeliveryFee();

    @ParameterizedTest(name = "order of {0}, express {1}: fee {2}")
    @CsvSource({
        "0,  false, 5", // the smallest order allowed
        "49, false, 5", // just below the limit
        "50, false, 0", // exactly on the limit
        "49, true,  8",
        "50, true,  3",
    })
    void feeIsExact(int orderValue, boolean express, int expected) {
        assertEquals(expected, delivery.feeFor(orderValue, express));
    }

    @Test
    void refusesANegativeOrder() {
        assertThrows(IllegalArgumentException.class, () -> delivery.feeFor(-1, false));
    }
}
