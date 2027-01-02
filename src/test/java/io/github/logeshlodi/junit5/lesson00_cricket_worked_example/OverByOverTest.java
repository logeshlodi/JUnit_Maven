package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;

/**
 * Step 6 of the worked example: a {@code @TestFactory} makes one test per ball while the tests run,
 * like a live commentary feed that sends one line per ball. The report shows six tests, one per
 * ball of over 33, each named after what happened.
 *
 * <p>The six dynamic tests share one {@link Innings} and run in order, because each ball follows the
 * one before. {@code @BeforeEach} would run once around the whole factory, not around each ball.
 */
@Tag("cricket")
@DisplayName("Worked example: over 33, ball by ball")
class OverByOverTest {

    /** One ball of the over: what it was worth, and the scoreboard afterwards. */
    record Ball(int runs, String overs, String score, String striker) {
    }

    static final List<Ball> OVER_33 = List.of(
            new Ball(4, "32.1", "CHE 186/3", "Rohan Iyer"),
            new Ball(1, "32.2", "CHE 187/3", "Kabir Nair"),
            new Ball(0, "32.3", "CHE 187/3", "Kabir Nair"),
            new Ball(6, "32.4", "CHE 193/3", "Kabir Nair"),
            new Ball(2, "32.5", "CHE 195/3", "Kabir Nair"),
            new Ball(1, "33.0", "CHE 196/3", "Kabir Nair"));

    @TestFactory
    Stream<DynamicTest> overThirtyThree() {
        Innings chennai = Innings.resume("CHE", 182, 3, Overs.parse("32.0"),
                new BatterScore("Rohan Iyer", 64, 58), new BatterScore("Kabir Nair", 31, 37));

        return OVER_33.stream().map(ball -> dynamicTest(
                ball.overs() + ": " + ball.runs() + " run(s), " + ball.score() + ", " + ball.striker() + " on strike",
                () -> {
                    chennai.ball(ball.runs());
                    assertEquals(ball.score(), chennai.score());
                    assertEquals(ball.overs(), chennai.overs().toString());
                    assertEquals(ball.striker(), chennai.striker());
                }));
    }
}
