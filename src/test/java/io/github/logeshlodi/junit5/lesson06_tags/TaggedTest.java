package io.github.logeshlodi.junit5.lesson06_tags;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 6: tags pick which tests run.
 *
 * <ul>
 *   <li>Only smoke tests: {@code ./mvnw test -Dgroups=smoke}</li>
 *   <li>Everything except slow: {@code ./mvnw test -DexcludedGroups=slow}</li>
 *   <li>Tag expressions: {@code -Dgroups="smoke & !slow"} or {@code "smoke | regression"}</li>
 * </ul>
 * The {@code smoke} profile in pom.xml does the same: {@code ./mvnw test -Psmoke}.
 */
@Tag("regression")
class TaggedTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @Smoke
    void validPasswordIsAccepted() {
        assertTrue(policy.isValid("Secret123"));
    }

    @Test
    @Tag("slow")
    void manyPasswordsAreChecked() {
        long valid = java.util.stream.IntStream.range(10_000, 60_000)
                .mapToObj(i -> "Secret" + i)
                .filter(policy::isValid)
                .count();
        assertEquals(50_000, valid);
    }
}
