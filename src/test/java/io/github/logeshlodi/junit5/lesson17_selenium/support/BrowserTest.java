package io.github.logeshlodi.junit5.lesson17_selenium.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Put {@code @BrowserTest} on a class to get the {@link BrowserExtension} and the {@code ui}
 * tag in one line. Skip all browser tests with {@code ./mvnw verify -Pno-browser}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag("ui")
@ExtendWith(BrowserExtension.class)
public @interface BrowserTest {
}
