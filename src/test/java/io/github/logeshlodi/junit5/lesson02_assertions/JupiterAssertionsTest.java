package io.github.logeshlodi.junit5.lesson02_assertions;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertLinesMatch;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.Calculator;
import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 2: the assertions that come with JUnit ({@code org.junit.jupiter.api.Assertions}).
 *
 * <p>Message last: {@code assertEquals(expected, actual, "message")}. A
 * {@code Supplier<String>} message is only built when the assertion fails.
 */
class JupiterAssertionsTest {

    private final Calculator calculator = new Calculator();

    @Test
    void equalityAndDoublesWithADelta() {
        assertEquals(4, calculator.add(2, 2), "2 + 2");
        // Doubles are not exact: compare within a tolerance (delta).
        assertEquals(0.333, calculator.divide(1, 3), 0.001);
        assertEquals(3, calculator.add(1, 2), () -> "built only on failure: " + expensiveDetail());
    }

    @Test
    void groupedAssertionsReportEveryFailureAtOnce() {
        Item item = new Item("Pen", new BigDecimal("2.50"), 4);

        // Without assertAll the first failure stops the test and hides the others.
        assertAll("item",
                () -> assertEquals("Pen", item.name()),
                () -> assertEquals(new BigDecimal("10.00"), item.total()),
                () -> assertEquals(4, item.quantity()));
    }

    @Test
    void exceptionsAreValuesYouCanCheck() {
        ArithmeticException error = assertThrows(ArithmeticException.class,
                () -> calculator.divide(1, 0));
        assertEquals("Cannot divide by zero", error.getMessage());

        // assertThrows also passes for a subclass; assertThrowsExactly does not.
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new Item("Pen", BigDecimal.ONE, 0));

        assertDoesNotThrow(() -> calculator.divide(1, 2));
    }

    @Test
    void collectionsArraysAndLines() {
        assertIterableEquals(List.of("a digit"), new PasswordPolicy().violations("Abcdefgh"));
        assertArrayEquals(new int[] {1, 2, 3}, new int[] {1, 2, 3});
        // assertLinesMatch understands regular expressions and ">> skip >>" markers.
        assertLinesMatch(List.of("Build started", "\\d+ tests passed", ">>>>", "Done"),
                List.of("Build started", "42 tests passed", "copying", "zipping", "Done"));
    }

    @Test
    void nullsIdentityAndTypes() {
        Object result = calculator.divide(4, 2);
        assertNotNull(result);
        Double asDouble = assertInstanceOf(Double.class, result);
        assertEquals(2.0, asDouble);

        String text = "same";
        assertSame(text, text);
        assertNotSame(new StringBuilder("a"), new StringBuilder("a"));
        assertNull(System.getProperty("a.property.nobody.sets"));
        assertTrue(new PasswordPolicy().isValid("Secret123"));
    }

    private static String expensiveDetail() {
        return "details";
    }
}
