package io.github.logeshlodi.junit5.lesson22_launcher_api;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.platform.launcher.TagFilter.includeTags;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * Runs a set of test classes from plain Java. Useful for a small runner that picks tests from a
 * database or a feature flag, for a smoke check inside a deployment job, or to see how the
 * Platform works under Maven and the IDE.
 *
 * <p>Three steps: build a discovery request (selectors, filters, configuration), look at the test plan
 * if you want to, then execute it with listeners attached.
 */
final class ProgrammaticRunner {

    private ProgrammaticRunner() {
    }

    /** What one run produced: the summary counts, the per-test lines and the printed summary. */
    record Run(TestExecutionSummary summary, List<String> lines, String printedSummary, long testsInPlan) {
    }

    static Run run(String tagExpression, String environment, String... classNames) {
        LauncherDiscoveryRequestBuilder builder = LauncherDiscoveryRequestBuilder.request()
                // selectClass also takes a name, so the runner needs no compile-time link to the tests
                .selectors(Arrays.stream(classNames).map(name -> selectClass(name)).toList())
                .configurationParameter("test.env", environment)
                // a nested run inside this build: keep it simple and in order
                .configurationParameter("junit.jupiter.execution.parallel.enabled", "false");
        if (tagExpression != null) {
            builder.filters(includeTags(tagExpression));
        }
        LauncherDiscoveryRequest request = builder.build();

        Launcher launcher = LauncherFactory.create();
        TestPlan plan = launcher.discover(request);
        long testsInPlan = plan.countTestIdentifiers(test -> test.isTest());

        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        ResultCollector collector = new ResultCollector();
        launcher.execute(request, summary, collector);

        StringWriter printed = new StringWriter();
        summary.getSummary().printTo(new PrintWriter(printed));
        return new Run(summary.getSummary(), collector.lines(), printed.toString(), testsInPlan);
    }
}
