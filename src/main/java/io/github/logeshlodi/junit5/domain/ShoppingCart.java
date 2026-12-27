package io.github.logeshlodi.junit5.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** A cart that adds tax from a {@link TaxRateProvider}. Used by the nested and mocking examples. */
public class ShoppingCart {

    private final TaxRateProvider taxRates;
    private final List<Item> items = new ArrayList<>();

    public ShoppingCart(TaxRateProvider taxRates) {
        this.taxRates = Objects.requireNonNull(taxRates, "taxRates");
    }

    public void add(Item item) {
        items.add(Objects.requireNonNull(item, "item"));
    }

    public boolean remove(String name) {
        return items.removeIf(item -> item.name().equals(name));
    }

    public List<Item> items() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public BigDecimal subtotal() {
        return items.stream().map(Item::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Subtotal plus tax, rounded to 2 decimals.
     *
     * @throws IllegalStateException when the cart is empty
     */
    public BigDecimal totalWithTax(String countryCode) {
        if (items.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        BigDecimal subtotal = subtotal();
        BigDecimal tax = subtotal.multiply(taxRates.rateFor(countryCode));
        return subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
}
