package io.github.logeshlodi.junit5.lesson26_testcontainers;

import java.math.BigDecimal;

/** One card payment as the {@code payments} table stores it. */
public record Payment(String reference, String merchant, BigDecimal amount, Status status) {

    public enum Status { AUTHORISED, CAPTURED, REFUNDED }
}
