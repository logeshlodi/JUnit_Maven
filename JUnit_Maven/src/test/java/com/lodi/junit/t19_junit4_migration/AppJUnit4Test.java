package com.lodi.junit.t19_junit4_migration;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.lodi.junit.App;

/**
 * The same checks as {@code com.lodi.junit.t01_basics.AppTest}, written in JUnit 4.
 *
 * <p>It runs on the JUnit Vintage engine next to the Jupiter tests. Compare the two files:
 * <ul>
 *   <li>{@code org.junit.Test} becomes {@code org.junit.jupiter.api.Test}.</li>
 *   <li>{@code org.junit.Assert} becomes {@code org.junit.jupiter.api.Assertions}; the
 *       optional message moves from the first argument to the last.</li>
 *   <li>JUnit 4 needs {@code public} classes and methods; Jupiter does not.</li>
 *   <li>JUnit 4 has no {@code @DisplayName}: the method name is the report name.</li>
 * </ul>
 */
public class AppJUnit4Test {

    @Test
    public void greetsByName() {
        assertEquals("message comes first in JUnit 4", "Hello, Logesh!", App.greet("Logesh"));
    }

    @Test
    public void greetsWorldWhenBlank() {
        assertEquals("Hello, World!", App.greet("  "));
    }
}
