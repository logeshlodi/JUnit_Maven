package io.github.logeshlodi.junit5.lesson21_custom_conditions_templates;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Runs a test or class only in the named test environments. The current one comes from the
 * {@code test.env} system property ({@code ./mvnw test -Dtest.env=staging}) and is {@code local}
 * when unset. The annotation carries the extension, so tests need no {@code @ExtendWith} of their own.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(TestEnvironmentCondition.class)
public @interface EnabledOnTestEnvironment {

    /** The environments the test may run in, for example {@code {"local", "staging"}}. */
    String[] value();
}
