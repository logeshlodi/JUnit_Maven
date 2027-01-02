# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does
with every change. The same three diagrams are in each of these learning repositories, so you can
compare them. Words you do not know are in the [glossary](learning/glossary.md).

## 1. The parts

The classes under test are in `src/main`; everything else is test code under `src/test`. Arrows
show who uses whom.

```mermaid
flowchart TB
  subgraph Main[src/main: the code under test]
    D[domain: Calculator, PasswordPolicy,<br/>ShoppingCart, TaxRateProvider, DeliveryFee]
    GR[Greeter]
  end
  subgraph Tests[src/test: one package per topic]
    L0[lesson00_cricket_worked_example<br/>StrikeRate, Overs, NetRunRate, Innings and their tests]
    L1[lesson01 ... lesson16, lesson19 ... lesson22, lesson24, lesson25<br/>plain JUnit topics]
    L17[lesson17_selenium, lesson18_remote_grid,<br/>lesson23_web_controls: browser tests]
    L26[lesson26_testcontainers, lesson27_kafka_events]
    L28[lesson28_property_based]
  end
  subgraph Support[lesson17_selenium/support]
    BE[BrowserExtension<br/>a browser per test, screenshot on failure, always quits]
    PS[PracticeSite<br/>live pages, or local copies on 127.0.0.1]
  end
  subgraph Resources[src/test/resources]
    DATA[data: cricket-batters.csv, passwords.csv]
    SITE[site: local copies of the practice pages]
    PROPS[junit-platform.properties]
  end
  L1 --> D & GR
  L0 --> DATA
  L1 --> DATA
  L17 --> BE --> PS --> SITE
  L17 -.->|optional| GRID[(Selenium Grid)]
  L26 --> DOCKER[(Docker: PostgreSQL, Kafka)]
  PLAT[JUnit Platform<br/>Jupiter, Vintage and jqwik engines] --> Tests
  PROPS --> PLAT
```

Three decisions hold it together:

- **Every example is a test.** `./mvnw verify` runs the whole guide, so a broken example turns the
  build red instead of rotting in a document.
- **One package per topic.** `lesson07_parameterized` teaches topic 7 and nothing else; its
  `package-info.java` says what it shows.
- **Extensions, not base classes.** A test asks for a `WebDriver`, a `@TempDir` or a mock as a
  parameter or field, and an extension fills it in.

## 2. What happens when one test runs

The worked example's "a FOUR off the first ball of over 33" test, from `./mvnw` to the report.

```mermaid
sequenceDiagram
  autonumber
  participant M as Maven Surefire
  participant P as JUnit Platform
  participant J as Jupiter engine
  participant T as InningsTest.SecondInnings
  participant I as Innings
  M->>P: run tests with tag "cricket"
  P->>J: discover classes and methods
  J->>T: new InningsTest, new SecondInnings
  J->>T: @BeforeEach scoreAfter32Overs()
  T->>I: Innings.resume("CHE", 182, 3, 32.0 overs, Iyer, Nair)
  J->>T: @Test four()
  T->>I: ball(4)
  I-->>T: 186 runs, 32.1 overs, Iyer still on strike
  T->>T: assertAll: score, overs, runs, striker
  alt a check failed
    T-->>J: AssertionFailedError with every failed check
  end
  J-->>P: result: passed or failed
  P-->>M: result
  M->>M: write target/surefire-reports
```

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> CI
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams, actionlint]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  subgraph CI[CI workflow]
    V[verify: Ubuntu and Windows<br/>every test, Docker tests on Linux] --> SUM[Test summary on the run page]
    MU[mutation testing: PIT]
    XB[browser tests: Firefox and Edge]
    GR[remote: tests on a Docker Grid]
    LIVE[browser tests on live sites]
  end
  CI --> ART[Reports, coverage, screenshots<br/>as downloadable artifacts]
  W[Weekly, Monday] --> CI
  DB[Dependabot, weekly] --> PR
  CL[Branch cleanup, weekly] -.-> BR[Merged branches deleted]
```

- **Blocking checks** must be green before a pull request is merged: verify on both systems,
  mutation testing, Firefox and Edge, the Grid job, the docs check and security.
- **Live sites:** the same browser tests on the public practice pages. Public sites can be down or
  changed for reasons that have nothing to do with this code, so on pushes to `main` and on the
  weekly run a failure there does not block; on pull requests it shows red.
- Every run shows a short test summary (passed, failed, skipped) on its page, and keeps the reports
  and screenshots as artifacts for a few weeks.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Enterprise notes](enterprise-notes.md): how a company would run this at scale
