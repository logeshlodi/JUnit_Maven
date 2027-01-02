# Interview preparation

Questions come in three levels. Short answers follow each question; the code that proves the answer is
named in brackets. Practise by answering aloud first, then reading the code.

Official references: [JUnit User Guide](https://docs.junit.org/current/user-guide/),
[AssertJ](https://assertj.github.io/doc/), [Mockito](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html),
[Selenium documentation](https://www.selenium.dev/documentation/),
[Maven Surefire and JUnit 5 Platform](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html).

---

## How to explain this repo in an interview

**Two-minute answer**

"This is my JUnit learning repository. It started in 2021 as a Maven quickstart with one JUnit 4 test, and I
modernized it in December 2026. It now runs on Java 25, JUnit 6.1.3 (Jupiter, through the `junit-bom`),
AssertJ 3.27.7, Mockito 5.25.0 and Selenium 4.55.0, built with the Maven wrapper. It is laid out as 25
numbered topics, one test package per topic, from `lesson01_basics` to `lesson25_mutation_testing`, with the
classes under test in `src/main/java/.../domain`. Every example is a test, so `./mvnw verify` proves the whole
guide still works. In CI, GitHub Actions runs `verify` on Ubuntu and Windows, the browser tests again on
Firefox and Edge, the remote tests on a Selenium Grid container, PIT mutation testing, and a separate job on
the live practice sites. It shows that I write tests that are independent, readable and honest."

**Design choices and why**

- **`BrowserExtension` instead of a base class.** It resolves a `WebDriver` parameter, takes a screenshot in
  `afterTestExecution` and quits the browser in `afterEach`. Tests stay plain classes; the cost is
  learning the extension model first.
- **One browser per test.** Isolation makes parallel runs safe. The trade-off is a slower suite than a shared
  browser.
- **Local copies of the practice pages** in `src/test/resources/site`, chosen with `-Dpractice.site=local`.
  CI's fast jobs cannot fail because a public site is down; the `browser tests on live sites` job still checks
  the real pages, and it does not block pushes to main.
- **Settings in `junit-platform.properties`.** Parallel is enabled but `same_thread` by default, and a 2-minute
  default timeout stops a hung test. Parallel is opt in, so one shared resource cannot break the whole run.
- **PIT with `mutationThreshold` 100 on `DeliveryFee`** (topic 25). `WeakDeliveryFeeTest` and
  `StrongDeliveryFeeTest` have the same coverage, but only the strong one kills every mutant. It shows that
  coverage alone is not quality.

**One problem I solved**

- **Situation:** the old repo had one JUnit 4 test that ran Chrome 84 on CrossBrowserTesting, a retired cloud
  service. It failed with a `NullPointerException` on any machine without its two environment variables.
- **Task:** make every test run anywhere, and still keep a remote example.
- **Action:** I wrote `lesson18_remote_grid/RemoteBrowserTest`, which reads `SELENIUM_REMOTE_URL` and skips
  with `assumeTrue` and a clear reason when no Grid is set. The CI `remote` job starts `selenium/standalone-chrome`
  and fails if those tests were skipped.
- **Result:** the modernization report records 146 tests in CI on Ubuntu and Windows (139 pass, 7 skipped on
  purpose), and 2 of 2 remote tests pass against the Grid container.

**Follow-up questions to expect**

- *Why skip instead of fail when the Grid is missing?* A missing environment is not a product bug. The skip
  carries a reason, and the `remote` job fails if a skip happens where a Grid exists. [`RemoteBrowserTest`]
- *How do you run only the smoke tests?* `./mvnw test -Psmoke` or `-Dgroups=smoke`; tag expressions such as
  `"regression & !slow"` work too. [`lesson06_tags`, `pom.xml`]
- *How do you choose the browser?* `-Dbrowser=` or the `BROWSER` environment variable; a system property beats
  the variable. [`lesson17_selenium/support/Browser`]
- *Why does the browser start with the password manager off?* After a login with the public demo password,
  Chrome and Edge opened a "Change your password" dialog that could take the next click. [`Browser`, CHANGELOG]

**If they ask what you would improve**

- Pin the Docker image versions in `docker-compose.yml` and `ci.yml` (the report's high item).
- Add Allure or ExtentReports reporting, with the HTML report on GitHub Pages.
- Add an API topic with REST Assured and WireMock, and a Testcontainers example.

---

## 0. The worked example: a cricket match

**Beginner**
- *Walk me through one test you wrote.* "Chennai Chargers are 182 for 3 after 32 overs, chasing 251. In a
  `@Nested` group for the chase, `@BeforeEach` sets up that scoreboard. The test bowls a FOUR and checks the
  score, the overs, the batter's runs and who is on strike, all inside one `assertAll`, so every wrong value
  is reported." [`lesson00_cricket_worked_example/InningsTest`]
- *How do you test one rule with many rows of data?* A `@ParameterizedTest` with `@CsvFileSource` reads
  `data/cricket-batters.csv` and checks every batter's strike rate; each row is its own line in the report.
  [`StrikeRateTest`]

**Intermediate**
- *What would you test at the edges?* 0 runs off 0 balls (no division by zero), negative runs (refused, with
  the message checked by `assertThrows`), an over count such as `32.6` that no scoreboard shows, strike
  rotation on an odd number of runs and at the end of an over, and no balls once ten wickets have fallen.
  [`StrikeRateTest`, `NetRunRateTest`, `InningsTest`]
- *When would you use a `@TestFactory` instead of a parameterized test?* When each case depends on the one
  before, or is built while the run goes on: `OverByOverTest` makes one test per ball of an over, sharing one
  innings, and names each after the ball. [`OverByOverTest`]

---

## 1. Basics and assertions (topics 1, 2)

**Beginner**
- *What are the parts of JUnit 5/6?* The Platform (launches tests, used by Maven and IDEs), Jupiter (the
  API and engine for new tests) and Vintage (runs JUnit 3 and 4 tests). [pom.xml]
- *What does a good unit test look like?* Arrange, Act, Assert; one behaviour; a name that says the behaviour;
  fast and independent. [`lesson01_basics/CalculatorTest`]
- *Order of arguments in `assertEquals`?* Expected first, actual second, optional message last. Swapping them
  gives a misleading failure message.

**Intermediate**
- *`assertAll` vs several asserts?* `assertAll` runs every check and reports all failures together; separate
  asserts stop at the first failure. [`JupiterAssertionsTest#groupedAssertionsReportEveryFailureAtOnce`]
- *`assertThrows` vs `assertThrowsExactly`?* The first passes for subclasses too; the second only for that exact type.
- *How do you compare doubles?* With a delta: `assertEquals(0.333, actual, 0.001)`. For money, use `BigDecimal`.
- *Why AssertJ?* Fluent, discoverable, readable failure messages, rich checks on collections, exceptions,
  dates; soft assertions. [`AssertJAssertionsTest`]

**Advanced**
- *Hard vs soft assertions in UI tests?* Hard stops at the first broken step, which is right for a precondition;
  soft collects independent checks on one page (labels, prices) so one run shows every problem.
- *Why pass a `Supplier<String>` as the message?* It is only built if the assertion fails, which matters
  when the message is expensive.

**Common mistakes:** `assertTrue(a.equals(b))` (useless message), asserting nothing, catching exceptions with
`try/fail/catch` instead of `assertThrows`, several unrelated behaviours in one test.

---

## 2. Lifecycle (topic 3)

**Beginner**
- *Name the lifecycle annotations and their order.* `@BeforeAll` (once), then for each test `@BeforeEach`,
  `@Test`, `@AfterEach`, finally `@AfterAll` (once). [`lesson03_lifecycle/LifecycleTest`]
- *Why must `@BeforeAll` be static?* Because by default JUnit creates a new instance per test, so there is no
  instance yet when it runs.

**Intermediate**
- *What does `@TestInstance(PER_CLASS)` change?* One instance for all tests: `@BeforeAll` can be non-static and
  fields keep their values between tests. [`PerClassLifecycleTest`]
- *Where do you open and close a browser?* `@BeforeEach`/`@AfterEach`, or better an extension, so each test
  gets a clean browser. [`lesson17_selenium/support/BrowserExtension`]

**Advanced**
- *How do lifecycle methods behave with `@Nested` and inheritance?* Outer `@BeforeEach` runs before inner;
  superclass lifecycle methods run before subclass ones, unless overridden.

**Trade-off:** sharing an expensive fixture (`@BeforeAll`, PER_CLASS) makes the suite faster but tests can affect
each other. Share only read-only resources.

---

## 3. Organising and selecting tests (topics 4, 5, 6, 12, 15)

**Beginner**
- *How do you skip a test?* `@Disabled("reason or ticket")`. [`lesson05_conditions`]
- *How do you run only smoke tests?* Tag them and run `./mvnw test -Dgroups=smoke`. [`lesson06_tags`]

**Intermediate**
- *Condition vs assumption?* Conditions (`@EnabledOnOs`, `@EnabledIfSystemProperty`) are decided before the test;
  assumptions (`assumeTrue`) inside the test, for facts only known at run time. Both report the test as skipped.
- *How do you avoid typos in tags?* A composed annotation such as `@Smoke`. [`lesson06_tags/Smoke`]
- *Do JUnit tests run in a fixed order?* Deterministic but deliberately not obvious; choose an order with
  `@TestMethodOrder` only for step-by-step flows. [`lesson12_order`]

**Advanced**
- *Suites or tags?* Tags keep the selection on the test and work from the command line and CI; suites help when a
  team wants a named, versioned set. [`lesson15_suites`]
- *How do you name tests for a report a manager reads?* `@DisplayName`, a `DisplayNameGenerator`, or
  `@IndicativeSentencesGeneration` with `@Nested`. [`lesson04_display_names`]

**Real scenario:** "The nightly regression takes 3 hours; release checks need 10 minutes." Tag a smoke set
on the critical journeys, run it on every pull request, and run the full regression nightly.

---

## 4. Data-driven, nested, repeated and dynamic tests (topics 7 to 10)

**Beginner**
- *How do you run one test with several inputs?* `@ParameterizedTest` plus a source such as `@ValueSource`
  or `@CsvSource`. [`lesson07_parameterized/ParameterizedExamplesTest`]

**Intermediate**
- *Which source for which data?* Values: `@ValueSource`; rows: `@CsvSource`; a data file: `@CsvFileSource`;
  objects: `@MethodSource` or `@FieldSource`; generated data: a custom `ArgumentsProvider`. [`CustomSourcesTest`]
- *How do you turn a row into an object?* `ArgumentsAccessor` or an `ArgumentsAggregator`; aggregated
  parameters come last.
- *What is `@Nested` for?* Grouping tests by situation with shared set-up per level. [`lesson08_nested`]

**Advanced**
- *Parameterized vs dynamic tests?* Parameterized when the cases are known at compile time; `@TestFactory`
  when they are only known at run time. Dynamic tests do not get `@BeforeEach` around each case. [`lesson10_dynamic`]
- *How would you hunt a flaky test?* `@RepeatedTest(100, failureThreshold = 1)` locally, random method order,
  then fix the shared state or timing it reveals. [`lesson09_repeated`]
- *How does TestNG's `@DataProvider` compare?* Similar to `@MethodSource`; TestNG can run provider rows in parallel
  with `parallel = true`.

**Common mistakes:** huge CSV tables nobody can read; test data with real customer data; no display name
pattern, so the report shows `[1]`, `[2]`.

---

## 5. Timeouts and parallel execution (topics 11, 14)

**Intermediate**
- *`assertTimeout` vs `assertTimeoutPreemptively`?* The first waits for the code then fails if slow; the second
  aborts it, but runs it in another thread, which breaks `ThreadLocal` and transactions. [`lesson11_timeouts`]
- *How do you switch on parallel execution?* `junit.jupiter.execution.parallel.enabled=true` and a mode in
  `junit-platform.properties`; opt classes in with `@Execution(CONCURRENT)`. [`lesson14_parallel`]

**Advanced**
- *How do you keep parallel tests safe?* No shared mutable state, one browser per test, unique test data,
  `@ResourceLock` around shared resources, thread-safe extensions (state in the `ExtensionContext.Store`).
- *What limits parallel browser tests?* CPU and memory on the machine or Grid slots; measure, do not guess.

**Performance:** parallel runs cut wall time when tests wait on I/O (browsers, HTTP). CPU-bound unit tests gain little.

---

## 6. Extensions (topic 13)

**Intermediate**
- *What replaced runners and rules?* Extensions: callbacks (`BeforeEachCallback`...), `ParameterResolver`,
  `TestWatcher`, `TestExecutionExceptionHandler`, registered with `@ExtendWith` or `@RegisterExtension`. [`lesson13_extensions`]
- *Name built-in injected parameters.* `TestInfo`, `TestReporter`, `RepetitionInfo`, `@TempDir`.

**Advanced**
- *How do you take a screenshot when a UI test fails?* An extension with `AfterTestExecutionCallback` that checks
  `getExecutionException()` while the browser is still open. [`lesson17_selenium/support/BrowserExtension`]
- *Why keep extension state in the Store?* One extension instance serves many tests, possibly in parallel.
- *How do you share a resource across the whole run?* Put an `AutoCloseable` in the root context's store;
  JUnit closes it at the end. [`BrowserExtension#site`]

**Real scenario:** "Every test class extends `BaseTest`, and it grew to 2,000 lines." Split it into focused
extensions (driver, reporting, test data) that classes opt into with one annotation such as `@BrowserTest`.

---

## 7. Mocking (topic 16)

**Beginner**
- *Why mock?* To test a class without its slow or unavailable dependencies, and to choose their answers.

**Intermediate**
- *Mock vs stub vs spy?* A stub returns canned answers; a mock also lets you verify calls; a spy wraps a real
  object. [`lesson16_mocking`, `lesson08_nested` uses a hand-written stub]
- *What does strict stubbing catch?* Stubs the test never used, a sign of copy-and-paste set-up.

**Advanced**
- *Why does this repository load Mockito as a `-javaagent`?* Java 21+ warns about agents attached at run time and
  will block them; Mockito's inline mock maker needs an agent. [pom.xml, surefire `argLine`]
- *When not to mock?* Value objects, the class under test, and anything cheap and deterministic. Over-mocking
  tests the mocks.

---

## 8. Selenium with JUnit and Grid (topics 17, 18)

**Beginner**
- *Implicit vs explicit wait?* Implicit applies to every lookup; explicit (`WebDriverWait`) waits for one
  condition. Use explicit waits; never mix both. [`pages/DynamicLoadingPage`]
- *What is the Page Object Model?* A class per page that owns the locators and offers actions in the page's own
  words. [`pages/LoginPage`]

**Intermediate**
- *How do you choose the browser at run time?* A system property or environment variable read by a factory.
  [`support/Browser`]
- *Why did `System.setProperty("webdriver.chrome.driver", ...)` disappear?* Selenium Manager (4.6+) finds or
  downloads the driver.
- *Why a local practice site as well as the live one?* Public demo sites go offline, change or block bots, so the
  pull-request gate must be repeatable; a separate live job still proves the tests work on the real pages.
  [`support/PracticeSite`, `-Dpractice.site=local`]

**Advanced**
- *How do you run the same tests locally and on a Grid or cloud?* `RemoteWebDriver` with browser options and a
  URL from configuration; vendor options under a prefixed capability such as `bstack:options`. [`lesson18_remote_grid`]
- *Why `ChromeOptions` instead of `DesiredCapabilities`?* Type-safe and the documented Selenium 4 API.
- *How do you make browser tests reliable in CI?* Headless, fixed window size, explicit waits, isolated data,
  one browser per test, screenshots and logs as artifacts, retry only for known infrastructure failures.

**Security:** never put a cloud key in code or a URL in the repository; use CI secrets. Do not commit
screenshots that show personal data.

---

## 9. Maven, reports and CI

- *How does Maven find JUnit 5/6 tests?* Surefire 3 detects the JUnit Platform on the test classpath and runs
  every engine (Jupiter, Vintage, Suite).
- *Why the JUnit BOM?* One version for every JUnit artifact, so they never mismatch.
- *What is the Maven wrapper for?* Everyone and CI use the same Maven version without installing it.
- *Coverage: is 90% good?* Coverage shows what ran, not what was checked. Combine it with good assertions; mutation
  testing (PIT) measures that.
- *What is mutation testing?* A tool makes a small change in the code (a mutant) and runs the tests. If a test fails,
  the mutant is killed; if all pass, it survived and shows a missing check. See [mutation-testing.md](mutation-testing.md).
- *Why not run it on everything?* Each mutant runs tests again, so it is slow. Use it on important logic, in its own CI job.
- *How do CI servers show JUnit results?* They read the XML in `target/surefire-reports`.

---

## 10. JUnit 4 and migration (topic 19)

- *Main differences?* Packages, annotation names, assertion message position, public visibility, runners and
  rules replaced by extensions, one runner per class in JUnit 4 vs many extensions in Jupiter. [docs/learning-roadmap.md]
- *How do you migrate a large suite?* Add Vintage, convert in small steps (OpenRewrite helps), keep the build
  green, remove Vintage at the end.
- *Can JUnit 4 and Jupiter tests run in one build?* Yes, through the Vintage engine; this repository does.

---

## 11. Parameterized classes, conditions, templates and the Launcher (topics 20 to 22)

- *`@ParameterizedTest` or `@ParameterizedClass`?* The first repeats one method per argument set; the second
  repeats every test of the class, which suits a set of checks that share inputs (one block per country or role).
- *How does a class get its arguments?* Through the constructor (or record components), or through
  `@Parameter(index)` fields. `@BeforeParameterizedClassInvocation` runs once per argument set.
- *When do you write an `ArgumentConverter`?* When the text in a source is not a type JUnit converts by itself
  (numbers, enums, dates, anything with `valueOf(String)` or a one-`String` constructor). `TypedArgumentConverter`
  checks the types for you.
- *How do you write your own `@EnabledIf…`?* Implement `ExecutionCondition`, read the annotation with
  `AnnotationSupport.findAnnotation`, and put `@ExtendWith` on your annotation so tests only need the annotation.
- *What is a test template?* A `@TestTemplate` method runs once per `TestTemplateInvocationContext` that a provider
  returns; each context has its own display name and extensions. Parameterized and repeated tests are built on it.
- *How do IDEs and Maven start JUnit?* Through the Launcher API: a discovery request (selectors, filters,
  configuration parameters), a test plan, then execution with `TestExecutionListener`s. Reporters are listeners.
- *How do you test an extension you wrote?* With the Engine Test Kit: run one engine on a class in memory and
  assert on its events (started, skipped with a reason, succeeded, failed).

---

## JUnit vs TestNG (frequently asked)

| | JUnit Jupiter | TestNG |
| --- | --- | --- |
| Grouping | `@Tag`, tag expressions | `groups`, `testng.xml` |
| Data | many `@...Source` annotations | `@DataProvider` |
| Dependencies between tests | discouraged; `@Order` | `dependsOnMethods` |
| Parallel | properties file, `@Execution` | `parallel` attribute in `testng.xml` |
| Extension model | extensions | listeners |
| Ecosystem | default in Spring Boot, most Java projects | common in UI automation frameworks |

Either works; consistency in a codebase matters more than the choice.

## Best-practice checklist to quote

1. Tests are fast, independent, repeatable, self-checking and timely (FIRST).
2. One behaviour per test, readable name, Arrange-Act-Assert.
3. No sleeps, no shared mutable state, no order dependencies.
4. Configuration and secrets outside the code.
5. Fail with a clear message; skip with a reason.
