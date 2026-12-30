package io.github.logeshlodi.junit5.lesson28_property_based;

import java.math.BigDecimal;

/**
 * Amounts travel as whole minor units with a currency exponent: 2 for INR and USD, 0 for JPY,
 * 3 for KWD. {@code format(2599, 2)} is "25.99" and {@code parse("25.99", 2)} is 2599.
 */
final class MinorUnits {

    private MinorUnits() {
    }

    static String format(long minor, int exponent) {
        return BigDecimal.valueOf(minor, exponent).toPlainString();
    }

    static long parse(String amount, int exponent) {
        // longValueExact fails loudly if the text has more decimals than the currency allows.
        return new BigDecimal(amount).movePointRight(exponent).longValueExact();
    }
}
