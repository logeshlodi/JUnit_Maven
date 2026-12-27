package io.github.logeshlodi.junit5.lesson01_basics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.Greeter;

/**
 * The first JUnit Jupiter test.
 *
 * <p>Before: a JUnit 4 test that asserted {@code true}, so it could never fail and proved
 * nothing. Now each test checks one behaviour of {@link Greeter#greet(String)}. The JUnit 4
 * version is kept in {@code io.github.logeshlodi.junit5.lesson19_junit4_migration.GreeterJUnit4Test} to compare.
 *
 * <p>Jupiter test classes and methods need not be {@code public}.
 */
class GreeterTest {

    @Test
    @Tag("smoke")
    @DisplayName("greets a person by name")
    void greetsByName() {
        assertEquals("Hello, Logesh!", Greeter.greet("Logesh"));
    }

    @Test
    @DisplayName("greets the world when the name is blank")
    void greetsWorldWhenBlank() {
        assertEquals("Hello, World!", Greeter.greet("  "));
    }

    @Test
    @DisplayName("greets the world when the name is null")
    void greetsWorldWhenNull() {
        assertEquals("Hello, World!", Greeter.greet(null));
    }
}
