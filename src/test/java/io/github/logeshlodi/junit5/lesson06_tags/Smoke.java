package io.github.logeshlodi.junit5.lesson06_tags;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * A composed annotation: {@code @Smoke} means {@code @Test @Tag("smoke")}. Teams define a few of
 * these so a typo in a tag string cannot silently drop a test from a run.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("smoke")
@Test
public @interface Smoke {
}
