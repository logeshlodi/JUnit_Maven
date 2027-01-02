package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Net run rate, the tie-breaker on a points table: the runs a team scored per over, minus the runs
 * it gave away per over, over the whole tournament. Shown to three decimal places.
 *
 * <p>Overs are counted in balls, so 48.2 overs is 290 balls, not 48.2. A team that was bowled out
 * counts its full quota of overs (50 in a one-day match): pass that quota as its overs.
 */
public final class NetRunRate {

    private NetRunRate() {
    }

    /**
     * Net run rate to three decimal places. 251 runs in 48.2 overs against 250 in 50.0 overs is
     * {@code 251 / (290 / 6) - 250 / 50 = 0.193}.
     */
    public static BigDecimal of(int runsScored, Overs oversFaced, int runsConceded, Overs oversBowled) {
        if (runsScored < 0 || runsConceded < 0) {
            throw new IllegalArgumentException("Runs cannot be negative");
        }
        if (oversFaced.balls() == 0 || oversBowled.balls() == 0) {
            throw new IllegalArgumentException("A team needs to have batted and bowled before it has a net run rate");
        }
        // Exact fractions first, rounding once at the end: (for x 6 / balls faced) - (against x 6 / balls bowled).
        long numerator = (long) runsScored * Overs.BALLS_PER_OVER * oversBowled.balls()
                - (long) runsConceded * Overs.BALLS_PER_OVER * oversFaced.balls();
        long denominator = (long) oversFaced.balls() * oversBowled.balls();
        return BigDecimal.valueOf(numerator).divide(BigDecimal.valueOf(denominator), 3, RoundingMode.HALF_UP);
    }
}
