package io.github.logeshlodi.junit5.lesson28_property_based;

/** The Luhn (mod 10) check used by card numbers. */
final class CardNumbers {

    private CardNumbers() {
    }

    /** The digit to append to {@code partial} so that the whole number passes the Luhn check. */
    static int checkDigit(String partial) {
        int sum = luhnSum(partial + "0");
        return (10 - sum % 10) % 10;
    }

    static boolean isValid(String number) {
        if (number == null || number.length() < 2 || !number.chars().allMatch(Character::isDigit)) {
            return false;
        }
        return luhnSum(number) % 10 == 0;
    }

    private static int luhnSum(String digits) {
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int d = digits.charAt(digits.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
        }
        return sum;
    }
}
