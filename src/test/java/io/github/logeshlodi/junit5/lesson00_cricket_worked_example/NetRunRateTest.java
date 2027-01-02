package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Step 4 of the worked example: overs are not decimals, and the points table's net run rate.
 *
 * <ul>
 *   <li>{@code @CsvSource} with a text block: the test data sits in the test, as a small table. A line
 *       that starts with {@code #} is a comment, used here for the column names.</li>
 *   <li>{@code @ValueSource} with {@code assertThrows}: every bad input is refused.</li>
 *   <li>{@code assertAll}: every check runs and every failure is reported, not only the first.</li>
 * </ul>
 */
@Tag("cricket")
@DisplayName("Worked example: overs and net run rate")
class NetRunRateTest {

    @ParameterizedTest(name = "{0} overs is {1} balls")
    @CsvSource({
        "0.0,   0",
        "0.1,   1",
        "32.4,  196",
        "48.2,  290",
        "50,    300"
    })
    @DisplayName("overs are counted in balls, six to an over")
    void oversToBalls(String overs, int balls) {
        assertEquals(balls, Overs.parse(overs).balls());
    }

    @ParameterizedTest(name = "\"{0}\" is refused")
    @ValueSource(strings = {"32.6", "32.10", "-1.0", "thirty", ""})
    @DisplayName("refuses an over count no scoreboard would show")
    void refusesBadOvers(String overs) {
        assertThrows(IllegalArgumentException.class, () -> Overs.parse(overs));
    }

    @Test
    @DisplayName("one match: 251 in 48.2 overs against 250 in 50 overs")
    void oneMatch() {
        Overs faced = Overs.parse("48.2");
        Overs bowled = Overs.parse("50.0");

        // Without assertAll, the first wrong line would stop the test and hide the others.
        assertAll("Chennai Chargers v Mumbai Mavericks",
                () -> assertEquals(290, faced.balls(), "balls faced"),
                () -> assertEquals("48.2", faced.toString(), "overs on the scoreboard"),
                () -> assertEquals("0.193", NetRunRate.of(251, faced, 250, bowled).toString(), "net run rate"));
    }

    @ParameterizedTest(name = "{0}: {5}")
    @CsvSource(textBlock = """
        # team,             runsScored, oversFaced, runsConceded, oversBowled, expected
        Chennai Chargers,   1024,       196.2,      987,          200.0,       0.281
        Mumbai Mavericks,   1130,       200.0,      1098,         197.4,       0.095
        Kolkata Comets,     1003,       190.3,      1021,         200.0,       0.160
        Delhi Dashers,      901,        200.0,      1012,         189.1,       -0.845
        """)
    @DisplayName("the points table after four matches each")
    void pointsTable(String team, int runsScored, String oversFaced, int runsConceded, String oversBowled,
                     String expected) {
        assertEquals(expected,
                NetRunRate.of(runsScored, Overs.parse(oversFaced), runsConceded, Overs.parse(oversBowled)).toString(),
                team);
    }

    @Test
    @DisplayName("is refused before a team has batted")
    void notBattedYet() {
        assertThrows(IllegalArgumentException.class,
                () -> NetRunRate.of(0, new Overs(0), 250, Overs.parse("50")));
    }
}
