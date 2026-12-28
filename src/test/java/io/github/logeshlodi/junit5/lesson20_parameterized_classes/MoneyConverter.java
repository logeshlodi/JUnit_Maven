package io.github.logeshlodi.junit5.lesson20_parameterized_classes;

import java.math.BigDecimal;

import org.junit.jupiter.params.converter.ArgumentConversionException;
import org.junit.jupiter.params.converter.TypedArgumentConverter;

/**
 * Turns text such as {@code "12.50 INR"} into a {@link Money}. JUnit already converts strings to
 * numbers, enums, dates and any type with a {@code valueOf(String)} method; write a converter for the rest.
 */
class MoneyConverter extends TypedArgumentConverter<String, Money> {

    MoneyConverter() {
        super(String.class, Money.class);
    }

    @Override
    protected Money convert(String source) {
        String[] parts = source == null ? new String[0] : source.trim().split("\\s+");
        if (parts.length != 2) {
            throw new ArgumentConversionException("Expected '<amount> <currency>', got '" + source + "'");
        }
        return new Money(new BigDecimal(parts[0]), parts[1]);
    }
}
