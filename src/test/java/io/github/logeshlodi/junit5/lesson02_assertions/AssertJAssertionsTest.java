package io.github.logeshlodi.junit5.lesson02_assertions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.util.List;

import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.junit.jupiter.InjectSoftAssertions;
import org.assertj.core.api.junit.jupiter.SoftAssertionsExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import io.github.logeshlodi.junit5.domain.Calculator;
import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.PasswordPolicy;

/**
 * Topic 2b: AssertJ, the fluent assertion library most enterprise Java projects add to JUnit.
 *
 * <p>Why: {@code assertThat(actual).isEqualTo(expected)} reads left to right, the IDE suggests
 * the checks that fit the type, and failure messages describe the whole object. Soft
 * assertions collect every failure in a test before reporting, like {@code assertAll}.
 */
@ExtendWith(SoftAssertionsExtension.class)
class AssertJAssertionsTest {

    @InjectSoftAssertions
    private SoftAssertions softly;

    @Test
    void readsLikeASentence() {
        assertThat(new Calculator().add(2, 3)).isEqualTo(5).isPositive().isOdd();
        assertThat("Hello, Logesh!").startsWith("Hello").contains("Logesh").endsWith("!");
    }

    @Test
    void collectionsAndExtractedFields() {
        List<Item> cart = List.of(
                new Item("Pen", new BigDecimal("2.50"), 4),
                new Item("Book", new BigDecimal("12.00"), 1));

        assertThat(cart)
                .hasSize(2)
                .extracting(Item::name, Item::quantity)
                .containsExactly(tuple("Pen", 4), tuple("Book", 1));
    }

    @Test
    void exceptions() {
        assertThatThrownBy(() -> new Calculator().divide(1, 0))
                .isInstanceOf(ArithmeticException.class)
                .hasMessageContaining("zero");
    }

    @Test
    void softAssertionsReportEveryFailure() {
        PasswordPolicy policy = new PasswordPolicy();

        // Each line is checked even if an earlier one fails; the extension reports them all.
        softly.assertThat(policy.isValid("Secret123")).isTrue();
        softly.assertThat(policy.violations("short")).contains("at least 8 characters");
        softly.assertThat(policy.violations("with space 1A")).containsExactly("no spaces");
    }
}
