package io.github.logeshlodi.junit5.lesson10_dynamic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import io.github.logeshlodi.junit5.domain.Calculator;
import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 10: dynamic tests are created at run time by a {@code @TestFactory} method.
 *
 * <p>Use them when the list of cases is only known while running, for example one test per
 * file in a folder or per row returned by an API. If the cases are fixed, a parameterized test
 * (topic 7) is simpler. Note: {@code @BeforeEach}/{@code @AfterEach} run once around the whole
 * factory, not around each dynamic test.
 */
class DynamicTestsTest {

    private final Calculator calculator = new Calculator();

    @TestFactory
    Stream<DynamicTest> squares() {
        return Stream.of(1, 2, 3, 4)
                .map(number -> dynamicTest(number + " squared is " + (number * number),
                        () -> assertEquals(number * number, calculator.multiply(number, number))));
    }

    @TestFactory
    Stream<DynamicNode> passwordRulesGroupedByOutcome() {
        PasswordPolicy policy = new PasswordPolicy();
        Map<String, String[]> groups = Map.of(
                "valid", new String[] {"Secret123", "Another9X"},
                "invalid", new String[] {"short", "nouppercase1"});

        return groups.entrySet().stream().map(group -> dynamicContainer(group.getKey(),
                Stream.of(group.getValue()).map(password -> dynamicTest(password,
                        () -> assertTrue(policy.isValid(password) == group.getKey().equals("valid"))))));
    }
}
