package io.github.logeshlodi.junit5.lesson22_launcher_api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.junit5.lesson22_launcher_api.ProgrammaticRunner.Run;

/** Runs other lessons' classes through the Launcher API and checks what came back. */
class LauncherApiTest {

    private static final String LESSONS = "io.github.logeshlodi.junit5.";
    private static final String TEMPLATES = LESSONS + "lesson21_custom_conditions_templates.CardNetworkTemplateTest";
    private static final String CONDITIONS = LESSONS + "lesson21_custom_conditions_templates.EnvironmentConditionTest";
    private static final String TAGGED = LESSONS + "lesson06_tags.TaggedTest";

    @Test
    void countsTemplateInvocationsAsTests() {
        Run run = ProgrammaticRunner.run(null, "local", TEMPLATES);

        // two templates times four networks, plus one plain @Test
        assertThat(run.summary().getTestsSucceededCount()).isEqualTo(9);
        assertThat(run.summary().getTotalFailureCount()).isZero();
        assertThat(run.lines()).contains("SUCCESSFUL [3] American Express");
    }

    @Test
    void reportsTheReasonWhenTheCustomConditionSkipsATest() {
        Run run = ProgrammaticRunner.run(null, "local", CONDITIONS);

        assertThat(run.summary().getTestsSucceededCount()).isEqualTo(1);
        assertThat(run.summary().getTestsSkippedCount()).isEqualTo(1);
        assertThat(run.lines()).anySatisfy(line -> assertThat(line)
                .startsWith("SKIPPED runsOnlyAgainstTheProductionLikeEnvironment(TestReporter)")
                .contains("only for production-like; this is local"));
    }

    @Test
    void theConfigurationParameterSwitchesTheEnvironment() {
        Run run = ProgrammaticRunner.run(null, "production-like", CONDITIONS);

        // the same class, another environment: now the laptop test is the skipped one
        assertThat(run.summary().getTestsSucceededCount()).isEqualTo(1);
        assertThat(run.summary().getTestsSkippedCount()).isEqualTo(1);
        assertThat(run.lines()).anyMatch(line -> line.startsWith("SKIPPED runsOnALaptopAndInCi(TestReporter)"));
    }

    @Test
    void appliesATagFilterBeforeAnythingRuns() {
        Run all = ProgrammaticRunner.run(null, "local", TAGGED);
        Run smoke = ProgrammaticRunner.run("smoke", "local", TAGGED);

        assertThat(smoke.testsInPlan()).isPositive().isLessThan(all.testsInPlan());
        assertThat(smoke.printedSummary()).contains("tests successful");
    }
}
