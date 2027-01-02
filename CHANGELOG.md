# Changelog

## Unreleased

### Beginner kit (January 2027)
- The same layout as in the other learning repositories:
  - `docs/learning/`: [start here](docs/learning/start-here.md), a [learning order](docs/learning/README.md)
    with Read, Run, Try and Check for each step, chapters 0 to 6 in plain English with a cricket comparison for
    every idea, a [chapter template](docs/learning/chapter-template.md) and a [glossary](docs/learning/glossary.md);
  - a worked example on a one-day match, Chennai Chargers v Mumbai Mavericks: `lesson00_cricket_worked_example`
    (`StrikeRate`, `Overs`, `NetRunRate`, `Innings` and 40 tests tagged `cricket`, using assertions,
    `assertThrows`, `assertAll`, a CSV file, `@CsvSource`, `@Nested` and a `@TestFactory`) and the test data
    `data/cricket-batters.csv`. Teams and players are made up;
  - [cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, an
    [enhancement plan](docs/enhancement-plan.md), and a worked-example section in the interview prep.
- CI: new `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml` (CodeQL for
  Java and the workflows, gitleaks on each change's commits, dependency review), and a test summary on the run's page
  for the verify, cross-browser and Grid jobs.

### Interview notes (December 29, 2026)
- `docs/interview-prep.md`: new first section, "How to explain this repo in an interview" (two-minute answer,
  design choices, one problem solved, follow-up questions, what I would improve); the README links it.

### Topic 25 (December 2026)
- Topic 25, `lesson25_mutation_testing`: PIT in the `mutation` profile, a weak and a strong test class for the new
  `DeliveryFee` with the same coverage, `docs/mutation-testing.md`, and a CI job.

### Topics 23 and 24 (December 2026)
- Topic 23, `lesson23_web_controls`: 19 browser test classes, one per common web control (text fields,
  drop-downs, check boxes, radios, alerts, modals, frames, windows, shadow DOM, mouse actions, slider,
  keyboard, scrolling, upload and download, date picker, tables, dynamic elements, basic auth, cookies,
  storage, broken links and images, screenshots, tooltips, geolocation). Live practice pages by default;
  `PracticeSite.page(live, local)` serves the local copies, and asks for the basic-auth demo login.
  The live-sites CI job runs them.
- Topic 24, `lesson24_extension_points`: class callbacks, `TestInstancePostProcessor`,
  `InvocationInterceptor`, `TestExecutionExceptionHandler` and `@Isolated`.

### Topics 20 to 22 (December 2026)
- Topic 20, `lesson20_parameterized_classes`: `@ParameterizedClass` with constructor injection (cart totals per
  country) and with `@Parameter` fields, a `TypedArgumentConverter` for money text, and the
  `@Before/AfterParameterizedClassInvocation` lifecycle methods.
- Topic 21, `lesson21_custom_conditions_templates`: an `@EnabledOnTestEnvironment` annotation backed by an
  `ExecutionCondition` that reads `test.env`, and a `TestTemplateInvocationContextProvider` that runs a test once
  per card network, with a Luhn check.
- Topic 22, `lesson22_launcher_api`: a programmatic runner on the Launcher API with a `TestExecutionListener`,
  tag filters and configuration parameters, and Engine Test Kit tests for the topic 21 condition.
- New test-scoped dependencies through the JUnit BOM: `junit-platform-launcher`, `junit-platform-testkit`.
- README, roadmap (stage 5) and interview prep (section 11) cover the new topics.

### Shared naming convention
- Package `com.lodi.junit` to `io.github.logeshlodi.junit5`; topic packages `tNN_topic` to `lessonNN_topic`
  (for example `t07_parameterized` to `lesson07_parameterized`); `domain`, `pages` and `support` keep their names
  under the new base.
- Maven coordinates `com.lodi:junit-maven` to `io.github.logeshlodi:learn-junit5` (versions unchanged).
- Classes: `App` to `Greeter` (with `AppTest` to `GreeterTest`, `AppJUnit4Test` to `GreeterJUnit4Test`),
  `LoginTests` to `LoginLifecycleTest`, so every test class ends in `Test`. Surefire runs the same tests.
- Clearer variable names: `Calculator` operands `a`, `b` to `first`, `second`; `n` to `repetition` or `number`.
- Docs in lowercase kebab-case: `docs/learning-roadmap.md`, `interview-prep.md`, `enterprise-notes.md`,
  `setup-and-troubleshooting.md`, `modernization-report.md`, and `docs/LAPTOP-EXAMPLES.md` to `docs/laptop-files.md`.
- CI, README, docs and Javadoc point at the new names. The repository URL stays the same until the repository
  itself is renamed.

## Browser tests on their live sites (December 2026)

- The topic 17 browser tests opened only made-up local pages, so no run showed that they work on a real
  site. They now open the live the-internet.herokuapp.com pages by default: `LoginTest` the login page
  (demo login `tomsmith`, the page's own messages), `DynamicLoadingTest` `dynamic_loading/2` (five-second wait).
- `RemoteBrowserDesiredCapabilitiesTest` opens the live selenium.dev web form by default again.
- `-Dpractice.site=local` (or `PRACTICE_SITE=local`) uses the local copies, which now follow the live pages'
  ids and messages; CI's `verify`, `cross-browser` and `remote` jobs use them.
- New CI job `browser tests on live sites`: every browser test (topics 17 and 18, the JUnit 4 Grid test too)
  on its live page, failing if any is skipped; on pull requests, manual runs, pushes and Mondays, not blocking
  pushes or the weekly run. It replaces the remote job's non-blocking live step.
- Chrome and Edge start with the password manager off: after a login with the public demo password they
  open a "Change your password" dialog that can take the next click.

## Laptop examples brought in (December 2026)

- `t03_lifecycle/LoginTests`: the lifecycle as a UI suite (DB connection per class, browser per test), from the
  laptop-files branch.
- `t18_remote_grid/RemoteBrowserDesiredCapabilitiesTest`: the laptop JUnit 5 version of `desiredCapabilities.java`,
  one Grid session per class with `@TestInstance(PER_CLASS)`; run by CI's `remote` job.
- `RemoteBrowserDesiredCapabilitiesTest` opens the repo's own `site/web-form.html` instead of the live selenium.dev
  page; the live page stays available with `-Dremote.page.url` and runs in a non-blocking step of the `remote` job.
- `docs/LAPTOP-EXAMPLES.md`: where each laptop file went and how it differs.

## Project folder flattened (December 2026)

- The project files moved from the `JUnit_Maven/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 2026-12 modernization

### Foundation (pull request 2)
- Java 1.8 to Java 25, Maven wrapper (Maven 3.10.3), enforcer, `-Xlint:all`.
- JUnit 4.13.1 to JUnit 6.1.3 (Jupiter) through the JUnit BOM; JUnit 4 examples kept on the Vintage engine.
- Selenium 4.19.1 to 4.55.0; AssertJ and SLF4J added; archetype plugin versions replaced (Surefire 2.22.1 to 3.7.0).
- Coordinates `JUnit_Maven:JUnit_Maven` to `com.lodi:junit-maven`; package `JUnit_Maven` to `com.lodi.junit`.
- `AppTest` tests real behaviour instead of `assertTrue(true)`.
- CrossBrowserTesting example replaced: SmartBear retired CrossBrowserTesting; the remote test now reads
  `SELENIUM_REMOTE_URL`, uses browser options classes and is skipped when no Grid is set.
- Eclipse metadata removed; CI on Ubuntu and Windows with a Selenium Grid job; Dependabot.

### Learning path (pull request 3)
- 19 numbered topic packages, from basics to JUnit 4 migration, with explanations in each package.
- Domain classes for the examples; CSV test data; JUnit Platform configuration.
- Selenium tests on a local practice site, `BrowserExtension`, page objects, screenshots on failure,
  Chrome, Firefox and Edge; `docker-compose.yml` for a local Grid.
- Mockito with its agent loaded up front; JaCoCo coverage; Surefire HTML report; `smoke` and `no-browser` profiles.
- CI runs the browser tests on Chrome, Firefox and Edge.

### Documentation (pull request 4)
- README, learning roadmap, interview preparation, enterprise notes, setup and troubleshooting guide,
  modernization and validation report, contributing guide, security policy, issue and pull request templates.
- MIT licence (`LICENSE`).
