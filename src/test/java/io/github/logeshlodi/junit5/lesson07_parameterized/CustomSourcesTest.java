package io.github.logeshlodi.junit5.lesson07_parameterized;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.aggregator.AggregateWith;
import org.junit.jupiter.params.aggregator.ArgumentsAccessor;
import org.junit.jupiter.params.aggregator.ArgumentsAggregator;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.support.ParameterDeclarations;

import io.github.logeshlodi.junit5.domain.Item;

/**
 * Topic 7b: turning rows into objects, and writing your own source.
 *
 * <ul>
 *   <li>{@link ArgumentsAccessor}: read the row by position and type.</li>
 *   <li>{@link ArgumentsAggregator}: build a domain object from the row once, reuse it.</li>
 *   <li>{@link ArgumentsProvider}: generate rows in code, for example from a database or an API.</li>
 * </ul>
 */
class CustomSourcesTest {

    @ParameterizedTest
    @CsvSource({"Pen, 2.50, 4, 10.00", "Book, 12.00, 1, 12.00"})
    void accessor(ArgumentsAccessor row) {
        Item item = new Item(row.getString(0), row.get(1, BigDecimal.class), row.getInteger(2));
        assertEquals(row.get(3, BigDecimal.class), item.total());
    }

    @ParameterizedTest
    @CsvSource({"10.00, Pen, 2.50, 4", "12.00, Book, 12.00, 1"})
    void aggregator(BigDecimal expectedTotal, @AggregateWith(ItemAggregator.class) Item item) {
        // Plain parameters come first; an aggregated parameter is always last.
        assertEquals(expectedTotal, item.total());
    }

    @ParameterizedTest(name = "square of {0} is {1}")
    @ArgumentsSource(SquaresProvider.class)
    void customProvider(int number, int square) {
        assertEquals(square, number * number);
    }

    /** Reads columns 1 to 3 of the row as an {@link Item}. Must be a top-level or static nested class. */
    static class ItemAggregator implements ArgumentsAggregator {
        @Override
        public Item aggregateArguments(ArgumentsAccessor row, ParameterContext context) {
            return new Item(row.getString(1), row.get(2, BigDecimal.class), row.getInteger(3));
        }
    }

    static class SquaresProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ParameterDeclarations parameters,
                ExtensionContext context) {
            return Stream.of(1, 2, 3, 12).map(number -> Arguments.of(number, number * number));
        }
    }
}
