# Learning roadmap

Work through the topics in order. Each one is a package under
`src/test/java/com/lodi/junit`; its `package-info.java` says what it teaches.
For each topic: read the test, run it (`./mvnw test -Dtest=ClassName`), break it on purpose to see
the failure message, then answer the topic's questions in [INTERVIEW-PREP.md](INTERVIEW-PREP.md).

## Stage 1: foundations (day 1)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 0 | Setup | README "Prerequisites", [SETUP-AND-TROUBLESHOOTING.md](SETUP-AND-TROUBLESHOOTING.md) | build with `./mvnw verify` and run a test from the IDE |
| 1 | Basics | `t01_basics/AppTest`, `CalculatorTest` | write an Arrange-Act-Assert test and run one class or method |
| 2 | Assertions | `t02_assertions/JupiterAssertionsTest`, `AssertJAssertionsTest` | pick the right assertion, group checks, test exceptions |
| 3 | Lifecycle | `t03_lifecycle/LifecycleTest`, `PerClassLifecycleTest`, `LoginTests` ([more ways](LAPTOP-EXAMPLES.md)) | explain the order of lifecycle methods and why each test gets a new instance |
| 4 | Display names | `t04_display_names` | make reports readable |

## Stage 2: controlling what runs (day 2)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 5 | Conditions and assumptions | `t05_conditions` | skip with a reason instead of failing |
| 6 | Tags | `t06_tags/TaggedTest`, `Smoke` | run smoke or regression sets from Maven and CI |
| 12 | Order | `t12_order/OrderedStepsTest` | order steps when a flow needs it, and say why unit tests should not |
| 15 | Suites | `t15_suites` | group tests across classes, and compare suites with tags |

## Stage 3: many cases, little code (day 3)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 7 | Parameterized | `t07_parameterized/ParameterizedExamplesTest`, `CustomSourcesTest` | drive tests from values, CSV, files and methods |
| 8 | Nested | `t08_nested/ShoppingCartTest` | structure tests as given/when scenarios |
| 9 | Repeated | `t09_repeated` | repeat a test and use the repetition number |
| 10 | Dynamic | `t10_dynamic` | generate tests at run time, and know when not to |
| 11 | Timeouts | `t11_timeouts` | guard against hangs |

## Stage 4: framework skills (days 4 and 5)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 13 | Extensions | `t13_extensions` | write a callback extension, a parameter resolver and a watcher |
| 14 | Parallel | `t14_parallel`, `junit-platform.properties` | switch on parallel runs safely |
| 16 | Mocking | `t16_mocking` | isolate a class from its dependencies with Mockito |
| 17 | Selenium | `t17_selenium` | build browser tests with an extension, page objects and explicit waits |
| 18 | Remote Grid | `t18_remote_grid` (incl. `RemoteBrowserDesiredCapabilitiesTest`, [more ways](LAPTOP-EXAMPLES.md)), `docker-compose.yml` | run the same tests on a Grid or a cloud provider |
| 19 | JUnit 4 migration | `t19_junit4_migration` | read JUnit 4 code and move it to Jupiter |

## JUnit 4 to JUnit Jupiter

| JUnit 4 | JUnit Jupiter (5 and 6) | Example here |
| --- | --- | --- |
| `org.junit.Test` | `org.junit.jupiter.api.Test` | `t01_basics/AppTest` |
| `public` class and methods | package-private is fine | every Jupiter test |
| `@Before`, `@After` | `@BeforeEach`, `@AfterEach` | `t03_lifecycle` |
| `@BeforeClass`, `@AfterClass` | `@BeforeAll`, `@AfterAll` | `t03_lifecycle` |
| `@Ignore` | `@Disabled` | `t05_conditions` |
| `Assert.assertEquals("msg", expected, actual)` | `Assertions.assertEquals(expected, actual, "msg")` | `t02_assertions` |
| `@Test(expected = X.class)`, `ExpectedException` | `assertThrows(X.class, ...)` | `t02_assertions` |
| `@Test(timeout = 100)`, `Timeout` rule | `@Timeout`, `assertTimeout` | `t11_timeouts` |
| `Assume` | `Assumptions` | `t05_conditions/AssumptionsTest` |
| `@Category` | `@Tag` | `t06_tags` |
| `@RunWith(Parameterized.class)` | `@ParameterizedTest` + sources | `t07_parameterized`, `t19/ParameterizedJUnit4Test` |
| `@RunWith(Suite.class)` | `@Suite` (junit-platform-suite) | `t15_suites` |
| `@FixMethodOrder` | `@TestMethodOrder` | `t12_order` |
| `TemporaryFolder` rule | `@TempDir` | `t13_extensions` |
| `TestName` rule | `TestInfo` parameter | `t03_lifecycle` |
| `@RunWith(MockitoJUnitRunner.class)` | `@ExtendWith(MockitoExtension.class)` | `t16_mocking` |
| Runners and rules | Extensions (`@ExtendWith`, `@RegisterExtension`) | `t13_extensions`, `t17_selenium/support` |

**How to migrate a real suite:** add the Vintage engine so old and new tests run in one build (this
repository does), convert class by class, starting with the simplest, run the suite after each step, and
remove Vintage and `junit:junit` when the last JUnit 4 test is gone. OpenRewrite's JUnit 4 to 5 recipe
does most mechanical changes. JUnit 6 deprecates Vintage, so plan the move rather than keeping both.

## JUnit 5 to JUnit 6

JUnit 6 (2025) keeps the Jupiter API, so tests written for JUnit 5 compile unchanged in almost every case.
It needs Java 17 or newer, gives all modules one version number, adds JSpecify nullness annotations,
and deprecates the Vintage engine. Read the [JUnit 6 release notes](https://docs.junit.org/6.0.0/release-notes/).

## What to learn next

1. REST API testing with REST Assured, using these same JUnit skills (see `RestAssuredLearnings`).
2. TestNG, to compare: groups, `dependsOnMethods`, `testng.xml`, data providers.
3. Cucumber with the JUnit Platform engine for BDD.
4. Testcontainers and WireMock for integration tests with real or simulated services.
5. Mutation testing (PIT) to see whether the tests catch real bugs.
