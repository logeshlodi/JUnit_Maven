package io.github.logeshlodi.junit5.lesson19_junit4_migration;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * JUnit 4's {@code Parameterized} runner: data in a static method, passed to the constructor,
 * one data set per class. Compare with {@code lesson07_parameterized.ParameterizedExamplesTest#csvSource},
 * where the data sits next to the one method that uses it.
 */
@RunWith(Parameterized.class)
public class ParameterizedJUnit4Test {

    private final int first;
    private final int second;
    private final int expectedSum;

    public ParameterizedJUnit4Test(int first, int second, int expectedSum) {
        this.first = first;
        this.second = second;
        this.expectedSum = expectedSum;
    }

    @Parameters(name = "{0} + {1} = {2}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {{1, 1, 2}, {-5, 5, 0}, {40, 2, 42}});
    }

    @Test
    public void adds() {
        assertEquals(expectedSum, new Calculator().add(first, second));
    }
}
