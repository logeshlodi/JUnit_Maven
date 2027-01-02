package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Step 5 of the worked example: {@code @Nested} groups, one per innings. Each group has its own
 * {@code @BeforeEach}, so every test starts from the same scoreboard, and the report reads like
 * the match: "First innings" and "Second innings", each with its own checks.
 *
 * <p>The outer {@code @BeforeEach} runs before the inner one. JUnit makes a new object for every
 * test, so one test's balls never leak into the next test.
 */
@Tag("cricket")
@DisplayName("Worked example: Chennai Chargers v Mumbai Mavericks")
class InningsTest {

    /** Mumbai Mavericks made 250, so Chennai Chargers need 251 in 50 overs. */
    static final int TARGET = 251;
    static final int MAX_OVERS = 50;

    @Nested
    @DisplayName("First innings: Mumbai Mavericks bat")
    class FirstInnings {

        private Innings mumbai;

        @BeforeEach
        void openersWalkOut() {
            mumbai = Innings.start("MUM", "Aditya Rao", "Manoj Kulkarni");
        }

        @Test
        @DisplayName("starts at 0/0 with Aditya Rao on strike")
        void startsAtZero() {
            assertAll(
                    () -> assertEquals("MUM 0/0", mumbai.score()),
                    () -> assertEquals("0.0", mumbai.overs().toString()),
                    () -> assertEquals("Aditya Rao", mumbai.striker()));
        }

        @Test
        @DisplayName("a single swaps the batters' ends")
        void singleSwapsStrike() {
            mumbai.ball(1);

            assertEquals("Manoj Kulkarni", mumbai.striker());
        }

        @Test
        @DisplayName("a maiden over ends with the other batter on strike")
        void maidenOver() {
            for (int ball = 1; ball <= 6; ball++) {
                mumbai.ball(0);
            }

            assertAll(
                    () -> assertEquals("MUM 0/0", mumbai.score()),
                    () -> assertEquals("1.0", mumbai.overs().toString()),
                    () -> assertEquals("Manoj Kulkarni", mumbai.striker(), "the next over is bowled from the other end"));
        }

        @Test
        @DisplayName("a wicket brings the new batter in on strike")
        void wicket() {
            mumbai.ball(4).wicket("Imran Khan");

            assertAll(
                    () -> assertEquals("MUM 4/1", mumbai.score()),
                    () -> assertEquals("Imran Khan", mumbai.striker()),
                    () -> assertEquals(2, mumbai.batter("Aditya Rao").balls()));
        }

        @Test
        @DisplayName("no more balls once ten wickets have fallen")
        void allOut() {
            for (int wicket = 1; wicket <= Innings.ALL_OUT; wicket++) {
                mumbai.wicket("Batter " + (wicket + 2));
            }

            assertTrue(mumbai.allOut());
            IllegalStateException error = assertThrows(IllegalStateException.class, () -> mumbai.ball(1));
            assertEquals("MUM are all out: no more balls in this innings", error.getMessage());
        }

        @Test
        @DisplayName("refuses 7 runs off one ball")
        void sevenRuns() {
            assertThrows(IllegalArgumentException.class, () -> mumbai.ball(7));
        }
    }

    @Nested
    @DisplayName("Second innings: Chennai Chargers chase 251")
    class SecondInnings {

        private Innings chennai;

        @BeforeEach
        void scoreAfter32Overs() {
            chennai = Innings.resume("CHE", 182, 3, Overs.parse("32.0"),
                    new BatterScore("Rohan Iyer", 64, 58), new BatterScore("Kabir Nair", 31, 37));
        }

        @Test
        @DisplayName("needs 69 runs from 108 balls after 32 overs")
        void equation() {
            assertEquals("Need 69 runs from 108 balls", chennai.equation(TARGET, MAX_OVERS));
        }

        @Test
        @DisplayName("a FOUR off the first ball of over 33")
        void four() {
            chennai.ball(4);

            assertAll("after 32.1 overs",
                    () -> assertEquals("CHE 186/3", chennai.score()),
                    () -> assertEquals("32.1", chennai.overs().toString()),
                    () -> assertEquals(68, chennai.batter("Rohan Iyer").runs()),
                    () -> assertEquals("Rohan Iyer", chennai.striker(), "an even number of runs keeps the strike"));
        }

        @Nested
        @DisplayName("after the whole of over 33: 4, 1, 0, 6, 2, 1")
        class AfterOver33 {

            @BeforeEach
            void bowlTheOver() {
                chennai.ball(4).ball(1).ball(0).ball(6).ball(2).ball(1);
            }

            @Test
            @DisplayName("is 196/3 after 33 overs and needs 55 from 102 balls")
            void score() {
                assertAll(
                        () -> assertEquals("CHE 196/3", chennai.score()),
                        () -> assertEquals("33.0", chennai.overs().toString()),
                        () -> assertEquals("Need 55 runs from 102 balls", chennai.equation(TARGET, MAX_OVERS)));
            }

            @Test
            @DisplayName("Kabir Nair faces the next over: the single swapped ends, then the over did")
            void strikeAfterTheOver() {
                assertAll(
                        () -> assertEquals("Kabir Nair", chennai.striker()),
                        () -> assertEquals(40, chennai.batter("Kabir Nair").runs()),
                        () -> assertEquals(69, chennai.batter("Rohan Iyer").runs()),
                        () -> assertEquals("97.6", chennai.batter("Kabir Nair").strikeRate().toString(), "40 off 41"));
            }
        }
    }
}
