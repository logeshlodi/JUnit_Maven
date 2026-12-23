package com.lodi.junit.t01_basics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lodi.junit.App;

/**
 * The first JUnit Jupiter test.
 *
 * <p>Before: a JUnit 4 test that asserted {@code true}, so it could never fail and proved
 * nothing. Now each test checks one behaviour of {@link App#greet(String)}. The JUnit 4
 * version is kept in {@code com.lodi.junit.t19_junit4_migration.AppJUnit4Test} to compare.
 *
 * <p>Jupiter test classes and methods need not be {@code public}.
 */
class AppTest {

    @Test
    @Tag("smoke")
    @DisplayName("greets a person by name")
    void greetsByName() {
        assertEquals("Hello, Logesh!", App.greet("Logesh"));
    }

    @Test
    @DisplayName("greets the world when the name is blank")
    void greetsWorldWhenBlank() {
        assertEquals("Hello, World!", App.greet("  "));
    }

    @Test
    @DisplayName("greets the world when the name is null")
    void greetsWorldWhenNull() {
        assertEquals("Hello, World!", App.greet(null));
    }
}
