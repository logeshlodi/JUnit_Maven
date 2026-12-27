package io.github.logeshlodi.junit5.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** One line in a shopping cart. Money uses {@link BigDecimal}, never {@code double}. */
public record Item(String name, BigDecimal unitPrice, int quantity) {

    public Item {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(unitPrice, "unitPrice");
        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException("unitPrice must not be negative");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
    }

    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
