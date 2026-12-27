package io.github.logeshlodi.junit5.lesson19_junit4_migration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.rules.TestName;
import org.junit.rules.Timeout;

import io.github.logeshlodi.junit5.domain.Calculator;

/**
 * JUnit 4 rules and their Jupiter replacements.
 *
 * <table>
 *   <caption>Rule to Jupiter</caption>
 *   <tr><th>JUnit 4</th><th>Jupiter</th><th>Example</th></tr>
 *   <tr><td>{@code TemporaryFolder}</td><td>{@code @TempDir}</td><td>t13 ExtensionsTest</td></tr>
 *   <tr><td>{@code Timeout}</td><td>{@code @Timeout}</td><td>t11 TimeoutsTest</td></tr>
 *   <tr><td>{@code TestName}</td><td>{@code TestInfo} parameter</td><td>t03 LifecycleTest</td></tr>
 *   <tr><td>{@code ExpectedException}, {@code @Test(expected=...)}</td><td>{@code assertThrows}</td><td>t02 JupiterAssertionsTest</td></tr>
 *   <tr><td>{@code @RunWith}, custom rules</td><td>{@code @ExtendWith}</td><td>t13, t17</td></tr>
 * </table>
 */
public class RulesJUnit4Test {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Rule
    public Timeout timeout = Timeout.seconds(5);

    @Rule
    public TestName name = new TestName();

    @Test
    public void temporaryFolder() throws IOException {
        File file = folder.newFile("notes.txt");
        assertTrue(file.exists());
    }

    @Test
    public void testName() {
        assertEquals("testName", name.getMethodName());
    }

    @Test
    public void exceptionsSinceJUnit413() {
        // JUnit 4.13 added assertThrows; older code used @Test(expected = ...) or ExpectedException.
        assertThrows(ArithmeticException.class, () -> new Calculator().divide(1, 0));
    }
}
