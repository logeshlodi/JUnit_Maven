# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with this repository on it helps, see [Setup](../setup-and-troubleshooting.md).
- **By the end you can:** explain what testing, a unit test and JUnit are, and run your first test

## The big picture

```mermaid
flowchart LR
  C[Your code<br/>src/main/java] --> T[Your test<br/>src/test/java]
  T -->|"@Test methods"| J[JUnit finds and runs them]
  J --> A{Each assert:<br/>expected = actual?}
  A -->|yes| P[Pass]
  A -->|no| F[Fail, with a message]
  P & F --> R[Report<br/>target/surefire-reports]
```

You write a little code that uses your real code and checks the answer. JUnit finds those checks,
runs them, and tells you which passed and which failed.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`lesson01_basics/CalculatorTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson01_basics/CalculatorTest.java):
it checks that 2 + 3 is 5.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person tries the software by hand. In automated testing a program does the
steps and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in seconds, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking (Hawk-Eye) follows every ball the same way, every time, all day. A commentator's eye
is better at noticing something new and odd. Teams use both, and so do testers: automation for the
repeated checks, people for exploring.

### In this repository

This whole repository is automated tests. `./mvnw verify` runs all of them. The
[cricket worked example](worked-example-cricket.md) shows the same checks done by hand first, in a
table, then by JUnit tests.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: a unit test

### What it is

A unit test checks one small piece of code, such as one method, on its own. It needs no browser,
no database and no network, so it runs in a few milliseconds.

### Why we need it

Small, fast tests tell you exactly what broke. When a unit test called "strike rate of 64 off 58
is 110.3" fails, you know where to look straight away.

### Cricket comparison

Net practice. A batter faces one bowler in the nets to work on one shot, long before the match.
A unit test is net practice for one method. A full match is the big, slow test at the end.

### In this repository

The classes under test are small and live in
[`src/main/java`](../../src/main/java/io/github/logeshlodi/junit5/domain): `Calculator`,
`PasswordPolicy`, `ShoppingCart`, `DeliveryFee`. Their tests live in `src/test/java`, one package per topic.

### Common mistake

Testing many things in one test. When it fails you do not know which part broke. One behaviour per
test, with a name that says which behaviour.

## Idea: JUnit

### What it is

JUnit is the most used test framework for Java. You mark a method with `@Test`, and JUnit finds
it, runs it, and reports pass or fail. This repository uses JUnit 6 with the **Jupiter** API, the
same API as JUnit 5.

### Why we need it

Without a framework, you would write your own code to find tests, run them, catch failures and
print a report. JUnit does all of that, the same way in every Java project and every IDE.

### Cricket comparison

JUnit is the match referee and the scorer together. It makes sure every ball (every test) is
bowled, records what happened, and hands out the scorecard at the end. It does not bat or bowl:
your test code does that.

### In this repository

[`pom.xml`](../../pom.xml) brings JUnit in through the `junit-bom`, so every JUnit part has the
same version. [`junit-platform.properties`](../../src/test/resources/junit-platform.properties)
holds JUnit's settings for every run.

### Common mistake

Mixing JUnit 4 and Jupiter imports. `org.junit.Test` is JUnit 4; `org.junit.jupiter.api.Test` is
Jupiter. Use the Jupiter one. Topic 19 shows the old style on purpose, to compare.

## Idea: arrange, act, assert

### What it is

Every test has three parts: **arrange** (set up what you need), **act** (call the one thing you
test) and **assert** (check the result). An **assertion** is the line that checks, such as
`assertEquals(5, sum)`.

### Why we need it

Three clear parts make a test easy to read. When it fails, the assertion's message says what was
expected and what came back.

### Cricket comparison

A bowler's run-up, delivery and appeal. Set up at the top of the mark, bowl one ball, then ask the
umpire "How's that?". The appeal is the assertion: out or not out.

### In this repository

`CalculatorTest.addsTwoNumbers` has the three parts marked with comments. Run it:

```bash
./mvnw test -Dtest=CalculatorTest
```

Then open `target/surefire-reports` to see one file per test class.

### Common mistake

A test with no assert. It calls the code but checks nothing, so it passes even when the code is
wrong. Every test needs at least one assertion that could fail.

## Idea: Java and Maven

### What it is

- **Java** is the programming language the code and the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.

### Why we need it

JUnit is a library. You need a language to write tests in, and a tool that gets the library and
runs the tests on any computer the same way.

### Cricket comparison

Java is the player's skill, and Maven is the kit bag that brings everything to the ground: the
bat, the pads and the right size of gloves. `./mvnw` makes sure everyone carries the same bag.

### In this repository

`./mvnw test` compiles `src/main/java` and `src/test/java`, then runs every test. Each library line
in [`pom.xml`](../../pom.xml) says why it is there.

### Common mistake

Installing Maven by hand and getting a different version. Use `./mvnw` (`mvnw.cmd` on Windows):
everyone then builds with the same Maven.

## Try it yourself

1. Run `./mvnw test -Dtest=CalculatorTest` and count how many tests ran.
2. Open [`Calculator.java`](../../src/main/java/io/github/logeshlodi/junit5/domain/Calculator.java)
   and find the `add` method. Then find where `CalculatorTest` calls it.
3. In `CalculatorTest.addsTwoNumbers`, change the expected `5` to `6`, run the test again, and read
   the failure message. Put it back afterwards.

## Quiz

1. What are the three parts of a test?
   <details><summary>Answer</summary>Arrange (set up), act (call the code under test), assert (check the result).</details>
2. Where does the code under test live, and where do its tests live?
   <details><summary>Answer</summary>The code in <code>src/main/java</code>, the tests in <code>src/test/java</code>. Only the code is shipped; the tests stay behind.</details>
3. Which `@Test` import is JUnit Jupiter's?
   <details><summary>Answer</summary><code>org.junit.jupiter.api.Test</code>. <code>org.junit.Test</code> is JUnit 4.</details>
4. Does "all tests passed" mean the software has no bugs?
   <details><summary>Answer</summary>No. It means the things the tests check work. Bugs can hide where no test looks.</details>

## Summary

- Testing compares what happens with what should happen.
- A unit test checks one small piece of code, fast and on its own.
- JUnit finds `@Test` methods, runs them and writes the report.
- A test arranges, acts and asserts.
- `./mvnw` builds and runs everything.

## Next

[Worked example: a cricket match](worked-example-cricket.md), then
[Chapter 1: foundations](01-foundations.md).
