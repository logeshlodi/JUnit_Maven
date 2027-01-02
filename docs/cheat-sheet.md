# JUnit cheat sheet

One page of the commands and code this repository uses. On Windows use `mvnw.cmd` instead of `./mvnw`.
New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw verify                                   # everything: compile, every test, coverage
./mvnw verify -Pno-browser                      # everything except the browser and Grid tests
./mvnw test -Dtest=CalculatorTest               # one class
./mvnw test -Dtest=CalculatorTest#addsTwoNumbers   # one method
./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson07_parameterized.**'   # one topic
./mvnw test -Dtest='%regex[.*lesson0[1-4]_.*]'  # a range of topics (step 1 of the learning order)
./mvnw test -Dgroups=cricket                    # the worked example
./mvnw test -Dgroups=smoke                      # or -Psmoke
./mvnw test -DexcludedGroups=slow               # everything except a tag
./mvnw test -Dgroups="regression & !slow"       # a tag expression
./mvnw test -Dtest=SmokeSuite                   # a suite
./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent   # in parallel
./mvnw test -Dgroups=ui -Dbrowser=firefox -Dheadless=false -Dpractice.site=local   # browser tests
docker compose up -d && SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote   # on a Grid
./mvnw test -Dgroups=docker                     # PostgreSQL and Kafka in Docker
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation   # mutation testing
./mvnw verify surefire-report:report-only       # HTML report in target/reports/surefire.html
```

## A test

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

@DisplayName("Strike rate")
class StrikeRateTest {
    @Test
    @DisplayName("64 off 58 is 110.3")
    void rohanIyer() {
        assertEquals("110.3", StrikeRate.of(64, 58).toString());   // expected first, actual second
    }
}
```

## Assertions

```java
assertEquals(expected, actual, "message");   assertNotEquals(a, b);
assertTrue(condition);  assertFalse(condition);  assertNull(x);  assertNotNull(x);
assertEquals(0.1, 0.3 - 0.2, 0.0001);                           // doubles need a delta
assertAll("after 32.1 overs", () -> assertEquals(...), () -> assertEquals(...));
IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Overs.parse("32.6"));
assertTimeout(Duration.ofSeconds(2), () -> slowCode());
// AssertJ
assertThat(total).isEqualByComparingTo("23.60");
assertThat(squad).hasSize(5).contains("Kabir Nair").doesNotContain("Imran Khan");
assertThatThrownBy(() -> Overs.parse("32.6")).isInstanceOf(IllegalArgumentException.class);
```

## Lifecycle, names, conditions

```java
@BeforeAll static void once() {}      @AfterAll static void end() {}
@BeforeEach void setUp() {}            @AfterEach void tearDown() {}
@TestInstance(TestInstance.Lifecycle.PER_CLASS)            // one object for all tests
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
@Disabled("reason or ticket")
@EnabledOnOs(OS.LINUX)   @EnabledForJreRange(min = JRE.JAVA_21)
@EnabledIfSystemProperty(named = "env", matches = "staging|prod")
assumeTrue(System.getenv("API_BASE_URL") != null, "API_BASE_URL not set");
@Tag("smoke")   @Timeout(2)   @TestMethodOrder(MethodOrderer.OrderAnnotation.class)   @Order(1)
```

## Many cases

```java
@ParameterizedTest(name = "{0}: {1} off {2} is {3}")
@CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
void matchesTheScorecard(String batter, int runs, int balls, String strikeRate) { }

@ParameterizedTest @ValueSource(strings = {"32.6", "thirty"})
@ParameterizedTest @CsvSource({"48.2, 290", "50, 300"})
@ParameterizedTest @MethodSource("cartLines")        // static Stream<Arguments> cartLines()
@ParameterizedTest @EnumSource(DayOfWeek.class)      @NullAndEmptySource

@Nested @DisplayName("Second innings") class SecondInnings { @BeforeEach void score() { } }
@RepeatedTest(value = 20, failureThreshold = 1)
@TestFactory Stream<DynamicTest> balls() { return list.stream().map(b -> dynamicTest(name, () -> {})); }
@ParameterizedClass @CsvSource({"IN, 0.18, 118.00"})  // the whole class per row
```

## Extensions and mocks

```java
@ExtendWith(TimingExtension.class)                    // BeforeTestExecutionCallback, AfterTestExecutionCallback
@RegisterExtension static MyExtension ext = new MyExtension();
void test(@TempDir Path folder, TestInfo info, TestReporter reporter) { }

@ExtendWith(MockitoExtension.class)
@Mock TaxRateProvider taxRates;
when(taxRates.rateFor("IN")).thenReturn(new BigDecimal("0.18"));
verify(taxRates).rateFor("IN");   verify(taxRates, never()).rateFor(anyString());
```

## Suites and running from code

```java
@Suite @SelectPackages("io.github.logeshlodi.junit5") @IncludeTags("smoke") public class SmokeSuite { }
Launcher launcher = LauncherFactory.create();                        // topic 22
EngineTestKit.engine("junit-jupiter").selectors(selectClass(X.class)).execute()
        .testEvents().assertStatistics(stats -> stats.skipped(1));
```

## Where things are

| Looking for | Path |
| --- | --- |
| Classes under test | `src/main/java/io/github/logeshlodi/junit5/domain/` |
| Tests, one package per topic | `src/test/java/io/github/logeshlodi/junit5/lessonNN_...` |
| Test data | `src/test/resources/data/` |
| JUnit settings | `src/test/resources/junit-platform.properties` |
| Browser start-up and practice site | `src/test/java/io/github/logeshlodi/junit5/lesson17_selenium/support/` |
| Reports | `target/surefire-reports/`, `target/reports/surefire.html`, `target/site/jacoco/index.html` |
| Screenshots of failed browser tests | `target/screenshots/` |
