package io.github.logeshlodi.junit5.domain;

import java.math.BigDecimal;

/**
 * Looks up the tax rate for a country. In a real system this calls a service or a database,
 * which is why the mocking examples replace it with a Mockito mock.
 */
public interface TaxRateProvider {

    /** Returns the rate as a fraction, for example {@code 0.18} for 18%. */
    BigDecimal rateFor(String countryCode);
}
