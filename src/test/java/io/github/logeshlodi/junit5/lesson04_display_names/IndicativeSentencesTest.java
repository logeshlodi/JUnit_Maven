package io.github.logeshlodi.junit5.lesson04_display_names;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.IndicativeSentencesGeneration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 4b: {@code @IndicativeSentencesGeneration} joins class and method names into one
 * sentence, for example "A password, is valid with letters and digits.". It reads well with
 * {@code @Nested} classes (topic 8).
 */
@IndicativeSentencesGeneration(separator = ", ", generator = DisplayNameGenerator.ReplaceUnderscores.class)
class IndicativeSentencesTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @Nested
    class A_password {

        @Test
        void is_valid_with_upper_case_letters_and_digits() {
            assertTrue(policy.isValid("Secret123"));
        }

        @Test
        void is_rejected_when_it_is_too_short() {
            assertFalse(policy.isValid("Ab1"));
        }
    }
}
