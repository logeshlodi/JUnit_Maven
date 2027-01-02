# Chapter 4: framework skills (topics 13, 14, 16 to 19 and 23)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 3: many cases, little code](03-many-cases-little-code.md)
- **By the end you can:** write a small JUnit extension, replace a dependency with a Mockito mock,
  and explain how this repository's browser tests get a browser

## The big picture

```mermaid
flowchart TB
  T[Your test class] -->|"@ExtendWith"| X[Extensions<br/>topic 13]
  X --> P[Parameters filled in:<br/>a random number, a browser, a mock]
  X --> H[Hooks: time each test,<br/>screenshot on failure]
  T --> M[Mockito mock<br/>topic 16]
  T --> B[Browser<br/>topics 17 and 23]
  B -->|local| L[Chrome, Firefox or Edge]
  B -->|remote| G[Selenium Grid<br/>topic 18]
  T -.->|many at once| PAR[Parallel runs<br/>topic 14]
  OLD[JUnit 4 tests] -->|Vintage engine| T
```

## Idea: extensions (topic 13)

### What it is

An **extension** is a class that JUnit calls at set moments: before a test, after it, when it
fails, or when a test asks for a parameter. You switch it on with `@ExtendWith` on the class or
method, or `@RegisterExtension` on a field.

### Why we need it

Set-up that many test classes share (start a browser, time the test, log the result) goes into
one extension instead of a base class that every test must inherit from.

### Cricket comparison

The match officials. The umpires, the third umpire and the scorer are not part of either team,
but every match uses them. An extension is an official that JUnit brings to every test that asks.

### In this repository

[`ExtensionsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson13_extensions/ExtensionsTest.java)
uses four extensions from the same folder:

- [`TimingExtension`](../../src/test/java/io/github/logeshlodi/junit5/lesson13_extensions/TimingExtension.java)
  logs how long each test took.
- [`ResultLoggerExtension`](../../src/test/java/io/github/logeshlodi/junit5/lesson13_extensions/ResultLoggerExtension.java)
  is a **test watcher**: it hears about passed, failed, aborted and disabled tests.
- [`RandomNumberResolver`](../../src/test/java/io/github/logeshlodi/junit5/lesson13_extensions/RandomNumberResolver.java)
  is a **parameter resolver**: it fills in `@RandomNumber(max = 6) int dieRoll`.
- The built-in `@TempDir` gives a test a folder and deletes it afterwards.

### Common mistake

Keeping state in a field of the extension. JUnit can use one extension object for many tests,
even at the same time. Keep state in the `ExtensionContext.Store` instead.

## Idea: parallel runs (topic 14)

### What it is

JUnit can run tests at the same time on several threads. This repository switches the feature on
in [`junit-platform.properties`](../../src/test/resources/junit-platform.properties), but keeps
tests on one thread unless a class asks with `@Execution(CONCURRENT)`.

### Why we need it

A suite of 2,000 tests that takes 20 minutes on one thread can take 5 on four. Faster feedback
means bugs are fixed the same day.

### Cricket comparison

Several matches of a tournament on the same day at different grounds. It only works if each
match has its own pitch, ball and officials. Tests can run together only if they share nothing.

### In this repository

[`ParallelExecutionTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson14_parallel/ParallelExecutionTest.java):
eight repetitions at once, and `@ResourceLock(Resources.SYSTEM_PROPERTIES)` around the one test that
changes a shared setting.

```bash
./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent
```

### Common mistake

Switching on parallel runs for a suite that shares a static field or one test user. Tests then
fail at random. Make each test independent first, then switch it on.

## Idea: mocking with Mockito (topic 16)

### What it is

A **mock** is a stand-in for a real object. You tell it what to answer (`when(...).thenReturn(...)`)
and later check how it was called (`verify(...)`). **Mockito** is the library that makes them.

### Why we need it

`ShoppingCart` asks a `TaxRateProvider` for the tax rate. The real provider might call a slow
server. A mock answers at once, always the same, so the test checks the cart and nothing else.

### Cricket comparison

A net bowler who bowls exactly what the coach asks for: six bouncers, then six yorkers. The batter
practises against a known ball instead of waiting for a real bowler to bowl one.

### In this repository

