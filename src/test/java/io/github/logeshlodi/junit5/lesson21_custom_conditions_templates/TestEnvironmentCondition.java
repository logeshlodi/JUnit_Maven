package io.github.logeshlodi.junit5.lesson21_custom_conditions_templates;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

/**
 * Decides whether a test runs, before any of its lifecycle methods. JUnit's own {@code @EnabledIf…}
 * annotations work the same way; a custom one gives the team a name for its own rule.
 *
 * <p>The current environment is read from the {@code test.env} configuration parameter, which JUnit
 * also fills from a system property of the same name or from {@code junit-platform.properties}.
 */
public class TestEnvironmentCondition implements ExecutionCondition {

    static final String KEY = "test.env";
    static final String DEFAULT_ENVIRONMENT = "local";

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        Optional<EnabledOnTestEnvironment> annotation =
                AnnotationSupport.findAnnotation(context.getElement(), EnabledOnTestEnvironment.class);
        if (annotation.isEmpty()) {
            return ConditionEvaluationResult.enabled("no @EnabledOnTestEnvironment");
        }
        String current = context.getConfigurationParameter(KEY).orElse(DEFAULT_ENVIRONMENT);
        String[] allowed = annotation.get().value();
        return Arrays.asList(allowed).contains(current)
                ? ConditionEvaluationResult.enabled("runs in " + current)
                : ConditionEvaluationResult.disabled("only for " + String.join(", ", allowed) + "; this is " + current);
    }
}
