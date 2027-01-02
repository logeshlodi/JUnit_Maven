# Chapter 1: foundations (topics 1 to 4)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** write a test with the right assertion, explain the order of lifecycle
  methods, and give a test a name that reads well in a report

## The big picture

```mermaid
flowchart LR
  A["@BeforeAll<br/>once per class"] --> B["@BeforeEach<br/>before every test"]
  B --> C["@Test<br/>arrange, act, assert"]
  C --> D["@AfterEach<br/>after every test"]
  D -->|next test| B
  D -->|no tests left| E["@AfterAll<br/>once per class"]
  C --> R[Report line:<br/>the display name]
```

## Idea: a first test (topic 1)

### What it is

A test is a method marked `@Test`. It calls your code and checks the answer with an assertion.
JUnit finds every such method and runs it.

### Why we need it

A test checks the same thing the same way every time. If a change breaks the code, the test turns
red straight away, long before a user finds the bug.

### Cricket comparison

A bowling machine set to one length. Each ball arrives the same way, so a batter can tell at once
whether the shot is right. A test is a ball from the machine: same input, same expected result.

### In this repository

[`CalculatorTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson01_basics/CalculatorTest.java)
and [`GreeterTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson01_basics/GreeterTest.java).
Run one class, then one method:

```bash
./mvnw test -Dtest=CalculatorTest
./mvnw test -Dtest=CalculatorTest#addsTwoNumbers
```

### Common mistake

Swapping the two values in `assertEquals`. The expected value comes first, the actual value second.
Swap them and the failure message says "expected 6 but was 5" the wrong way round.

## Idea: assertions (topic 2)

### What it is

An assertion is the line that checks. JUnit has its own (`assertEquals`, `assertTrue`,
`assertThrows`, `assertAll`). **AssertJ** is a library whose assertions read like a sentence:
`assertThat(total).isEqualTo("118.00")`.

### Why we need it

The right assertion gives the right failure message. `assertTrue(list.size() == 3)` only says
"expected true". `assertThat(list).hasSize(3)` says what the list held.

### Cricket comparison

The umpire's signals. A raised finger, a signal for four and a signal for six all mean something
exact. Each assertion is a signal with one clear meaning, and `assertAll` is the umpire checking
every part of a run out (the bat, the bails and the crease) before giving the decision.

### In this repository

- [`JupiterAssertionsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson02_assertions/JupiterAssertionsTest.java):
  equality, doubles with a delta, `assertAll`, `assertThrows`, collections and lines of text.
- [`AssertJAssertionsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson02_assertions/AssertJAssertionsTest.java):
  the same checks in AssertJ, plus **soft assertions** that collect every failure in a test and
  report them together.

Run the topic: `./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson02_assertions.**'`.

### Common mistake

Testing an exception with `try`, `catch` and an empty `catch` block. If no exception is thrown the
test still passes. Use `assertThrows`, which fails when nothing is thrown and hands you the
exception to check its message.

## Idea: the lifecycle (topic 3)

### What it is

Methods that JUnit calls around your tests: `@BeforeAll` and `@AfterAll` once per class,
`@BeforeEach` and `@AfterEach` around every single test. JUnit also makes a **new object** of the
test class for every test.

### Why we need it

Every test should start from the same clean state. Set-up code in `@BeforeEach` runs again before
each test, so one test cannot leave a mess for the next.

### Cricket comparison

Before each innings the ground staff roll the pitch and the umpires set new bails. Before the
whole match there is one toss. `@BeforeEach` is rolling the pitch; `@BeforeAll` is the toss.

### In this repository

- [`LifecycleTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson03_lifecycle/LifecycleTest.java)
  logs each method as it runs, so the order shows in the terminal.
- [`PerClassLifecycleTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson03_lifecycle/PerClassLifecycleTest.java)
  uses `@TestInstance(PER_CLASS)`: one object for all tests, so a field keeps its value between tests.
- [`LoginLifecycleTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson03_lifecycle/LoginLifecycleTest.java)
  is the same idea on a login flow.

The worked example's `InningsTest` has a `@BeforeEach` in each `@Nested` group, so every test
starts from the same scoreboard.

### Common mistake

Keeping state in a `static` field and expecting it to reset. Static fields belong to the class,
not the object, so they survive from test to test. Set state up in `@BeforeEach`.

## Idea: display names (topic 4)

### What it is

`@DisplayName("a single swaps the batters' ends")` gives a test a name in plain words. The report
shows it instead of the method name. A **display name generator** can build names for a whole class.

### Why we need it

Reports are read by testers, developers and managers. A sentence says what broke without opening
the code.

### Cricket comparison

The scoreboard says "Rohan Iyer 64 (58)", not "batter_4_runs". Same facts, in a form anyone in the
ground can read.

### In this repository

- [`DisplayNamesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson04_display_names/DisplayNamesTest.java)
  uses `ReplaceUnderscores`, so `divides_two_numbers` shows as "divides two numbers".
- [`IndicativeSentencesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson04_display_names/IndicativeSentencesTest.java)
  joins the class name and the method name into one sentence.

Run it and read the names in the terminal: `./mvnw test -Dtest=DisplayNamesTest`.

### Common mistake

A display name that says what the code does ("calls add") instead of what should happen ("adds
two numbers"). Name the behaviour, so the failure line reads as the broken rule.

## Try it yourself

1. In `CalculatorTest.subtractsAndMultiplies`, wrap the two checks in `assertAll` and make both
   wrong. Run it: the report shows both failures, not just the first.
2. Add `@DisplayName("adds 2 and 3")` to `addsTwoNumbers` and find the new name in the terminal.
3. Run `./mvnw test -Dtest=LifecycleTest` and write down the order of the log lines.

## Quiz

1. Which value goes first in `assertEquals`?
   <details><summary>Answer</summary>The expected value. The actual value, the one your code produced, goes second.</details>
2. Why is `assertAll` useful?
   <details><summary>Answer</summary>It runs every check inside it and reports every failure together. Without it the first failed check stops the test and hides the rest.</details>
3. How many times does `@BeforeEach` run in a class with three tests?
   <details><summary>Answer</summary>Three times, once before each test. <code>@BeforeAll</code> runs once.</details>
4. What does `@TestInstance(PER_CLASS)` change?
   <details><summary>Answer</summary>JUnit makes one object for all the tests in the class instead of a new one per test, so fields keep their values between tests, and <code>@BeforeAll</code> no longer has to be static.</details>

## Summary

- A test is a `@Test` method that arranges, acts and asserts.
- Expected first, actual second; `assertAll` reports every failure.
- `assertThrows` is the way to test an exception.
- `@BeforeEach` gives every test a clean start; JUnit makes a new object per test.
- Display names turn the report into sentences.

## Next

[Chapter 2: controlling what runs](02-controlling-what-runs.md). Interview questions for these topics
are in [interview-prep.md](../interview-prep.md).
