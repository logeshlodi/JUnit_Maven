package io.github.logeshlodi.junit5.lesson16_mocking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.ShoppingCart;
import io.github.logeshlodi.junit5.domain.TaxRateProvider;

/**
 * Topic 16: replace a dependency with a Mockito mock.
 *
 * <p>{@code ShoppingCart} needs a {@code TaxRateProvider}, which in real life calls a tax
 * service. A mock lets the test choose the answer ({@code when ... thenReturn}) and check the
 * call ({@code verify}), with no network. {@code MockitoExtension} creates the {@code @Mock}
 * fields and fails the test on stubbings that were never used (strict stubs), which catches
 * copy-and-paste set-up.
 *
 * <p>Mock what you do not own and cannot run quickly (services, clocks); use real objects for
 * simple values. Over-mocking tests the mocks, not the code.
 */
@ExtendWith(MockitoExtension.class)
class ShoppingCartMockitoTest {

    @Mock
    private TaxRateProvider taxRates;

    @Captor
    private ArgumentCaptor<String> country;

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart(taxRates);
        cart.add(new Item("Pen", new BigDecimal("10.00"), 2));
    }

    @Test
    void usesTheRateFromTheProvider() {
        when(taxRates.rateFor("IN")).thenReturn(new BigDecimal("0.18"));

        assertThat(cart.totalWithTax("IN")).isEqualByComparingTo("23.60");
        verify(taxRates).rateFor("IN");
    }

    @Test
    void capturesTheArgument() {
        when(taxRates.rateFor(anyString())).thenReturn(BigDecimal.ZERO);

        cart.totalWithTax("DE");

        verify(taxRates).rateFor(country.capture());
        assertThat(country.getValue()).isEqualTo("DE");
    }

    @Test
    void passesOnAFailingService() {
        when(taxRates.rateFor("XX")).thenThrow(new IllegalArgumentException("Unknown country XX"));

        assertThatThrownBy(() -> cart.totalWithTax("XX")).hasMessage("Unknown country XX");
    }

    @Test
    void doesNotCallTheServiceForAnEmptyCart() {
        ShoppingCart empty = new ShoppingCart(taxRates);

        assertThatThrownBy(() -> empty.totalWithTax("IN")).isInstanceOf(IllegalStateException.class);
        verify(taxRates, never()).rateFor(anyString());
    }
}
