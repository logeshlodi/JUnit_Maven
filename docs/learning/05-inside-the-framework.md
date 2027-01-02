# Chapter 5: inside the framework (topics 20 to 22 and 24)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate to advanced
- **You need first:** [Chapter 4: framework skills](04-framework-skills.md), especially extensions
- **By the end you can:** run a whole class once per data row, give a team rule its own
  annotation, and start JUnit from your own code

## The big picture

```mermaid
flowchart LR
  subgraph Platform[JUnit Platform]
    L[Launcher<br/>topic 22] --> E1[Jupiter engine]
    L --> E2[Vintage engine]
    L --> E3[jqwik engine]
  end
  E1 --> PC["@ParameterizedClass<br/>topic 20"]
  E1 --> C[Your own condition<br/>topic 21]
  E1 --> TT["@TestTemplate<br/>topic 21"]
  E1 --> EP[More extension points<br/>topic 24]
  L --> LIS[Listener:<br/>every result]
  KIT[Engine Test Kit] -->|tests your extension| E1
```

The **JUnit Platform** is the part that finds and starts tests. **Engines** run them: Jupiter for
JUnit 5 and 6 tests, Vintage for JUnit 4, jqwik for property tests (topic 28). Maven, the IDE and
your own code all talk to the Platform through the **Launcher**.

## Idea: parameterized classes (topic 20)

### What it is

`@ParameterizedClass` runs a whole test class once per row of data. The row reaches the class
through its constructor or through fields marked `@Parameter`. An **argument converter** turns the
text in a row into your own type.

### Why we need it

Sometimes every test in a class should be checked for each country, currency or user role. One
parameterized method is not enough; the whole set of tests needs to repeat.

### Cricket comparison

The same fitness tests for every player in the squad. It is not one test with many players; it is
the whole set of tests (sprint, yo-yo, catching) run once per player.

### In this repository

- [`CountryTaxClassTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson20_parameterized_classes/CountryTaxClassTest.java)
  runs its three tests for India, the UK and Singapore.
- [`MoneyFieldInjectionTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson20_parameterized_classes/MoneyFieldInjectionTest.java)
  fills `@Parameter` fields, and
  [`MoneyConverter.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson20_parameterized_classes/MoneyConverter.java)
  turns text such as `"12.50 INR"` into a `Money` object.

```bash
./mvnw test -Dtest=CountryTaxClassTest
```

### Common mistake

Reaching for `@ParameterizedClass` when only one test varies. Use `@ParameterizedTest` on that one
method; the class version is for when every test shares the row.

## Idea: your own conditions and test templates (topic 21)

### What it is

- A **custom condition** is an extension that decides whether a test runs. Here the team rule
  "run only in these environments" becomes its own annotation, `@EnabledOnTestEnvironment`.
- A **test template** (`@TestTemplate`) is a test that runs once for each **context** a provider
  gives it, each with its own name, parameters and extensions.

### Why we need it

Teams repeat the same rules: "not in production", "only for card network X". An annotation with a
clear name is easier to read and to change than the same `if` copied into fifty tests.

### Cricket comparison

A playing condition written into the tournament rules: "a reserve day if rain stops the final".
Nobody decides it match by match; the rule is written once and every match follows it. A test
template is the same fixture played at each venue on the list.

### In this repository

- [`EnabledOnTestEnvironment.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson21_custom_conditions_templates/EnabledOnTestEnvironment.java)
  and [`TestEnvironmentCondition.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson21_custom_conditions_templates/TestEnvironmentCondition.java).
  The environment comes from the configuration parameter `test.env` (default `local`).
- [`CardNetworkTemplateTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson21_custom_conditions_templates/CardNetworkTemplateTest.java)
  with [`CardNetworkContexts.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson21_custom_conditions_templates/CardNetworkContexts.java):
  one run per card network, checked with the Luhn rule.

```bash
./mvnw test -Dtest=EnvironmentConditionTest
./mvnw test -Dtest=EnvironmentConditionTest -Dtest.env=production-like
```

JUnit reads a configuration parameter from a system property of the same name when no other
setting gives it, so `-Dtest.env=...` on the command line is enough.

### Common mistake

A custom condition that throws when the setting is missing. It should fall back to a default and
say in the skip reason what it used, as `TestEnvironmentCondition` does.

## Idea: the Launcher API and the Engine Test Kit (topic 22)

### What it is

- The **Launcher API** lets your own Java code find tests, filter them by tag and run them, with a
  **listener** that hears every result.
- The **Engine Test Kit** runs tests inside a test, so you can check that your extension skips,
  passes or fails the right tests.

### Why we need it

Tools such as Maven and IDEs use the Launcher. You need it yourself to build a custom runner or a
report. The Test Kit is how you test an extension before the whole team depends on it.

### Cricket comparison

The match referee's report. The referee does not play; the referee watches every ball and writes
down what happened. A listener is the referee's notebook. The Test Kit is a practice match played
to check that a new rule works before the season.

### In this repository

- [`ProgrammaticRunner.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson22_launcher_api/ProgrammaticRunner.java)
  uses `LauncherFactory.create()`, selectors and a tag filter.
