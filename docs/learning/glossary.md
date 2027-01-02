# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons
where they help.

| Word | What it means |
| --- | --- |
| **Annotation** | A label that starts with `@`, such as `@Test`. It tells JUnit what a method or class is for. |
| **Argument converter** | Code that turns the text in a data row into your own type, such as `"12.50 INR"` into a `Money` object. |
| **Arrange, act, assert** | The three parts of a test: set things up, do the one action, check the result. |
| **Assertion** | The line that checks a result, such as `assertEquals("110.3", strikeRate)`. If it is wrong, the test fails. |
| **AssertJ** | A library of assertions that read like a sentence: `assertThat(total).isEqualTo("23.60")`. |
| **Assumption** | A check inside a test that skips the rest of it when something is not true, such as a missing address. |
| **Awaitility** | A library that waits for something to become true, checking again and again, instead of sleeping. |
| **BOM (bill of materials)** | A list in Maven that gives a family of libraries one version. `junit-bom` does this for JUnit. |
| **Build** | Compiling the code and running the tests, here with `./mvnw verify`. |
| **CI (continuous integration)** | A server that builds and tests every change automatically. Here it is GitHub Actions. |
| **Condition** | An annotation that decides before a test starts whether it runs, such as `@EnabledOnOs`. |
| **Consumer** | In Kafka, the program that reads events from a topic. |
| **Container (Docker)** | A small, throwaway computer with one program in it, such as PostgreSQL. |
| **Coverage** | Which lines of code ran during the tests. It does not say whether the tests checked them. |
| **CSV** | A plain text table: one row per line, values separated by commas. |
| **Data-driven testing** | One test method run once per row of data, such as one row per batter. |
| **Dead-letter topic** | A Kafka topic for messages that could not be read, kept with the reason. |
| **Dependency** | A library the project uses, listed in `pom.xml`, or an object your class talks to. |
| **Display name** | The name a test shows in the report, set with `@DisplayName`. |
| **Docker** | A program that runs containers on your machine. |
| **Dynamic test** | A test made while the run is going, by a `@TestFactory` method. |
| **Edge case** | An input at the limit of what is allowed, such as 0 balls faced or exactly 50 euros. |
| **Engine** | The part of the JUnit Platform that runs one kind of test: Jupiter, Vintage or jqwik. |
| **Engine Test Kit** | A JUnit module that runs tests inside a test, to check your own extension. |
| **Event** | A message that says something happened, such as "payment captured". |
| **Exception** | An error that Java throws when something goes wrong, such as `IllegalArgumentException`. |
| **Extension** | A class JUnit calls at set moments of a test: before, after, on failure, or to fill in a parameter. |
| **Flaky test** | A test that sometimes passes and sometimes fails with no code change. |
| **Grid (Selenium Grid)** | A server that runs browsers for tests on other machines or in Docker. |
| **Headless** | A browser running with no window on screen. CI servers run browsers this way. |
| **Jupiter** | The JUnit 5 and 6 way of writing tests: `org.junit.jupiter.api`. |
| **jqwik** | A library for property-based tests; a second engine on the JUnit Platform. |
| **JUnit** | The most used test framework for Java. It finds `@Test` methods, runs them and reports. |
| **JUnit Platform** | The part of JUnit that finds and starts tests, for Maven, IDEs and your own code. |
| **Kafka** | A system that passes events from producers to consumers through topics. |
| **Launcher** | The JUnit Platform's entry point for running tests from code. |
| **Lifecycle** | The order JUnit calls methods in: `@BeforeAll`, then `@BeforeEach`, `@Test`, `@AfterEach` for each test, then `@AfterAll`. |
| **Listener** | Code that hears about every test as it starts and finishes, such as `ResultCollector`. |
| **Locator** | How Selenium finds an element on a page: by id, CSS selector or XPath. |
| **Maven** | The build tool. `./mvnw` downloads the right version and runs it. |
| **Mock** | A stand-in object that answers what you tell it to and records how it was called. Made with Mockito. |
| **Mutant** | A copy of your code with one small change, made by PIT to test your tests. Killed if a test fails; survived if none does. |
| **Mutation testing** | Checking whether your tests notice small planted bugs. |
| **Nested test** | A test inside a `@Nested` class, grouped by situation, such as "second innings". |
| **Net run rate** | Runs scored per over minus runs given away per over. The tie-breaker on a points table. |
| **Offset** | In Kafka, the position of an event in a topic. A consumer saves it to carry on after a restart. |
| **Overs** | Groups of six legal balls. `32.4` means 32 overs and 4 balls, which is 196 balls. |
| **Page object** | A class for one web page, with its locators inside and a method per user action. |
| **Parallel run** | Running several tests at the same time, on several threads. |
| **Parameter resolver** | An extension that fills in a parameter of a test method, such as a random number or a browser. |
| **Parameterized test** | A test that runs once per row of data, marked `@ParameterizedTest`. |
| **PIT** | The mutation testing tool this repository uses. |
| **Producer** | In Kafka, the program that sends events to a topic. |
| **Property (property-based test)** | A rule that must hold for every input, tried on hundreds of made-up inputs. |
| **Report** | What a test run writes down: here `target/surefire-reports`, one file per class. |
| **Selenium** | A library that drives a real browser from code. |
| **Shrinking** | What jqwik does with a failing input: makes it smaller until it is the smallest that still fails. |
| **Skipped test** | A test that did not run, because a condition or an assumption said so. The report gives the reason. |
| **Smoke test** | A quick test of the most important things, run first. |
| **Soft assertion** | An assertion that records a failure and carries on, so one test reports every failed check. |
| **Strike rate** | Runs per 100 balls faced, to one decimal place. 64 off 58 is 110.3. |
| **Suite** | A class that lists which tests to run, marked `@Suite`. |
| **Surefire** | The Maven plugin that runs the tests and writes the XML reports. |
| **System property** | A setting passed with `-D` on the command line, such as `-Dbrowser=firefox`. |
| **Tag** | A label on a test, such as `@Tag("smoke")`, used to pick which tests run. |
| **Test case** | One thing to check: what to do, and what should happen. |
| **Test data** | The inputs and expected results a test uses, such as `cricket-batters.csv`. |
| **Test template** | A test that runs once per context given by a provider, marked `@TestTemplate`. |
| **Testcontainers** | A library that starts real services in Docker for tests and removes them afterwards. |
| **Timeout** | A limit on how long a test may run, set with `@Timeout`. |
| **Topic (Kafka)** | A named stream of events. |
| **Unit test** | A test of one small piece of code on its own, with no browser, database or network. |
| **Vintage** | The JUnit engine that runs old JUnit 4 tests on the JUnit Platform. |
| **Workflow** | A file in `.github/workflows` that tells GitHub Actions what to run. |
