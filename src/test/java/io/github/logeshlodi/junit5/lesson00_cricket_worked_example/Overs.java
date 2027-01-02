package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;

/**
 * Overs as a scoreboard writes them: {@code 32.4} means 32 complete overs and 4 balls of the next
 * one. It is not a decimal number: 32.4 overs is 196 balls, and the part after the dot is always
 * 0 to 5, because an over has 6 balls.
 *
 * @param balls the number of legal balls bowled
 */
public record Overs(int balls) {

    /** Balls in one over. */
    public static final int BALLS_PER_OVER = 6;

    public Overs {
        if (balls < 0) {
            throw new IllegalArgumentException("Balls cannot be negative: " + balls);
        }
    }

    /** Reads {@code "32.4"} or {@code "50"}; refuses {@code "32.6"}, which no scoreboard shows. */
    public static Overs parse(String text) {
        if (text == null || !text.matches("\\d+(\\.\\d)?")) {
            throw new IllegalArgumentException("Not an over count: " + text);
        }
        String[] parts = text.split("\\.");
        int complete = Integer.parseInt(parts[0]);
        int extraBalls = parts.length == 2 ? Integer.parseInt(parts[1]) : 0;
        if (extraBalls >= BALLS_PER_OVER) {
            throw new IllegalArgumentException(text + " is not a valid over count: an over has 6 balls");
        }
        return new Overs(complete * BALLS_PER_OVER + extraBalls);
    }

    /** The overs after one more legal ball. */
    public Overs plusOneBall() {
        return new Overs(balls + 1);
    }

    /** True when the last ball bowled was the sixth ball of an over. */
    public boolean endOfOver() {
        return balls > 0 && balls % BALLS_PER_OVER == 0;
    }

    @Override
    public String toString() {
        return balls / BALLS_PER_OVER + "." + balls % BALLS_PER_OVER;
    }
}
