package io.github.logeshlodi.junit5.lesson15_suites;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * A suite of named classes: {@code ./mvnw test -Dtest=BasicsSuite}. Classes are given by name
 * because the topic 1 test classes are package-private, as Jupiter allows.
 */
@Suite
@SelectClasses(names = {
    "io.github.logeshlodi.junit5.lesson01_basics.GreeterTest",
    "io.github.logeshlodi.junit5.lesson01_basics.CalculatorTest"
})
public class BasicsSuite {
}
