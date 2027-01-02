package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * Steps 1 to 3 of the worked example: a first {@code @Test}, the edge cases, and one test method
 * that checks every batter in {@code data/cricket-batters.csv}. Each CSV row is its own line in
 * the report.
 *
 * <p>Run it: {@code ./mvnw test -Dtest=StrikeRateTest}.
 */
@Tag("cricket")
@DisplayName("Worked example: strike rate")
class StrikeRateTest {

    @Test
    @DisplayName("Rohan Iyer, 64 off 58 balls, has a strike rate of 110.3")
    void rohanIyer() {
        // Arrange: the numbers from the scorecard. Act: work out the strike rate. Assert: compare.
        int runs = 64;
        int balls = 58;

        String strikeRate = StrikeRate.of(runs, balls).toString();

        assertEquals("110.3", strikeRate);
    }

    @ParameterizedTest(name = "{0}: {1} off {2} is {3}")
    @CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
    @DisplayName("matches every batter on the Chennai Chargers card")
    void matchesTheScorecard(String batter, int runs, int balls, String strikeRate) {
        assertEquals(strikeRate, StrikeRate.of(runs, balls).toString(), batter);
    }

    @Test
    @DisplayName("is 0.0 before the first ball (no division by zero)")
    void zeroBalls() {
        assertEquals("0.0", StrikeRate.of(0, 0).toString());
    }

    @Test
    @DisplayName("refuses negative runs, and says why")
    void negativeRuns() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> StrikeRate.of(-1, 10));

        assertEquals("Runs and balls cannot be negative: -1 off 10", error.getMessage());
    }
}
