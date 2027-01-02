# Chapter 2: controlling what runs (topics 5, 6, 12 and 15)

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner
- **You need first:** [Chapter 1: foundations](01-foundations.md)
- **By the end you can:** skip a test with a reason, run only the smoke tests, and explain when
  test order matters

## The big picture

```mermaid
flowchart TB
  ALL[Every test in src/test/java] --> F{Filters}
  F -->|"-Dgroups=smoke<br/>tags"| S[Smoke tests only]
  F -->|"@Suite<br/>a named list"| U[SmokeSuite, BasicsSuite]
  S & U --> C{Conditions and<br/>assumptions}
  C -->|met| RUN[Run, in the order asked for]
  C -->|not met| SKIP[Skipped, with a reason]
```

## Idea: conditions and assumptions (topic 5)

### What it is

A **condition** decides before a test starts whether it should run: only on Windows, only on
Java 21 or newer, not on the CI server. An **assumption** decides inside the test: if something is
not true, the test stops and is marked **skipped**, not failed.

### Why we need it

Some tests cannot run everywhere. A test that needs an API address should not fail on a laptop that
has none. It should say "skipped: API_BASE_URL not set", so nobody wastes time on a false alarm.

### Cricket comparison

Rain stops play. The match is not lost; it is called off for a reason everyone can read on the
board. A skipped test is a rain delay, with the reason written down.

### In this repository

- [`ConditionalExecutionTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson05_conditions/ConditionalExecutionTest.java):
  `@Disabled` with a reason, `@EnabledOnOs`, `@EnabledForJreRange`, `@EnabledIfSystemProperty`,
  `@DisabledIfEnvironmentVariable` and `@EnabledIf` with your own method.
- [`AssumptionsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson05_conditions/AssumptionsTest.java):
  `assumeTrue` and `assumingThat`.

Run it, then run it again with a setting that switches a test on:

```bash
./mvnw test -Dtest=ConditionalExecutionTest
./mvnw test -Dtest=ConditionalExecutionTest -Denv=staging
```

### Common mistake

`@Disabled` with no reason. Six months later nobody knows why it is off. Always write the reason,
or a ticket number, inside the brackets.

## Idea: tags (topic 6)

### What it is

A **tag** is a label on a test or a class: `@Tag("smoke")`, `@Tag("slow")`. Maven can run only the
tests with a tag, or all tests except a tag. This repository also makes its own annotation,
`@Smoke`, which means `@Test` plus `@Tag("smoke")`.

### Why we need it

A full run can take many minutes. Before a release you want the ten most important checks in
seconds, and the slow ones at night.

### Cricket comparison

Squad lists. From the same 15 players the selectors pick the T20 side or the Test side. Tags pick a
set of tests from the same code, for a quick run or a full one.

### In this repository

[`TaggedTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson06_tags/TaggedTest.java)
and [`Smoke.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson06_tags/Smoke.java). The
worked example's four classes are all tagged `cricket`.

```bash
./mvnw test -Dgroups=smoke                 # only smoke
./mvnw test -Psmoke                        # the same, through the pom's smoke profile
./mvnw test -Dgroups=cricket               # the worked example
./mvnw test -DexcludedGroups=slow          # everything except slow
./mvnw test -Dgroups="regression & !slow"  # a tag expression
```

### Common mistake

Spelling a tag two ways (`Smoke` and `smoke`). The filter finds only one of them. A composed
annotation such as `@Smoke` fixes the spelling in one place.

## Idea: test order (topic 12)

### What it is

JUnit does not promise any order for the tests in a class. `@TestMethodOrder` with `@Order(1)`,
`@Order(2)` sets one when you really need it.

### Why we need it

Unit tests must not need an order: each one sets itself up. A few flow tests do: create an order,
then update it, then delete it. There the order is part of the story.

### Cricket comparison

The batting order. A captain can send anyone in at any number, and the team still plays. But
in a run chase the order matters, so it is written down before the innings starts.

### In this repository

[`OrderedStepsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson12_order/OrderedStepsTest.java)
defines `deleteOrder` before `createOrder` in the file, and `@Order` still runs create, update,
delete. `stepsRanInOrder` in `@AfterAll` checks it.

### Common mistake

Adding `@Order` to hide tests that share state. If test 2 only passes after test 1, fix the set-up,
do not fix the order.

## Idea: suites (topic 15)

### What it is

A **suite** is a class that lists which tests to run: by package, by class, by tag. It uses
`@Suite` from the `junit-platform-suite` module.

### Why we need it

A team can give a set of tests a name ("smoke from every topic") and run it with one class name,
from Maven, the IDE or CI.

### Cricket comparison

A tour itinerary: three matches in three cities, chosen in advance. A suite is the itinerary; each
test is one match on it.

### In this repository

- [`SmokeSuite.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson15_suites/SmokeSuite.java)
  picks the package `io.github.logeshlodi.junit5` and includes only the tag `smoke`.
- [`BasicsSuite.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson15_suites/BasicsSuite.java)
  lists two classes by name.

```bash
./mvnw test -Dtest=SmokeSuite
```

### Common mistake

Keeping both a suite and tags for the same set, then updating only one. Pick one way to name a set.
Tags are usually enough; suites help when the set also needs settings of its own.

## Try it yourself

1. Run `./mvnw test -Dtest=TaggedTest -DexcludedGroups=slow` and find which test did not run.
2. Add `@Disabled("trying it out")` to `CalculatorTest.tellsEvenFromOdd`. Run the class and read
   the skip line with its reason. Remove it afterwards.
3. In `OrderedStepsTest`, swap the numbers in two `@Order` annotations and watch `stepsRanInOrder`
   fail.

## Quiz

1. What is the difference between a failed test and a skipped test?
   <details><summary>Answer</summary>A failed test found a problem. A skipped test did not run, because a condition or an assumption said it should not run here, and the report says why.</details>
2. Where does an assumption go, and where does a condition go?
   <details><summary>Answer</summary>A condition is an annotation on the test or class, checked before it starts. An assumption is a line inside the test, such as <code>assumeTrue(...)</code>.</details>
3. How do you run every test except the slow ones?
   <details><summary>Answer</summary><code>./mvnw test -DexcludedGroups=slow</code>.</details>
4. Should unit tests depend on their order?
   <details><summary>Answer</summary>No. Each test sets up what it needs. Order is only for a flow where the steps really follow each other.</details>

## Summary

- Skip with a reason: conditions before the test, assumptions inside it.
- Tags pick sets of tests; `-Dgroups` and `-DexcludedGroups` filter them.
- Order tests only when the steps are one story.
- A suite is a named list of tests.

## Next

[Chapter 3: many cases, little code](03-many-cases-little-code.md). Interview questions are in
[interview-prep.md](../interview-prep.md).
