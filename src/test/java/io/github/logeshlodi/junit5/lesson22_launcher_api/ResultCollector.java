package io.github.logeshlodi.junit5.lesson22_launcher_api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;

/**
 * A listener that writes one line per test: passed, failed, aborted or skipped with its reason.
 * Reporters (Surefire XML, Allure, Extent, ReportPortal) plug in the same way, through this interface.
 */
class ResultCollector implements TestExecutionListener {

    private final List<String> lines = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void executionSkipped(TestIdentifier test, String reason) {
        if (test.isTest()) {
            lines.add("SKIPPED " + test.getDisplayName() + " (" + reason + ")");
        }
    }

    @Override
    public void executionFinished(TestIdentifier test, TestExecutionResult result) {
        if (test.isTest()) {
            lines.add(result.getStatus() + " " + test.getDisplayName());
        }
    }

    List<String> lines() {
        synchronized (lines) {
            return List.copyOf(lines);
        }
    }
}
