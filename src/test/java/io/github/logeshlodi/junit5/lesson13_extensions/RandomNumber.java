package io.github.logeshlodi.junit5.lesson13_extensions;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks an {@code int} test parameter that {@link RandomNumberResolver} should fill. */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface RandomNumber {

    int max() default 100;
}
