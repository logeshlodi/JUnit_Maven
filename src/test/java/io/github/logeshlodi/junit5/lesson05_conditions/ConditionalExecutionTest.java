package io.github.logeshlodi.junit5.lesson05_conditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.condition.OS;

/**
 * Topic 5: run a test only where it makes sense.
 *
 * <p>A condition is decided <em>before</em> the test runs and shows the test as skipped with
 * the reason. Use it for facts about the machine (OS, Java version, a system property). For
 * facts you only learn inside the test, use assumptions ({@link AssumptionsTest}).
 */
class ConditionalExecutionTest {

    @Test
    @Disabled("Shows how a skipped test looks in the report; always give a reason or a ticket")
    void disabledWithAReason() {
        throw new AssertionError("never runs");
    }

    @Test
    @EnabledOnOs({OS.LINUX, OS.MAC})
    void onlyOnUnixLikeSystems() {
        assertTrue(File.separator.equals("/"));
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void onlyOnWindows() {
        assertTrue(File.separator.equals("\\"));
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21)
    void onlyOnJava21OrNewer() {
        assertTrue(Runtime.version().feature() >= 21);
    }

    @Test
    @EnabledIfSystemProperty(named = "env", matches = "staging|prod")
    void onlyWhenEnvIsStagingOrProd() {
        // Run with: ./mvnw test -Denv=staging -Dtest=ConditionalExecutionTest
        assertTrue(System.getProperty("env").matches("staging|prod"));
    }

    @Test
    @DisabledIfEnvironmentVariable(named = "CI", matches = "true")
    void skippedOnCiServers() {
        // GitHub Actions, GitLab and most CI servers set CI=true.
        assertTrue(true, "a check that only makes sense on a developer machine");
    }

    @Test
    @EnabledIf("hasAtLeastTwoProcessors")
    void enabledByACustomMethod() {
        assertTrue(Runtime.getRuntime().availableProcessors() >= 2);
    }

    static boolean hasAtLeastTwoProcessors() {
        return Runtime.getRuntime().availableProcessors() >= 2;
    }
}
