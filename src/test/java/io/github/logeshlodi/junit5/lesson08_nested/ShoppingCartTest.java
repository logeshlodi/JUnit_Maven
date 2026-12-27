package io.github.logeshlodi.junit5.lesson08_nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.ShoppingCart;

/**
 * Topic 8: {@code @Nested} classes group tests by situation (given an empty cart, given a cart
 * with items). The outer {@code @BeforeEach} runs first, then the inner one, so each level adds
 * a little set-up. The report shows a tree that reads like a specification.
 *
 * <p>Nested classes must not be {@code static}; that is how they reach the outer fields.
 */
@DisplayName("Shopping cart")
class ShoppingCartTest {

    /** 18% tax for every country: a hand-written stub (topic 16 shows a Mockito mock instead). */
    private ShoppingCart cart;

    @BeforeEach
    void newCart() {
        cart = new ShoppingCart(country -> new BigDecimal("0.18"));
    }

    @Nested
    @DisplayName("when empty")
    class WhenEmpty {

        @Test
        @DisplayName("has no items and a zero subtotal")
        void isEmpty() {
            assertThat(cart.isEmpty()).isTrue();
            assertThat(cart.subtotal()).isZero();
        }

        @Test
        @DisplayName("refuses to compute a total")
        void refusesTotal() {
            assertThrows(IllegalStateException.class, () -> cart.totalWithTax("IN"));
        }
    }

    @Nested
    @DisplayName("after adding a pen and a book")
    class WithItems {

        @BeforeEach
        void addItems() {
            cart.add(new Item("Pen", new BigDecimal("2.50"), 4));
            cart.add(new Item("Book", new BigDecimal("12.00"), 1));
        }

        @Test
        @DisplayName("sums the lines")
        void subtotal() {
            assertThat(cart.subtotal()).isEqualByComparingTo("22.00");
        }

        @Test
        @DisplayName("adds 18% tax, rounded to 2 decimals")
        void totalWithTax() {
            assertThat(cart.totalWithTax("IN")).isEqualByComparingTo("25.96");
        }

        @Nested
        @DisplayName("and removing the pen")
        class AfterRemovingThePen {

            @BeforeEach
            void removePen() {
                cart.remove("Pen");
            }

            @Test
            @DisplayName("keeps only the book")
            void onlyBookLeft() {
                assertThat(cart.items()).extracting(Item::name).containsExactly("Book");
            }
        }
    }
}
