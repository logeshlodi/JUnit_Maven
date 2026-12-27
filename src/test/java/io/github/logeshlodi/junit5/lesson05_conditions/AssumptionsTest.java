package io.github.logeshlodi.junit5.lesson05_conditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * Topic 5b: assumptions stop a test as <em>skipped</em> (not failed) when a precondition does
 * not hold, such as "a Selenium Grid address is set". The remote examples in topic 18 use this.
 */
class AssumptionsTest {

    @Test
    void skippedUnlessTheApiUrlIsSet() {
        String apiUrl = System.getenv("API_BASE_URL");
        assumeTrue(apiUrl != null, "API_BASE_URL not set, nothing to call");

        assertEquals("https", apiUrl.substring(0, 5));
    }

    @Test
    void partOfTheTestRunsOnlyOnCi() {
        Calculator calculator = new Calculator();

        // The lambda runs only when the condition is true; the rest always runs.
        assumingThat("true".equals(System.getenv("CI")),
                () -> assertEquals(4, calculator.add(2, 2)));

        assertEquals(6, calculator.multiply(2, 3));
    }
}
