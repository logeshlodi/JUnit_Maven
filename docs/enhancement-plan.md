# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of
these learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Topics | 28 numbered topics, one test package each, plus the cricket worked example; every example is a test that runs in CI |
| Stack | Java 25, JUnit 6.1 (Jupiter, Vintage, Suite, Launcher, Test Kit), AssertJ, Mockito, Selenium, PIT, Testcontainers, Kafka, jqwik |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), seven chapters (0 to 6), a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | Build and tests on Ubuntu and Windows, PIT, Firefox and Edge, a Docker Grid, live sites, docs check, security scan, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example on a one-day match: strike rate, overs, net run rate and an innings ball by ball, with CSV data and 40 tests (`lesson00_cricket_worked_example`)
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links and diagrams
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on every CI run's page

## Next, in order

1. **Move the cricket classes into `src/main/java`.** `StrikeRate`, `Overs`, `NetRunRate` and
   `Innings` sit beside their tests so the lesson is in one folder. In `src/main` they would count
   towards JaCoCo coverage and could join PIT's mutation run in topic 25.
2. **A cricket example for the later chapters.** A `@ParameterizedClass` that runs the points-table
   checks once per team (topic 20), a Mockito mock of a live score feed (topic 16), and a jqwik
   property such as "the batters' runs always add up to the team total" (topic 28).
3. **An Allure report with the failed assertion in view.** Surefire's report
   lists failures; a richer report shows the display names as a tree, like the nested groups.
4. **Flaky-test report.** Re-run failures once in CI with `-Dsurefire.rerunFailingTestsCount=1` and
   list the tests that passed only on the re-run, so they are fixed instead of hidden.
5. **Move the last JUnit 4 examples behind a profile.** JUnit 6 deprecates Vintage. Keep topic 19
   as a lesson, but run it in its own job, so the main build needs no JUnit 4 at all.
6. **A chapter on debugging a failed CI run:** reading the summary, downloading the artifacts,
   opening the screenshot and re-running one test locally with `-Dtest=Class#method`.

## Not planned

- Moving the browser examples to public demo sites only: the local copies keep every blocking run
  repeatable, and the live-sites job already covers the real pages.
- A base test class for every test: topic 13 shows why extensions are the JUnit 5 and 6 way.
