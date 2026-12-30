package io.github.logeshlodi.junit5.lesson28_property_based;

/**
 * Splits an amount in minor units (paise, cents) into instalments. The first instalments take the
 * remainder, so 1000 in 3 parts is 334, 333, 333: nothing is lost and nothing is invented.
 */
final class Instalments {

    private Instalments() {
    }

    static long[] split(long totalMinor, int parts) {
        if (parts < 1) {
            throw new IllegalArgumentException("parts must be at least 1");
        }
        if (totalMinor < 0) {
            throw new IllegalArgumentException("total must not be negative");
        }
        long base = totalMinor / parts;
        long remainder = totalMinor % parts;
        long[] result = new long[parts];
        for (int i = 0; i < parts; i++) {
            result[i] = base + (i < remainder ? 1 : 0);
        }
        return result;
    }
}
