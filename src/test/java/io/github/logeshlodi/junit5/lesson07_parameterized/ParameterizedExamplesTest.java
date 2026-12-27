package io.github.logeshlodi.junit5.lesson07_parameterized;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.logeshlodi.junit5.domain.Calculator;
import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 7: one test method, many inputs (data-driven testing).
 *
 * <p>Each row is its own test in the report, named by the {@code name} pattern:
 * {@code {0}}, {@code {1}} are the arguments, {@code {index}} the row number and
 * {@code {argumentsWithNames}} all of them with parameter names (the pom compiles with
 * {@code -parameters} for that).
 */
class ParameterizedExamplesTest {

    private final Calculator calculator = new Calculator();
    private final PasswordPolicy policy = new PasswordPolicy();

    @ParameterizedTest(name = "{0} is even")
    @ValueSource(ints = {0, 2, 4, -6, 1_000})
    void valueSource(int number) {
        assertTrue(calculator.isEven(number));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankPasswordsAreRejected(String password) {
        assertThat(policy.violations(password)).containsExactly("must not be blank");
    }

    @ParameterizedTest(name = "{0} is a weekday")
    @EnumSource(value = DayOfWeek.class, names = {"SATURDAY", "SUNDAY"}, mode = EnumSource.Mode.EXCLUDE)
    void enumSource(DayOfWeek day) {
        assertTrue(day.getValue() <= 5);
    }

    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({
        "1,  1,  2",
        "-5, 5,  0",
        "0,  0,  0",
        "40, 2,  42"
    })
    void csvSource(int first, int second, int expectedSum) {
        assertEquals(expectedSum, calculator.add(first, second));
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' valid={1} ({2})")
    @CsvFileSource(resources = "/data/passwords.csv", numLinesToSkip = 1)
    void csvFileSource(String password, boolean valid, String reason) {
        assertEquals(valid, policy.isValid(password), reason);
    }

    @ParameterizedTest
    @MethodSource("cartLines")
    void methodSource(Item item, BigDecimal expectedTotal) {
        assertEquals(expectedTotal, item.total());
    }

    static Stream<Arguments> cartLines() {
        // Use a method when the inputs are objects, not plain strings and numbers.
        return Stream.of(
                Arguments.of(new Item("Pen", new BigDecimal("2.50"), 4), new BigDecimal("10.00")),
                Arguments.argumentSet("one book", new Item("Book", new BigDecimal("12.00"), 1),
                        new BigDecimal("12.00")));
    }

    static final List<String> WEAK_PASSWORDS = List.of("password", "12345678", "Qwerty");

    @ParameterizedTest
    @FieldSource("WEAK_PASSWORDS")
    void fieldSource(String password) {
        assertFalse(policy.isValid(password));
    }
}
