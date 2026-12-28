package io.github.logeshlodi.junit5.lesson22_launcher_api;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.platform.testkit.engine.EventConditions.event;
import static org.junit.platform.testkit.engine.EventConditions.skippedWithReason;
import static org.junit.platform.testkit.engine.EventConditions.test;

import org.junit.jupiter.api.Test;
import org.junit.platform.testkit.engine.EngineTestKit;

/**
 * The Engine Test Kit runs one engine in memory and lets you assert on its events. It is the
 * recommended way to test an extension you wrote: here, that the condition from lesson 21 skips
 * exactly the right test with the right reason, in each environment.
 */
class EngineTestKitTest {

    private static final String CONDITIONS =
            "io.github.logeshlodi.junit5.lesson21_custom_conditions_templates.EnvironmentConditionTest";

    @Test
    void skipsTheProductionLikeTestOnALaptop() {
        EngineTestKit.engine("junit-jupiter")
                .selectors(selectClass(CONDITIONS))
                .configurationParameter("test.env", "local")
                .execute()
                .testEvents()
                .assertStatistics(stats -> stats.skipped(1).started(1).succeeded(1).failed(0))
                .assertThatEvents()
                .haveExactly(1, event(test("runsOnlyAgainstTheProductionLikeEnvironment"),
                        skippedWithReason(reason -> reason.contains("this is local"))));
    }

    @Test
    void skipsTheLaptopTestInTheProductionLikeEnvironment() {
        EngineTestKit.engine("junit-jupiter")
                .selectors(selectClass(CONDITIONS))
                .configurationParameter("test.env", "production-like")
                .execute()
                .testEvents()
                .assertThatEvents()
                .haveExactly(1, event(test("runsOnALaptopAndInCi"),
                        skippedWithReason("only for local, ci; this is production-like")));
    }
}
