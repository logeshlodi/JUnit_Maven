package io.github.logeshlodi.junit5.lesson13_extensions;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;

/**
 * Topic 13: extensions, the JUnit Jupiter way to add behaviour to tests.
 *
 * <ul>
 *   <li>{@code @ExtendWith}: declare an extension class (here a timer and a result logger).</li>
 *   <li>{@code @RegisterExtension}: an extension in a field, when it needs configuration.</li>
 *   <li>Built-in parameters: {@code TestInfo}, {@code TestReporter}, {@code @TempDir}.</li>
 *   <li>{@code @AutoClose}: JUnit closes the field after the tests.</li>
 * </ul>
 */
@ExtendWith({TimingExtension.class, ResultLoggerExtension.class})
class ExtensionsTest {

    @RegisterExtension
    static final RandomNumberResolver RANDOM = new RandomNumberResolver();

    @AutoClose
    private final java.io.StringWriter log = new java.io.StringWriter();

    @Test
    void customParameterResolver(@RandomNumber(max = 6) int dieRoll) {
        assertThat(dieRoll).isBetween(0, 6);
    }

    @Test
    void builtInTestInfoAndReporter(TestInfo info, TestReporter reporter) {
        // TestReporter entries appear in the XML report and in IDE consoles.
        reporter.publishEntry("test", info.getDisplayName());
        assertThat(info.getTestMethod()).isPresent();
        log.write("ran " + info.getDisplayName());
    }

    @Test
    void tempDirIsCreatedAndDeletedForYou(@TempDir Path folder) throws IOException {
        // Replaces JUnit 4's TemporaryFolder rule: a fresh folder per test, removed afterwards.
        Path report = folder.resolve("report.txt");
        Files.write(report, List.of("line 1", "line 2"));

        assertThat(report).exists().hasContent("line 1\nline 2");
    }
}
