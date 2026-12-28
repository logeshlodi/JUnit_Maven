package io.github.logeshlodi.junit5.lesson21_custom_conditions_templates;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;

/**
 * The custom condition in use. With no {@code -Dtest.env} the environment is {@code local}, so the first
 * test runs and the second is reported as skipped with the reason from the condition.
 * The bodies only record that they ran: the lesson is the condition. Lesson 22 runs this class
 * through the Launcher API and the Engine Test Kit in each environment and checks the counts.
 */
class EnvironmentConditionTest {

    @Test
    @EnabledOnTestEnvironment({"local", "ci"})
    void runsOnALaptopAndInCi(TestReporter reporter) {
        reporter.publishEntry("ran", "laptop or CI check");
    }

    @Test
    @EnabledOnTestEnvironment("production-like")
    void runsOnlyAgainstTheProductionLikeEnvironment(TestReporter reporter) {
        reporter.publishEntry("ran", "production-like check");
    }
}
