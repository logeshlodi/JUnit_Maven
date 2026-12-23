package com.lodi.junit.t19_junit4_migration;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import com.lodi.junit.domain.Calculator;

/**
 * JUnit 4's {@code Parameterized} runner: data in a static method, passed to the constructor,
 * one data set per class. Compare with {@code t07_parameterized.ParameterizedExamplesTest#csvSource},
 * where the data sits next to the one method that uses it.
 */
@RunWith(Parameterized.class)
public class ParameterizedJUnit4Test {

    private final int a;
    private final int b;
    private final int expectedSum;

    public ParameterizedJUnit4Test(int a, int b, int expectedSum) {
        this.a = a;
        this.b = b;
        this.expectedSum = expectedSum;
    }

    @Parameters(name = "{0} + {1} = {2}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {{1, 1, 2}, {-5, 5, 0}, {40, 2, 42}});
    }

    @Test
    public void adds() {
        assertEquals(expectedSum, new Calculator().add(a, b));
    }
}
