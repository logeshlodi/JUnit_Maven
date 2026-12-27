package io.github.logeshlodi.junit5.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks a password against simple rules. Many inputs, one expected result each: a good fit
 * for parameterized tests.
 */
public class PasswordPolicy {

    public static final int MIN_LENGTH = 8;

    /** Returns the broken rules, or an empty list when the password is valid. */
    public List<String> violations(String password) {
        List<String> broken = new ArrayList<>();
        if (password == null || password.isBlank()) {
            broken.add("must not be blank");
            return broken;
        }
        if (password.length() < MIN_LENGTH) {
            broken.add("at least " + MIN_LENGTH + " characters");
        }
        if (password.chars().noneMatch(Character::isUpperCase)) {
            broken.add("an upper-case letter");
        }
        if (password.chars().noneMatch(Character::isDigit)) {
            broken.add("a digit");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            broken.add("no spaces");
        }
        return broken;
    }

    public boolean isValid(String password) {
        return violations(password).isEmpty();
    }
}