- [`ResultCollector.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson22_launcher_api/ResultCollector.java)
  is the listener.
- [`LauncherApiTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson22_launcher_api/LauncherApiTest.java)
  and [`EngineTestKitTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson22_launcher_api/EngineTestKitTest.java)
  check both.

```bash
./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson22_launcher_api.**'
```

### Common mistake

Testing an extension only by running a real test class and looking at the terminal. The Test Kit
gives you counts (started, succeeded, skipped) that an assertion can check.

## Idea: more extension points (topic 24)

### What it is

Extensions can do more than run before and after a test: fill in fields of the test object
(`TestInstancePostProcessor`), wrap the call to each test method (`InvocationInterceptor`), or
decide what to do with an error (`TestExecutionExceptionHandler`). `@Isolated` runs a class with no
other test at the same time.

### Why we need it

These are the hooks behind real frameworks: injecting settings, counting calls, turning one known
harmless error into a pass. Knowing them helps you read framework code at work.

### Cricket comparison

Specialist coaches. The batting coach, the fielding coach and the physio each step in at a
different moment of the day. Each extension point is a different moment where JUnit lets your
code step in.

### In this repository

[`ExtensionPointsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson24_extension_points/ExtensionPointsTest.java):
four small extensions, each a nested class in the same file, used by three tests.

```bash
./mvnw test -Dtest=ExtensionPointsTest
```

### Common mistake

Using an exception handler to turn every failure into a pass. Only handle one exact, known error,
and let every other error fail the test.

## Try it yourself

1. Add a row `"AU, 0.10, 110.00"` to `CountryTaxClassTest`'s `@CsvSource` and to its rate table.
   Run it and count the new tests.
2. Run `EnvironmentConditionTest` with and without `-Dtest.env=production-like` and
   compare which test is skipped.
3. Read `ProgrammaticRunner` and find the line that applies the tag filter.

## Quiz

1. What is the difference between `@ParameterizedTest` and `@ParameterizedClass`?
   <details><summary>Answer</summary>The first repeats one method per row. The second repeats every test in the class per row.</details>
2. What do the Platform, an engine and the Launcher each do?
   <details><summary>Answer</summary>The Platform finds and starts tests. An engine (Jupiter, Vintage, jqwik) knows how to run one kind of test. The Launcher is the entry point that Maven, IDEs and your own code use.</details>
3. How do you test your own extension?
   <details><summary>Answer</summary>With the Engine Test Kit: run a small test class through it and assert on the counts of started, succeeded, failed and skipped tests.</details>
4. When would you mark a class `@Isolated`?
   <details><summary>Answer</summary>When it changes something global, such as a system setting, so no other test may run at the same time.</details>

## Summary

- `@ParameterizedClass` repeats a whole class per row.
- A team rule becomes an annotation with a custom condition.
- A test template runs once per context from a provider.
- The Launcher runs tests from code; the Test Kit tests your extensions.
- Extension points let your code step in at each moment of a test.

## Next

[Chapter 6: stronger tests, real services](06-stronger-tests-real-services.md). Interview questions
are in [interview-prep.md](../interview-prep.md).
