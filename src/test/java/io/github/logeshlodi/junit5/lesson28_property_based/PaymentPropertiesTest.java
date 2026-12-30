package io.github.logeshlodi.junit5.lesson28_property_based;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Assume;
import net.jqwik.api.Example;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.NumericChars;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.statistics.Statistics;

/**
 * Properties of payments arithmetic, checked with jqwik.
 *
 * <ul>
 *   <li>{@code @Property} runs the method with generated inputs (1000 tries by default; here fewer
 *       for a fast build). {@code @ForAll} marks a generated parameter; constraint annotations such as
 *       {@code @LongRange} and {@code @StringLength} shape it.</li>
 *   <li>{@code @Provide} builds a custom generator ({@link Arbitrary}) from smaller ones.</li>
 *   <li>{@code Assume.that} drops inputs a property does not apply to.</li>
 *   <li>{@code @Example} is a plain example test inside the same engine, for the cases you always
 *       want pinned.</li>
 *   <li>When a property fails, jqwik shrinks the input to the smallest one that still fails and
 *       prints the seed, so the failure can be replayed exactly.</li>
 * </ul>
 * These run on the jqwik engine, not Jupiter: JUnit Platform runs both from the same {@code mvn verify}.
 */
@Label("Topic 28: payments properties (jqwik)")
class PaymentPropertiesTest {

    @Property(tries = 300)
    @Label("any 15 digits plus the computed check digit is a valid card number")
    void checkDigitMakesTheNumberValid(@ForAll @NumericChars @StringLength(15) String partial) {
        String pan = partial + CardNumbers.checkDigit(partial);

        assertThat(CardNumbers.isValid(pan)).isTrue();
    }

    @Property(tries = 300)
    @Label("changing any single digit of a valid number is always detected")
    void singleDigitErrorsAreDetected(@ForAll("validPans") String pan,
                                      @ForAll @IntRange(min = 0, max = 15) int position,
                                      @ForAll @IntRange(min = 1, max = 9) int change) {
        char[] digits = pan.toCharArray();
        digits[position] = (char) ('0' + (digits[position] - '0' + change) % 10);

        assertThat(CardNumbers.isValid(new String(digits))).isFalse();
    }

    @Property(tries = 300)
    @Label("swapping two neighbouring digits is detected, except 09 and 90")
    void adjacentSwapsAreDetectedExceptZeroNine(@ForAll("validPans") String pan,
                                               @ForAll @IntRange(min = 0, max = 14) int position) {
        char a = pan.charAt(position);
        char b = pan.charAt(position + 1);
        Assume.that(a != b);
        boolean knownBlindSpot = (a == '0' && b == '9') || (a == '9' && b == '0');
        Statistics.label("blind spot").collect(knownBlindSpot);

        char[] digits = pan.toCharArray();
        digits[position] = b;
        digits[position + 1] = a;

        assertThat(CardNumbers.isValid(new String(digits))).isEqualTo(knownBlindSpot);
    }

    @Provide
    Arbitrary<String> validPans() {
        return Arbitraries.strings().numeric().ofLength(15).map(p -> p + CardNumbers.checkDigit(p));
    }

    @Example
    @Label("the public Visa test number is valid")
    void publicTestNumber() {
        assertThat(CardNumbers.isValid("4111111111111111")).isTrue();
        assertThat(CardNumbers.checkDigit("411111111111111")).isEqualTo(1);
    }

    @Property(tries = 500)
    @Label("instalments always add up to the total and differ by at most one minor unit")
    void instalmentsAddUp(@ForAll @LongRange(min = 0, max = 10_000_000_00L) long total,
                          @ForAll @IntRange(min = 1, max = 36) int parts) {
        long[] split = Instalments.split(total, parts);

        assertThat(split).hasSize(parts);
        assertThat(Arrays.stream(split).sum()).isEqualTo(total);
        long max = Arrays.stream(split).max().orElseThrow();
        long min = Arrays.stream(split).min().orElseThrow();
        assertThat(max - min).isLessThanOrEqualTo(1);
    }

    @Example
    void oneThousandInThreeParts() {
        assertThat(Instalments.split(1000, 3)).containsExactly(334, 333, 333);
        assertThatThrownBy(() -> Instalments.split(1000, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Property(tries = 500)
    @Label("formatting minor units and parsing them back gives the same amount")
    void formatThenParseRoundTrips(@ForAll @LongRange(min = 0, max = Long.MAX_VALUE / 1000) long minor,
                                   @ForAll("exponents") int exponent) {
        String text = MinorUnits.format(minor, exponent);

        assertThat(MinorUnits.parse(text, exponent)).isEqualTo(minor);
    }

    @Provide
    Arbitrary<Integer> exponents() {
        // JPY 0, INR and USD 2, KWD 3
        return Arbitraries.of(0, 2, 3);
    }

    @Example
    void tooManyDecimalsIsRefused() {
        assertThat(MinorUnits.format(2599, 2)).isEqualTo("25.99");
        assertThatThrownBy(() -> MinorUnits.parse("25.999", 2)).isInstanceOf(ArithmeticException.class);
    }

    @Property(tries = 300)
    @Label("whatever the order of credits and debits, the balance never goes negative")
    void ledgerNeverGoesNegative(@ForAll @Size(max = 60) List<@IntRange(min = -5000, max = 5000) Integer> amounts) {
        Ledger ledger = new Ledger();
        long accepted = 0;

        for (int amount : amounts) {
            assertThat(ledger.balance()).isNotNegative();
            if (ledger.apply(amount)) {
                accepted += amount;
            }
        }

        assertThat(ledger.balance()).isNotNegative().isEqualTo(accepted);
        assertThat(ledger.refused()).isLessThanOrEqualTo(amounts.size());
    }
}
