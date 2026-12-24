# Changelog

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
