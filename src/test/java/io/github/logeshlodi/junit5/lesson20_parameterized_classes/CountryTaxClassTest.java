package io.github.logeshlodi.junit5.lesson20_parameterized_classes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.CsvSource;

import io.github.logeshlodi.junit5.domain.Item;
import io.github.logeshlodi.junit5.domain.ShoppingCart;
import io.github.logeshlodi.junit5.domain.TaxRateProvider;

/**
 * {@code @ParameterizedClass} with constructor injection: every {@code @Test} below runs once per CSV row,
 * so three tests times three countries gives nine results in the report.
 *
 * <p>Use it when several checks share the same inputs, for example one set of tests per country,
 * currency or user role. A {@code @ParameterizedTest} repeats one method; this repeats the whole class.
 */
@DisplayName("Cart totals per country")
@ParameterizedClass(name = "{0}: tax {1}")
@CsvSource({
        "IN, 0.18, 118.00",
        "GB, 0.20, 120.00",
        "SG, 0.09, 109.00"
})
class CountryTaxClassTest {

    private static final Map<String, BigDecimal> RATES = Map.of(
            "IN", new BigDecimal("0.18"),
            "GB", new BigDecimal("0.20"),
            "SG", new BigDecimal("0.09"));

    private final String country;
    private final BigDecimal rate;
    private final BigDecimal expectedTotal;

    private ShoppingCart cart;

    // The constructor gets one CSV row. A record class works too: its components are the parameters.
    CountryTaxClassTest(String country, BigDecimal rate, BigDecimal expectedTotal) {
        this.country = country;
        this.rate = rate;
        this.expectedTotal = expectedTotal;
    }

    @BeforeEach
    void newCart() {
        TaxRateProvider rates = RATES::get;
        cart = new ShoppingCart(rates);
    }

    @Test
    void theRateTableKnowsTheCountry() {
        assertThat(RATES).containsEntry(country, rate);
    }

    @Test
    void addsTheCountryTaxToTheSubtotal() {
        cart.add(new Item("Keyboard", new BigDecimal("100.00"), 1));

        assertThat(cart.totalWithTax(country)).isEqualByComparingTo(expectedTotal);
    }

    @Test
    void refusesATotalForAnEmptyCart() {
        assertThatThrownBy(() -> cart.totalWithTax(country))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cart is empty");
    }
}
