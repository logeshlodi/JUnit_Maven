package io.github.logeshlodi.junit5.domain;

/** What a delivery costs, in whole euros. Small on purpose: topic 25 uses it to test the tests. */
public class DeliveryFee {

    /**
     * Orders of 50 euros or more are delivered free. Smaller orders pay 5 euros, and express costs 3 more.
     *
     * @throws IllegalArgumentException when the order value is negative
     */
    public int feeFor(int orderValue, boolean express) {
        if (orderValue < 0) {
            throw new IllegalArgumentException("orderValue must not be negative");
        }
        int fee = orderValue >= 50 ? 0 : 5;
        if (express) {
            fee += 3;
        }
        return fee;
    }
}
