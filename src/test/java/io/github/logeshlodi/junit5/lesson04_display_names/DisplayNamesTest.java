package io.github.logeshlodi.junit5.lesson04_display_names;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * Topic 4: names people can read in reports.
 *
 * <p>{@code @DisplayName} sets one name. A {@code DisplayNameGenerator} names every test from
 * its method: {@code ReplaceUnderscores} turns {@code divides_two_numbers} into
 * "divides two numbers". An explicit {@code @DisplayName} still wins.
 * Set a default for the whole project in {@code junit-platform.properties} with
 * {@code junit.jupiter.displayname.generator.default}.
 */
@DisplayName("Calculator, named for humans")
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class DisplayNamesTest {

    private final Calculator calculator = new Calculator();

    @Test
    void divides_two_numbers() {
        assertEquals(2.5, calculator.divide(5, 2));
    }

    @Test
    @DisplayName("➗ dividing by a negative number gives a negative result")
    void negativeDivisor() {
        assertEquals(-2.0, calculator.divide(4, -2));
    }
}
