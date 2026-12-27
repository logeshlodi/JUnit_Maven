package io.github.logeshlodi.junit5.lesson19_junit4_migration;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import io.github.logeshlodi.junit5.Greeter;

/**
 * The same checks as {@code io.github.logeshlodi.junit5.lesson01_basics.GreeterTest}, written in JUnit 4.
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
public class GreeterJUnit4Test {

    @Test
    public void greetsByName() {
        assertEquals("message comes first in JUnit 4", "Hello, Logesh!", Greeter.greet("Logesh"));
    }

    @Test
    public void greetsWorldWhenBlank() {
        assertEquals("Hello, World!", Greeter.greet("  "));
    }
}
