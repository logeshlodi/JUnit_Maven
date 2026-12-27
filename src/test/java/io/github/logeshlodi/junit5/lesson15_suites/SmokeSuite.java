package io.github.logeshlodi.junit5.lesson15_suites;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Topic 15: a suite collects tests from many classes into one run.
 *
 * <p>Run it with {@code ./mvnw test -Dtest=SmokeSuite}. Surefire's default pattern
 * ({@code *Test}, {@code *Tests}, {@code Test*}) does not match the name "SmokeSuite", so a
 * normal {@code ./mvnw test} does not run these tests twice.
 *
 * <p>In JUnit 4 this was {@code @RunWith(Suite.class) @SuiteClasses({...})}; in TestNG a
 * testng.xml file. Tags (topic 6) often replace suites, because the selection lives on the test.
 */
@Suite
@SuiteDisplayName("Smoke tests from every topic")
@SelectPackages("io.github.logeshlodi.junit5")
@IncludeTags("smoke")
public class SmokeSuite {
}
