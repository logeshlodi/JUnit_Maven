# JUnit with Maven: from the first test to an enterprise setup

[![CI](https://github.com/logeshlodi/learn-junit5/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/learn-junit5/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-007396)
![JUnit 6.1](https://img.shields.io/badge/JUnit-6.1-25A162)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A learning repository for **JUnit** (JUnit Jupiter, the JUnit 6 programming model) built with **Maven**.
It walks through **25 numbered topics**, from Arrange-Act-Assert to extensions, parallel runs, Mockito,
Selenium page objects and a Selenium Grid, how to move a JUnit 4 suite to Jupiter, and then parameterized
classes, your own conditions and test templates, and running tests from code with the Launcher API.
Every example is a test that runs, so `./mvnw verify` proves the whole guide still works.

## New here? Start with the beginner kit

Never tested software, or never written Java? Go to **[Start here](docs/learning/start-here.md)**. It
picks a path for you (school student, fresher, manual tester, automation engineer) and tells you what
to skip for now.

| You want | Read |
| --- | --- |
| The order to learn in, step by step | [Learning order](docs/learning/README.md): Read, Run, Try and Check for each step |
| Your first real tests, explained slowly | [Worked example: a cricket match](docs/learning/worked-example-cricket.md) |
| Plain-English chapters with cricket comparisons | [Chapter 0: start from zero](docs/learning/00-start-from-zero.md) to [Chapter 6](docs/learning/06-stronger-tests-real-services.md) |
| Commands and code on one page | [Cheat sheet](docs/cheat-sheet.md) |
| Any word you do not know | [Glossary](docs/learning/glossary.md) |
| How the parts fit together | [Architecture](docs/architecture.md): three diagrams |
| What to improve next | [Enhancement plan](docs/enhancement-plan.md) |

## Learning objectives

- Write clear, independent tests with the Jupiter API and AssertJ.
- Control what runs: lifecycle methods, conditions, assumptions, tags, suites and order.
- Drive many inputs through one test with parameterized and dynamic tests.
- Extend JUnit with your own extensions instead of base classes.
- Run tests in parallel safely, and isolate dependencies with Mockito.
- Build maintainable browser tests: page objects, explicit waits, screenshots on failure, any browser, local or on a Grid.
- Migrate JUnit 4 tests, and answer the JUnit questions asked in QA and SDET interviews.
- Go further: parameterized classes, your own `ExecutionCondition` and test templates, the Launcher API and the Engine Test Kit.

## Technology stack

| Part | Version | Why |
| --- | --- | --- |
| Java | 25 (LTS) | enforced by the build |
| Maven | 3.10.3 via `./mvnw` | the wrapper downloads it; no Maven install needed |
| JUnit | 6.1.3 (Jupiter, Platform, Suite) | through the `junit-bom` |
| JUnit Vintage | 6.1.3 | runs the JUnit 4 examples in topic 19 (deprecated: for migrations only) |
| JUnit Platform Launcher, Test Kit | 6.1.3 | run tests from code and test your own extensions (topic 22) |
| AssertJ | 3.27.7 | fluent and soft assertions |
| Mockito | 5.25.0 | mocks in topic 16 |
| Selenium | 4.55.0 | browser tests; Selenium Manager finds the drivers |
| SLF4J | 2.0.20 | logging from tests and extensions |
| PIT | 1.31.1 | mutation testing (topic 25) |
| Testcontainers, PostgreSQL JDBC | 2.0.5, 42.7.15 | a real PostgreSQL 17 in Docker for database tests (topic 26) |
| Kafka clients, Awaitility | 4.1.1, 4.4.1 | a real Kafka broker in Docker for event tests, and waiting without sleeps (topic 27) |
| jqwik | 1.10.2 | property-based tests, a second JUnit Platform engine (topic 28) |
| JaCoCo, Surefire report | 0.8.16, 3.7.0 | coverage and HTML test reports |

## Architecture

```
learn-junit5/
├── pom.xml                      dependencies, plugins, profiles (smoke, no-browser, mutation)
├── mvnw, mvnw.cmd, .mvn/        Maven wrapper
├── docker-compose.yml           local Selenium Grid (topic 18)
└── src
    ├── main/java/io/github/logeshlodi/junit5
    │   ├── Greeter.java         the first class under test
    │   └── domain/              Calculator, PasswordPolicy, Item, ShoppingCart, TaxRateProvider, DeliveryFee
    └── test
        ├── java/io/github/logeshlodi/junit5
        │   ├── lesson00_cricket_worked_example/     the beginner worked example: a one-day match
        │   ├── lesson01_basics … lesson16_mocking   one package per topic
        │   ├── lesson17_selenium/                   tests, pages/ (page objects), support/ (extension, browsers, site)
        │   ├── lesson18_remote_grid/                RemoteWebDriver on a Grid
        │   ├── lesson19_junit4_migration/           JUnit 4 versions, run on the Vintage engine
        │   ├── lesson20_parameterized_classes/      @ParameterizedClass, @Parameter fields, a custom converter
        │   ├── lesson21_custom_conditions_templates/ your own ExecutionCondition and @TestTemplate provider
        │   ├── lesson22_launcher_api/               Launcher API, a TestExecutionListener, the Engine Test Kit
        │   ├── lesson23_web_controls/               one browser test per common web control (live pages, local copies)
        │   ├── lesson24_extension_points/           more extension points: interceptors, exception handlers, @Isolated
        │   └── lesson25_mutation_testing/           weak and strong tests for the same class, compared by PIT
        └── resources
            ├── junit-platform.properties    parallel, timeout and temp dir settings
            ├── simplelogger.properties      log format
            ├── data/passwords.csv           test data for @CsvFileSource
            ├── data/cricket-batters.csv     the worked example's batting card
            └── site/                        practice pages for the browser tests
```

Browser tests open live practice pages by default: the login and dynamic-loading pages of
[the-internet.herokuapp.com](https://the-internet.herokuapp.com/) (topic 17) and Selenium's own
[web form](https://www.selenium.dev/selenium/web/web-form.html) (topic 18). `src/test/resources/site` holds
local copies that follow those pages (same ids and messages); `-Dpractice.site=local` serves them with the
JDK's own HTTP server on a free local port, for offline work. Public demo sites go offline, change their HTML
or block bots, so CI's fast jobs use the copies and a separate `browser tests on live sites` job runs every
browser test on the live pages.

## Learning roadmap

| # | Topic | Start with |
| --- | --- | --- |
| 0 | Worked example: a cricket match (strike rate, overs, net run rate, an innings ball by ball), [guide](docs/learning/worked-example-cricket.md) | `lesson00_cricket_worked_example/StrikeRateTest` (`./mvnw test -Dgroups=cricket`) |
| 1 | Basics: Arrange-Act-Assert, naming, running one test | `lesson01_basics/CalculatorTest` |
| 2 | Assertions: Jupiter, AssertJ, soft assertions | `lesson02_assertions` |
| 3 | Lifecycle and test instances | `lesson03_lifecycle/LifecycleTest`, `LoginLifecycleTest` (second approach) |
| 4 | Display names | `lesson04_display_names` |
| 5 | Conditions and assumptions | `lesson05_conditions` |
| 6 | Tags and filtering | `lesson06_tags/TaggedTest` |
| 7 | Parameterized (data-driven) tests | `lesson07_parameterized` |
| 8 | Nested tests | `lesson08_nested/ShoppingCartTest` |
| 9 | Repeated tests | `lesson09_repeated` |
| 10 | Dynamic tests | `lesson10_dynamic` |
| 11 | Timeouts | `lesson11_timeouts` |
| 12 | Test order | `lesson12_order` |
| 13 | Extensions | `lesson13_extensions/ExtensionsTest` |
| 14 | Parallel execution | `lesson14_parallel` |
| 15 | Suites | `lesson15_suites/SmokeSuite` |
| 16 | Mocking with Mockito | `lesson16_mocking` |
| 17 | Selenium with JUnit | `lesson17_selenium/LoginTest` |
| 18 | Remote execution on a Grid | `lesson18_remote_grid`, `RemoteBrowserDesiredCapabilitiesTest` (one shared session) |
| 19 | JUnit 4 and migrating | `lesson19_junit4_migration` |
| 20 | Parameterized classes and argument converters | `lesson20_parameterized_classes/CountryTaxClassTest` |
| 21 | Your own conditions and test templates | `lesson21_custom_conditions_templates/CardNetworkTemplateTest` |
| 22 | Running tests from code: Launcher API and Engine Test Kit | `lesson22_launcher_api/LauncherApiTest` |
| 23 | Every common web control: text fields, drop-downs (single, multi, custom), check boxes, radios, alerts, modals, frames, windows, shadow DOM, mouse actions, slider, keyboard, scrolling, upload and download, date picker, static and paginated tables, dynamic elements, basic auth, cookies and storage, broken links and images, screenshots, tooltips, geolocation | `lesson23_web_controls` (live practice pages; `-Dpractice.site=local` for the copies) |
| 24 | More extension points: class callbacks, `TestInstancePostProcessor`, `InvocationInterceptor`, `TestExecutionExceptionHandler`, `@Isolated` | `lesson24_extension_points/ExtensionPointsTest` |
| 25 | Mutation testing with PIT: would the tests notice a bug? | `lesson25_mutation_testing/StrongDeliveryFeeTest`, [docs/mutation-testing.md](docs/mutation-testing.md) |
| 26 | Testcontainers: tests with a real PostgreSQL in Docker | `lesson26_testcontainers/PostgresPaymentRepositoryTest`, [docs/testcontainers.md](docs/testcontainers.md) |
| 27 | Event-driven testing with Kafka: ordering per key, duplicates, dead-letter topic, restarts | `lesson27_kafka_events/KafkaEventsTest`, [docs/kafka-event-testing.md](docs/kafka-event-testing.md) |
| 28 | Property-based testing with jqwik: rules for every input, shrinking | `lesson28_property_based/PaymentPropertiesTest`, [docs/property-based-testing.md](docs/property-based-testing.md) |

Details, the JUnit 4 to Jupiter table and what to learn next: [docs/learning-roadmap.md](docs/learning-roadmap.md).
More ways to do topics 3 and 18, from the earlier laptop examples: [docs/laptop-files.md](docs/laptop-files.md).

Topic 23 (added Dec 2026) uses these live practice pages, each with a local copy in
`src/test/resources/site/<site>/`: the-internet.herokuapp.com (alerts, modal, nested frames, windows,
tables, hovers, context menu, slider, key presses, infinite scroll, dynamic controls, basic auth with
its printed demo login `admin` / `admin`, status codes, broken images, geolocation), Selenium's own test
pages on selenium.dev (web form, form page, iframes, mouse interaction, shadow root, upload, downloads),
jQuery UI's selectmenu, tooltip and date picker demos, and LetCode's advanced table.

Topics 20 to 22 were picked after reading two bookmarked tutorials,
[marcobehlerjetbrains/junit5-tutorial](https://github.com/marcobehlerjetbrains/junit5-tutorial) and
[howtoprogram/junit5-examples](https://github.com/howtoprogram/junit5-examples). The code here is written
fresh for this repository's own domain classes; nothing is copied from them.

## Prerequisites

- **JDK 25** (for example Eclipse Temurin). `java -version` should print 25. No Maven install needed.
- **Chrome** for the browser tests (topic 17). Firefox or Edge work too. No driver downloads: Selenium Manager does it.
- **Docker**, only for a local Grid (topic 18).

## Running tests

All commands run in the `learn-junit5` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
| --- | --- |
| Everything, with coverage | `./mvnw verify` |
| Everything except browser and Grid tests | `./mvnw verify -Pno-browser` |
| Everything offline (local copies of the pages) | `./mvnw verify -Dpractice.site=local` |
| One class | `./mvnw test -Dtest=CalculatorTest` |
| One method | `./mvnw test -Dtest=CalculatorTest#addsTwoNumbers` |
| One topic | `./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson07_parameterized.**'` |
| Smoke tests only | `./mvnw test -Psmoke` or `-Dgroups=smoke` |
| Tag expressions | `./mvnw test -Dgroups="regression & !slow"` |
| A suite | `./mvnw test -Dtest=SmokeSuite` |
| Browser tests on Firefox, visible | `./mvnw test -Dgroups=ui -Dbrowser=firefox -Dheadless=false` |
| Everything in parallel | `./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent` |
| On a Selenium Grid | `docker compose up -d` then `SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote` |
| Database tests on a real PostgreSQL (needs Docker) | `./mvnw test -Dgroups=docker` |

## Reports

| Report | Command | Open |
| --- | --- | --- |
| Surefire XML and text (CI tools read these) | `./mvnw test` | `target/surefire-reports/` |
| HTML test report | `./mvnw verify surefire-report:report-only` | `target/reports/surefire.html` |
| Code coverage | `./mvnw verify` | `target/site/jacoco/index.html` |
| Mutation testing (topic 25) | `./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation` | `target/pit-reports/index.html` |
| Screenshots of failed browser tests | automatic | `target/screenshots/` |

## Configuration

| Setting | System property | Environment variable | Default |
| --- | --- | --- | --- |
| Browser (chrome, firefox, edge) | `-Dbrowser=` | `BROWSER` | `chrome` |
| Headless | `-Dheadless=` | `HEADLESS` | `true` |
| Practice pages (live, local) | `-Dpractice.site=` | `PRACTICE_SITE` | `live` |
| Selenium Grid address | `-Dselenium.remote.url=` | `SELENIUM_REMOTE_URL` | none: Grid tests are skipped |
| JUnit Platform settings | `-Djunit.jupiter...` | | `src/test/resources/junit-platform.properties` |

A system property beats an environment variable, so a one-off command can override a CI setting.
No passwords or keys live in the code; a cloud Grid's key belongs in its URL in a CI secret.

## IDE setup

- **IntelliJ IDEA**: File > Open > `pom.xml` > Open as Project. Set the project SDK to 25. Run
  any test with the green arrow; set system properties (such as `-Dheadless=false`) in the run configuration.
- **Eclipse**: File > Import > Maven > Existing Maven Projects > `learn-junit5`. Needs a JDK 25 under
  Preferences > Java > Installed JREs. Right-click a class > Run As > JUnit Test.
- **VS Code**: install the "Extension Pack for Java", open the `learn-junit5` folder, and use the Testing view.

More, including common errors: [docs/setup-and-troubleshooting.md](docs/setup-and-troubleshooting.md).

## CI/CD

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push and pull request:

- `verify` on Ubuntu and Windows: every test, browser tests on headless Chrome, coverage and HTML reports uploaded.
- `mutation testing`: PIT on `DeliveryFee`; fails when a mutant survives.
- `browser tests`: the ui tests again on Firefox (Ubuntu) and Edge (Windows).
- `remote tests`: a `selenium/standalone-chrome` container acts as the Grid, and the job fails if the remote tests were skipped.

Dependabot proposes Maven and GitHub Actions updates weekly, grouped (JUnit, Selenium, test libraries, plugins).

## Best practices this repository follows

- One behaviour per test, named so a failure reads like a sentence; no `assertTrue(true)`.
- Tests are independent: a new instance per test, set-up in `@BeforeEach`, no shared mutable state.
- Explicit waits, never `Thread.sleep`, in browser tests; one browser per test, always quit.
- Locators live in page objects; ids and `data-testid` attributes over long XPath.
- Configuration from system properties and environment variables, never hard-coded URLs or keys.
- Skip with a reason (assumption, condition) rather than fail for a missing environment.

## Interview preparation

[docs/interview-prep.md](docs/interview-prep.md) has beginner, intermediate and advanced questions,
enterprise scenarios, common mistakes and trade-offs for every topic, each linked to the code that answers it.
Its first section, [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview),
is a two-minute answer, the design choices, one problem solved and the follow-up questions to expect.
[docs/enterprise-notes.md](docs/enterprise-notes.md) explains why enterprises use each approach and when not to.

## Modernization

This repository started in 2021 as a Maven quickstart with one JUnit 4 test and a CrossBrowserTesting
example. [docs/modernization-report.md](docs/modernization-report.md) is the validation report: scores,
file-by-file changes, dependencies, compatibility, risks and future work. [CHANGELOG.md](CHANGELOG.md) lists the changes.

## Future enhancements

- Allure or ExtentReports reporting, and a GitHub Pages copy of the HTML report.
- API testing with REST Assured and WireMock in a topic of its own.
- Testcontainers for a database-backed integration test.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE).