[`ShoppingCartMockitoTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson16_mocking/ShoppingCartMockitoTest.java)
uses `@ExtendWith(MockitoExtension.class)`, a `@Mock` and an argument `@Captor`. One test checks
that the service is never called for an empty cart: `verify(taxRates, never())`.

```bash
./mvnw test -Dtest=ShoppingCartMockitoTest
```

### Common mistake

Mocking the class you are testing. Then you test the mock, not the code. Mock only what the class
under test talks to.

## Idea: browser tests with Selenium (topics 17 and 23)

### What it is

**Selenium** drives a real browser from code: open a page, type, click, read text. This repository
gives each browser test a browser through an extension, and hides each page's details in a
**page object**, a class with one method per thing a user can do on that page.

### Why we need it

Some things only a browser shows: a login that works, a message that appears after loading. Page
objects keep the locators in one place, so a changed page means one changed class.

### Cricket comparison

A full practice match, with the real ground, the real ball and the crowd noise. It is slower than
net practice (unit tests), so teams play fewer of them and keep them for what the nets cannot show.

### In this repository

- [`LoginTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson17_selenium/LoginTest.java)
  and [`LoginPage.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson17_selenium/pages/LoginPage.java).
- [`BrowserTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson17_selenium/support/BrowserTest.java)
  is one annotation that means `@Tag("ui")` plus `@ExtendWith(BrowserExtension.class)`.
  [`BrowserExtension.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson17_selenium/support/BrowserExtension.java)
  gives the test a `WebDriver`, saves a screenshot when it fails and always quits the browser.
- [`lesson23_web_controls`](../../src/test/java/io/github/logeshlodi/junit5/lesson23_web_controls)
  has one test class per common web control: drop-downs, frames, alerts, tables and more.

The tests open live practice pages by default. `-Dpractice.site=local` serves the copies in
`src/test/resources/site` from your own machine instead:

```bash
./mvnw test -Dtest=LoginTest -Dpractice.site=local -Dheadless=false
```

### Common mistake

`Thread.sleep` to wait for a page. It always waits the full time and still fails on a slow day.
The page objects here use explicit waits, which move on the moment the page is ready.

## Idea: a Selenium Grid (topic 18)

### What it is

A **Grid** is a server that runs browsers for you, on other machines or in Docker. The test uses
`RemoteWebDriver` and the Grid's address instead of starting a browser itself.

### Why we need it

One laptop has one or two browsers. A Grid or a cloud provider has many browsers and versions,
and runs many tests at the same time.

### Cricket comparison

A neutral venue. The same teams play by the same rules; only the ground is somewhere else.

### In this repository

[`RemoteBrowserTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson18_remote_grid/RemoteBrowserTest.java)
is skipped with a reason unless `SELENIUM_REMOTE_URL` is set. [`docker-compose.yml`](../../docker-compose.yml)
starts a local Grid:

```bash
docker compose up -d
SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote
```

### Common mistake

Writing the Grid address or a cloud key into the code. Read it from an environment variable, as
this test does, so no secret ends up in Git.

## Idea: moving from JUnit 4 (topic 19)

### What it is

JUnit 4 is the older version, still in many company projects. The **Vintage engine** runs JUnit 4
tests on the same platform as Jupiter tests, so old and new run in one build while you move them.

### Why we need it

Most teams cannot rewrite thousands of tests at once. They move one class at a time, with every
test still running.

### Cricket comparison

A team bringing in new players over a season while still playing every match. The old players keep
playing until the new ones are ready.

### In this repository

[`lesson19_junit4_migration`](../../src/test/java/io/github/logeshlodi/junit5/lesson19_junit4_migration)
has JUnit 4 versions of earlier topics, with `@RunWith(Parameterized.class)` and `@Rule`. The
[learning roadmap](../learning-roadmap.md) has a table of every JUnit 4 name and its Jupiter name.

### Common mistake

Importing `org.junit.Test` in a new test by accident. It then runs on Vintage, with JUnit 4 rules.
New tests import `org.junit.jupiter.api.Test`.

## Try it yourself

1. In `ShoppingCartMockitoTest.usesTheRateFromTheProvider`, stub a different rate, for example
   `0.05`, and change the expected total to match.
2. Run `./mvnw test -Dtest=ExtensionsTest` and find the timing line that `TimingExtension` logged.
3. Run `LoginTest` with `-Dheadless=false -Dpractice.site=local` and watch the browser.

## Quiz

1. Why use an extension instead of a base class?
   <details><summary>Answer</summary>A class can use many extensions but inherit from only one base class, and extensions keep the set-up out of the test class.</details>
2. What does `verify(taxRates, never()).rateFor(anyString())` check?
   <details><summary>Answer</summary>That the mock's <code>rateFor</code> method was not called at all, with any text.</details>
3. What must be true before tests can run in parallel?
   <details><summary>Answer</summary>They must not share state: no shared static fields, files, users or settings, or the shared part is locked with <code>@ResourceLock</code>.</details>
4. What is a page object?
   <details><summary>Answer</summary>A class for one page, with its locators inside and one method per user action, so tests read as steps and a page change means one class to fix.</details>

## Summary

- Extensions add shared behaviour without base classes.
- Parallel runs need independent tests.
- Mock what the class talks to, never the class itself.
- Browser tests get a browser from an extension and talk to page objects.
- A Grid runs the same tests on remote browsers; Vintage runs old JUnit 4 tests during a move.

## Next

[Chapter 5: inside the framework](05-inside-the-framework.md). Interview questions are in
[interview-prep.md](../interview-prep.md).
