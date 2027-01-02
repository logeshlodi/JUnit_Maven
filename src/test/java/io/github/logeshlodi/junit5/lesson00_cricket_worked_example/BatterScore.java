package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import java.math.BigDecimal;

/**
 * One line of the batting card: a batter's runs and the balls they faced.
 *
 * @param name  the batter
 * @param runs  runs scored
 * @param balls balls faced
 */
public record BatterScore(String name, int runs, int balls) {

    /** This batter after one more ball, off which they scored {@code runsOffTheBall}. */
    BatterScore faced(int runsOffTheBall) {
        return new BatterScore(name, runs + runsOffTheBall, balls + 1);
    }

    /** Runs per 100 balls, as the scorecard shows it. */
    public BigDecimal strikeRate() {
        return StrikeRate.of(runs, balls);
    }
}
