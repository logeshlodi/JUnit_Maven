# Enterprise notes

Why each approach in this repository is used in large teams, when not to use it, and what it costs.

| Approach | Why enterprises use it | When not to | Advantages | Disadvantages |
| --- | --- | --- | --- | --- |
| JUnit Jupiter + AssertJ | Default in Spring Boot and most Java stacks; one toolchain for unit, integration and UI tests | A team already standardised on TestNG with many listeners | Huge ecosystem, IDE and CI support | Two assertion styles to agree on |
| Maven wrapper + BOMs | Same build everywhere; versions that match | Gradle shops | Reproducible builds | Wrapper files to keep updated (Dependabot does) |
| Tags and profiles | Smoke on every pull request, full regression nightly | Very small suites | Fast feedback, one codebase | Tag sprawl without a short agreed list |
| Parameterized tests and data files | Business rules with many cases (cards, limits, currencies) | Few cases, or data that needs complex set-up | Coverage with little code | Big tables become unreadable; keep real data out |
| Extensions instead of base classes | Reusable cross-cutting concerns: drivers, reporting, data | One-off set-up, which belongs in `@BeforeEach` | Composable, opt-in, testable | Harder to debug for beginners |
| Opt-in parallel execution | Long UI and API suites | Tests with shared state not yet removed | Shorter pipelines | Flakiness if isolation is incomplete |
| Mockito | Isolating services, clocks, external APIs | Value objects, the class under test | Fast, deterministic unit tests | Over-mocking hides integration bugs |
| Page Object Model | UI suites with hundreds of tests | One-page throwaway scripts | Locator changes in one place | More classes; risk of "god" page objects |
| Local practice site / test doubles | Stable CI without third-party sites | When the real system is the thing under test | No outages, no bot checks | Must be kept realistic: here the copies follow the live pages, and a live job runs the same tests there |
| RemoteWebDriver + config | Same tests on laptop, Grid, cloud | Tests that need local browser features | Scales out, cross-browser | Network latency, Grid upkeep or vendor cost |

## Scalability

- Tags plus parallel execution let one suite serve pull requests (minutes) and nightly runs (hours).
- A Grid or cloud provider adds browsers horizontally; the tests do not change, only `SELENIUM_REMOTE_URL`.
- Keep test data per test (unique names, fresh users), or parallel runs collide.

## Maintainability

- One package per topic here; in a product, one package per feature, with page objects and support code apart.
- Composed annotations (`@Smoke`, `@BrowserTest`) keep conventions in one place.
- Dependabot and a green CI make upgrades routine instead of yearly projects (this repository went from
  JUnit 4 and Java 8 to JUnit 6 and Java 25 in one step because nothing had been updated since 2022).

## Performance impact

- Unit tests here run in milliseconds; the whole non-browser set takes a few seconds.
- Each browser start costs one to several seconds (Firefox is slowest on CI). One browser per test is the
  price of isolation; reuse a browser per class only with strict clean-up.
- JaCoCo adds a little time to every run; skip it with `-Djacoco.skip=true` when you only want results.

## Security considerations

- No credentials in code or URLs. Grid and cloud keys come from CI secrets through `SELENIUM_REMOTE_URL`.
- The practice site listens on the loopback address only and refuses paths with `..`.
- CI jobs use `permissions: contents: read`.
- `SE_AVOID_STATS=true` stops Selenium Manager from sending usage statistics from CI.
- Do not log or screenshot personal or payment data; in card and payments testing use test card numbers only.
