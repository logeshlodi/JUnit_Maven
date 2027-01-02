# Chapter 3: many cases, little code (topics 7 to 11)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 2: controlling what runs](02-controlling-what-runs.md)
- **By the end you can:** feed one test many rows of data, group tests by situation, and stop a
  test that hangs

## The big picture

```mermaid
flowchart LR
  D[Test data:<br/>values, CSV rows, a method] --> P["@ParameterizedTest<br/>one method"]
  P --> R1[Report line per row]
  N["@Nested<br/>groups by situation"] --> R2[Report as a tree]
  F["@TestFactory<br/>tests made while running"] --> R3[Report line per dynamic test]
  T["@Timeout"] -.->|guards every kind| P & N & F
```

## Idea: parameterized tests (topic 7)

### What it is

One test method that runs once for each row of data. The data comes from a **source**:
`@ValueSource` (a list of values), `@CsvSource` (rows in the code), `@CsvFileSource` (a CSV file),
`@MethodSource` (a method that returns the rows), `@EnumSource` and more. This is
**data-driven testing**.

### Why we need it

Ten copies of the same test with different numbers are ten places to fix when the rule changes.
One method with ten rows is one place, and the report still shows ten lines.

### Cricket comparison

The scorer's sheet has one row per batter and the same columns for each: runs, balls, fours,
sixes. The worked example reads exactly that sheet from
[`cricket-batters.csv`](../../src/test/resources/data/cricket-batters.csv) and checks each batter's
strike rate with one method.

### In this repository

[`ParameterizedExamplesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson07_parameterized/ParameterizedExamplesTest.java)
has one test per kind of source. Its `csvFileSource` test reads
[`passwords.csv`](../../src/test/resources/data/passwords.csv).
[`CustomSourcesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson07_parameterized/CustomSourcesTest.java)
shows an argument accessor, an aggregator and your own provider.

```bash
./mvnw test -Dtest=ParameterizedExamplesTest
./mvnw test -Dtest=StrikeRateTest      # the cricket CSV
```

### Common mistake

Leaving out `name = ...` in `@ParameterizedTest`. The report then shows `[1]`, `[2]`, `[3]`, and you
cannot tell which row failed. Put the key columns in the name: `name = "{0}: {1} off {2} is {3}"`.

## Idea: nested tests (topic 8)

### What it is

A `@Nested` class inside a test class groups tests that share a situation: "when the cart is empty",
"after adding a pen and a book". Each level can have its own `@BeforeEach`, and the outer one runs
first.

### Why we need it

The report reads like a specification, in a tree. Shared set-up is written once per situation,
not once per test.

### Cricket comparison

A scorecard split into innings. Under "First innings" are that innings' batters and bowlers; under
"Second innings" the other team's. The worked example's
[`InningsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/InningsTest.java)
has exactly these two `@Nested` groups, and a third one inside the chase for over 33.

### In this repository

[`ShoppingCartTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson08_nested/ShoppingCartTest.java).

```bash
./mvnw test -Dtest=ShoppingCartTest
```

### Common mistake

Making the nested class `static`. A static class cannot see the outer class's fields, and JUnit
does not run it as a nested group. Leave out `static`.

## Idea: repeated tests (topic 9)

### What it is

`@RepeatedTest(5)` runs the same test five times. A `RepetitionInfo` parameter tells the test
which run it is.

### Why we need it

For code with randomness or timing, one pass proves little. Twenty passes in a row give more
confidence, and `failureThreshold` stops early once something fails.

### Cricket comparison

A bowler in the nets bowling the same yorker twenty times. One good ball can be luck; twenty show
the skill is real.

### In this repository

[`RepeatedExamplesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson09_repeated/RepeatedExamplesTest.java):
`randomNumbersStayInRange` repeats 20 times with `failureThreshold = 1`.

### Common mistake

Using `@RepeatedTest` to hide a flaky test ("it passes 4 times out of 5"). Repeat to find the
problem, then fix it.

## Idea: dynamic tests (topic 10)

### What it is

A `@TestFactory` method returns tests made while the run is going: a `Stream<DynamicTest>`. Each
one has a name and a piece of code to run.

### Why we need it

Sometimes the list of cases is only known at run time: the rows of a file, the balls of an over,
the pages of a site. A factory makes one named test per case.

### Cricket comparison

Ball-by-ball commentary. Nobody writes the lines before the match; one line is made for each ball
as it is bowled. The worked example's
[`OverByOverTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/OverByOverTest.java)
makes one test per ball of over 33.

### In this repository

[`DynamicTestsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson10_dynamic/DynamicTestsTest.java):
`squares` makes one test per number, and `passwordRulesGroupedByOutcome` groups them in containers.

### Common mistake

Expecting `@BeforeEach` to run around each dynamic test. It runs once around the whole factory.
If each dynamic test needs a fresh start, build it inside the test's own code.

## Idea: timeouts (topic 11)

### What it is

`@Timeout(2)` fails a test that runs longer than two seconds. `assertTimeout` checks one block of
code. `assertTimeoutPreemptively` stops that block as soon as the time is up.

### Why we need it

A test that hangs forever blocks the whole build, and nobody gets a report. A timeout turns a
hang into a clear failure.

### Cricket comparison

The over-rate rule. A fielding side that takes too long is penalised, so the match finishes on time.
A timeout keeps the test run on time.

### In this repository

[`TimeoutsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson11_timeouts/TimeoutsTest.java).
[`junit-platform.properties`](../../src/test/resources/junit-platform.properties) also sets a
default of 2 minutes for every test (`junit.jupiter.execution.timeout.default`).

### Common mistake

Using `assertTimeoutPreemptively` around code that uses the same thread as its set-up, such as a
database transaction. It runs the code on another thread, so the transaction is not there. Prefer
`@Timeout` or `assertTimeout`.

## Try it yourself

1. Add a row to [`passwords.csv`](../../src/test/resources/data/passwords.csv), such as
   `Chennai2027,true,upper case and digits`, and run `ParameterizedExamplesTest`.
2. In `ShoppingCartTest`, add a third `@Nested` group, "after adding one pen", with one test.
3. In `TimeoutsTest.finishesWithinTwoSeconds`, change the sleep to 3000 and read the failure.
   Put it back afterwards.

## Quiz

1. Name three sources for a parameterized test.
   <details><summary>Answer</summary>Any three of <code>@ValueSource</code>, <code>@CsvSource</code>, <code>@CsvFileSource</code>, <code>@MethodSource</code>, <code>@EnumSource</code>, <code>@FieldSource</code>, <code>@NullAndEmptySource</code>.</details>
2. In a nested class, which `@BeforeEach` runs first?
   <details><summary>Answer</summary>The outer class's, then the inner one's.</details>
3. When would you use a dynamic test instead of a parameterized one?
   <details><summary>Answer</summary>When the cases are only known while the tests run, or each case needs its own name and code built from data.</details>
4. What does a timeout turn a hang into?
   <details><summary>Answer</summary>A clear failure with a message, so the build finishes and the report says which test was too slow.</details>

## Summary

- One method, many rows: parameterized tests, with a name per row.
- `@Nested` groups tests by situation and reads like a specification.
- `@RepeatedTest` finds rare problems; it does not hide them.
- `@TestFactory` makes tests while running.
- Timeouts keep one slow test from blocking the whole run.

## Next

[Chapter 4: framework skills](04-framework-skills.md). Interview questions are in
[interview-prep.md](../interview-prep.md).
