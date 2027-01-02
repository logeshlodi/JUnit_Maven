package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One team's innings, ball by ball, with the two cricket rules a scorer checks all day:
 *
 * <ul>
 *   <li>an odd number of runs (1, 3, 5) swaps the batters' ends, so the other batter faces next;</li>
 *   <li>at the end of every over (6 legal balls) the batters' ends swap too, because the next over
 *       is bowled from the other end.</li>
 * </ul>
 *
 * <p>Kept small on purpose: every ball here is a legal ball (no wides or no-balls), a wicket is the
 * striker out with no run, and the new batter takes strike.
 */
public final class Innings {

    /** All out: ten wickets, because a batter needs a partner. */
    public static final int ALL_OUT = 10;

    private final String team;
    private final Map<String, BatterScore> card = new LinkedHashMap<>();
    private int runs;
    private int wickets;
    private Overs overs;
    private String striker;
    private String nonStriker;

    private Innings(String team, int runs, int wickets, Overs overs, BatterScore striker, BatterScore nonStriker) {
        this.team = team;
        this.runs = runs;
        this.wickets = wickets;
        this.overs = overs;
        this.striker = striker.name();
        this.nonStriker = nonStriker.name();
        card.put(striker.name(), striker);
        card.put(nonStriker.name(), nonStriker);
    }

    /** A new innings at 0/0 (0.0 ov), the first opener on strike. */
    public static Innings start(String team, String opener, String otherOpener) {
        return new Innings(team, 0, 0, new Overs(0),
                new BatterScore(opener, 0, 0), new BatterScore(otherOpener, 0, 0));
    }

    /** An innings already under way, as the scoreboard shows it now (for example CHE 182/3, 32.0 ov). */
    public static Innings resume(String team, int runs, int wickets, Overs overs,
                                 BatterScore striker, BatterScore nonStriker) {
        if (runs < 0 || wickets < 0 || wickets >= ALL_OUT) {
            throw new IllegalArgumentException("Not a live score: " + runs + "/" + wickets);
        }
        return new Innings(team, runs, wickets, overs, striker, nonStriker);
    }

    /** One legal ball off which the striker scores {@code runsOffTheBall} (0 to 6). */
    public Innings ball(int runsOffTheBall) {
        checkNotAllOut();
        if (runsOffTheBall < 0 || runsOffTheBall > 6) {
            throw new IllegalArgumentException("Runs off one ball are 0 to 6 here, not " + runsOffTheBall);
        }
        card.put(striker, card.get(striker).faced(runsOffTheBall));
        runs += runsOffTheBall;
        overs = overs.plusOneBall();
        if (runsOffTheBall % 2 == 1) {
            swapEnds();
        }
        endOfOverSwap();
        return this;
    }

    /** The striker is out off this ball, with no run; {@code newBatter} comes in and takes strike. */
    public Innings wicket(String newBatter) {
        checkNotAllOut();
        card.put(striker, card.get(striker).faced(0));
        wickets++;
        overs = overs.plusOneBall();
        if (wickets < ALL_OUT) {
            card.put(newBatter, new BatterScore(newBatter, 0, 0));
            striker = newBatter;
            endOfOverSwap();
        }
        return this;
    }

    /** The score as the scoreboard shows it: {@code CHE 182/3}. */
    public String score() {
        return team + " " + runs + "/" + wickets;
    }

    /** What a chasing team needs: {@code Need 69 runs from 108 balls}. */
    public String equation(int target, int maxOvers) {
        int ballsLeft = maxOvers * Overs.BALLS_PER_OVER - overs.balls();
        return "Need " + (target - runs) + " runs from " + ballsLeft + " balls";
    }

    public int runs() {
        return runs;
    }

    public int wickets() {
        return wickets;
    }

    public Overs overs() {
        return overs;
    }

    public String striker() {
        return striker;
    }

    public String nonStriker() {
        return nonStriker;
    }

    public boolean allOut() {
        return wickets == ALL_OUT;
    }

    /** One line of the batting card. */
    public BatterScore batter(String name) {
        BatterScore line = card.get(name);
        if (line == null) {
            throw new IllegalArgumentException(name + " has not batted in this innings");
        }
        return line;
    }

    private void endOfOverSwap() {
        if (overs.endOfOver()) {
            swapEnds();
        }
    }

    private void swapEnds() {
        String previousStriker = striker;
        striker = nonStriker;
        nonStriker = previousStriker;
    }

    private void checkNotAllOut() {
        if (allOut()) {
            throw new IllegalStateException(team + " are all out: no more balls in this innings");
        }
    }
}
