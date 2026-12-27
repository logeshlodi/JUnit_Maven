package io.github.logeshlodi.junit5.lesson13_extensions;

import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * A {@link ParameterResolver} injects values into test and lifecycle method parameters. JUnit's
 * own {@code TestInfo}, {@code TestReporter} and {@code @TempDir} work the same way, and so does
 * the {@code WebDriver} parameter in topic 17.
 */
public class RandomNumberResolver implements ParameterResolver {

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.isAnnotated(RandomNumber.class) && parameter.getParameter().getType() == int.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        int max = parameter.findAnnotation(RandomNumber.class).orElseThrow().max();
        return ThreadLocalRandom.current().nextInt(max + 1);
    }
}
