package io.github.logeshlodi.junit5.lesson01_basics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * Topic 1: the anatomy of a test.
 *
 * <p>Every test follows Arrange, Act, Assert (also called Given, When, Then): set up the
 * objects, call the one thing under test, check the result. One behaviour per test, and a
 * method name that says which behaviour, so a failure report reads like a sentence.
 *
 * <p>Run just this class: {@code ./mvnw test -Dtest=CalculatorTest}. One method:
 * {@code ./mvnw test -Dtest=CalculatorTest#addsTwoNumbers}.
 */
class CalculatorTest {

    @Test
    void addsTwoNumbers() {
        // Arrange
        Calculator calculator = new Calculator();

        // Act
        int sum = calculator.add(2, 3);

        // Assert: expected value first, actual value second.
        assertEquals(5, sum);
    }

    @Test
    void subtractsAndMultiplies() {
        Calculator calculator = new Calculator();

        assertEquals(-1, calculator.subtract(2, 3));
        assertEquals(6, calculator.multiply(2, 3));
    }

    @Test
    void tellsEvenFromOdd() {
        Calculator calculator = new Calculator();

        assertTrue(calculator.isEven(4));
        assertFalse(calculator.isEven(7));
    }
}
