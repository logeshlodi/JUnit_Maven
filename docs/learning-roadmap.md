# Learning roadmap

Work through the topics in order. Each one is a package under
`src/test/java/io/github/logeshlodi/junit5`; its `package-info.java` says what it teaches.
For each topic: read the test, run it (`./mvnw test -Dtest=ClassName`), break it on purpose to see
the failure message, then answer the topic's questions in [interview-prep.md](interview-prep.md).

Brand new to testing? Do the [beginner kit](learning/start-here.md) first: [chapter 0](learning/00-start-from-zero.md)
and the [cricket match worked example](learning/worked-example-cricket.md) (`lesson00_cricket_worked_example`).
Each stage below has a plain-English chapter in [docs/learning](learning/README.md).

## Stage 1: foundations (day 1)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 0 | Setup | README "Prerequisites", [setup-and-troubleshooting.md](setup-and-troubleshooting.md) | build with `./mvnw verify` and run a test from the IDE |
| 1 | Basics | `lesson01_basics/GreeterTest`, `CalculatorTest` | write an Arrange-Act-Assert test and run one class or method |
| 2 | Assertions | `lesson02_assertions/JupiterAssertionsTest`, `AssertJAssertionsTest` | pick the right assertion, group checks, test exceptions |
| 3 | Lifecycle | `lesson03_lifecycle/LifecycleTest`, `PerClassLifecycleTest`, `LoginLifecycleTest` ([more ways](laptop-files.md)) | explain the order of lifecycle methods and why each test gets a new instance |
| 4 | Display names | `lesson04_display_names` | make reports readable |

## Stage 2: controlling what runs (day 2)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 5 | Conditions and assumptions | `lesson05_conditions` | skip with a reason instead of failing |
| 6 | Tags | `lesson06_tags/TaggedTest`, `Smoke` | run smoke or regression sets from Maven and CI |
| 12 | Order | `lesson12_order/OrderedStepsTest` | order steps when a flow needs it, and say why unit tests should not |
| 15 | Suites | `lesson15_suites` | group tests across classes, and compare suites with tags |

## Stage 3: many cases, little code (day 3)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 7 | Parameterized | `lesson07_parameterized/ParameterizedExamplesTest`, `CustomSourcesTest` | drive tests from values, CSV, files and methods |
| 8 | Nested | `lesson08_nested/ShoppingCartTest` | structure tests as given/when scenarios |
| 9 | Repeated | `lesson09_repeated` | repeat a test and use the repetition number |
| 10 | Dynamic | `lesson10_dynamic` | generate tests at run time, and know when not to |
| 11 | Timeouts | `lesson11_timeouts` | guard against hangs |

## Stage 4: framework skills (days 4 and 5)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 13 | Extensions | `lesson13_extensions` | write a callback extension, a parameter resolver and a watcher |
| 14 | Parallel | `lesson14_parallel`, `junit-platform.properties` | switch on parallel runs safely |
| 16 | Mocking | `lesson16_mocking` | isolate a class from its dependencies with Mockito |
| 17 | Selenium | `lesson17_selenium` | build browser tests with an extension, page objects and explicit waits |
| 18 | Remote Grid | `lesson18_remote_grid` (incl. `RemoteBrowserDesiredCapabilitiesTest`, [more ways](laptop-files.md)), `docker-compose.yml` | run the same tests on a Grid or a cloud provider |
| 19 | JUnit 4 migration | `lesson19_junit4_migration` | read JUnit 4 code and move it to Jupiter |

## Stage 5: inside the framework (day 6)

| # | Topic | Classes | You can now... |
| --- | --- | --- | --- |
| 20 | Parameterized classes | `lesson20_parameterized_classes/CountryTaxClassTest`, `MoneyFieldInjectionTest`, `MoneyConverter` | run a whole class per data row, inject through the constructor or `@Parameter` fields, convert text to your own types |
| 21 | Conditions and templates | `lesson21_custom_conditions_templates/EnabledOnTestEnvironment`, `TestEnvironmentCondition`, `CardNetworkContexts` | give a team rule its own annotation, and run one test per context with its own name and parameters |
| 22 | Launcher API | `lesson22_launcher_api/ProgrammaticRunner`, `ResultCollector`, `EngineTestKitTest` | start JUnit from code, listen to every result, and test an extension with the Engine Test Kit |
| 25 | Mutation testing | `lesson25_mutation_testing`, [mutation-testing.md](mutation-testing.md) | find out whether your tests notice a bug, and write the test that was missing |
| 26 | Testcontainers | `lesson26_testcontainers/PostgresPaymentRepositoryTest`, `SharedPostgres`, [testcontainers.md](testcontainers.md) | test database code against a real PostgreSQL in Docker, keep tests independent, and skip cleanly without Docker |

## JUnit 4 to JUnit Jupiter

| JUnit 4 | JUnit Jupiter (5 and 6) | Example here |
| --- | --- | --- |
| `org.junit.Test` | `org.junit.jupiter.api.Test` | `lesson01_basics/GreeterTest` |
| `public` class and methods | package-private is fine | every Jupiter test |
| `@Before`, `@After` | `@BeforeEach`, `@AfterEach` | `lesson03_lifecycle` |
| `@BeforeClass`, `@AfterClass` | `@BeforeAll`, `@AfterAll` | `lesson03_lifecycle` |
| `@Ignore` | `@Disabled` | `lesson05_conditions` |
| `Assert.assertEquals("msg", expected, actual)` | `Assertions.assertEquals(expected, actual, "msg")` | `lesson02_assertions` |
| `@Test(expected = X.class)`, `ExpectedException` | `assertThrows(X.class, ...)` | `lesson02_assertions` |
| `@Test(timeout = 100)`, `Timeout` rule | `@Timeout`, `assertTimeout` | `lesson11_timeouts` |
| `Assume` | `Assumptions` | `lesson05_conditions/AssumptionsTest` |
| `@Category` | `@Tag` | `lesson06_tags` |
| `@RunWith(Parameterized.class)` | `@ParameterizedTest` + sources | `lesson07_parameterized`, `t19/ParameterizedJUnit4Test` |
| `@RunWith(Suite.class)` | `@Suite` (junit-platform-suite) | `lesson15_suites` |
| `@FixMethodOrder` | `@TestMethodOrder` | `lesson12_order` |
| `TemporaryFolder` rule | `@TempDir` | `lesson13_extensions` |
| `TestName` rule | `TestInfo` parameter | `lesson03_lifecycle` |
| `@RunWith(MockitoJUnitRunner.class)` | `@ExtendWith(MockitoExtension.class)` | `lesson16_mocking` |
| Runners and rules | Extensions (`@ExtendWith`, `@RegisterExtension`) | `lesson13_extensions`, `lesson17_selenium/support` |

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
