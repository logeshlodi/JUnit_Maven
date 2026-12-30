package io.github.logeshlodi.junit5.lesson28_property_based;

/** A prepaid card balance: credits always apply, a debit is refused when the balance is too low. */
final class Ledger {

    private long balance;
    private int refused;

    /** Positive amounts are credits, negative amounts debits. Returns false when a debit is refused. */
    boolean apply(long amount) {
        if (amount < 0 && balance + amount < 0) {
            refused++;
            return false;
        }
        balance += amount;
        return true;
    }

    long balance() {
        return balance;
    }

    int refused() {
        return refused;
    }
}
