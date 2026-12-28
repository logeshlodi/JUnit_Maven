package io.github.logeshlodi.junit5.lesson20_parameterized_classes;

import java.math.BigDecimal;
import java.util.Objects;

/** A small value type for the converter example: an amount and an ISO 4217 currency code. */
record Money(BigDecimal amount, String currency) {

    Money {
        Objects.requireNonNull(amount, "amount");
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be three capital letters, got " + currency);
        }
    }

    /** Minor units, as card and payment messages carry them: 12.50 INR is 1250. */
    long minorUnits() {
        return amount.movePointRight(2).longValueExact();
    }
}
