package io.github.logeshlodi.junit5.lesson09_repeated;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * Topic 9: {@code @RepeatedTest} runs the same test several times. Typical uses: shake out a
 * flaky test before you trust a fix, or exercise code with random input.
 *
 * <p>{@code failureThreshold} stops the remaining repetitions after that many failures, so a
 * broken test does not run 100 times.
 */
class RepeatedExamplesTest {

    private final Calculator calculator = new Calculator();

    @RepeatedTest(value = 5, name = "{displayName} {currentRepetition}/{totalRepetitions}")
    void addingZeroChangesNothing(RepetitionInfo info) {
        int repetition = info.getCurrentRepetition();
        assertEquals(repetition, calculator.add(repetition, 0));
    }

    @RepeatedTest(value = 20, failureThreshold = 1)
    void randomNumbersStayInRange() {
        int value = ThreadLocalRandom.current().nextInt(1, 7);
        assertTrue(value >= 1 && value <= 6, "a die shows 1 to 6");
    }
}
