# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full topic list with every class is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>a cricket match]
  WE --> S1[1. Foundations<br/>topics 1-4]
  S1 --> S2[2. Controlling what runs<br/>topics 5, 6, 12, 15]
  S2 --> S3[3. Many cases, little code<br/>topics 7-11]
  S3 --> S4[4. Framework skills<br/>topics 13, 14, 16-19, 23]
  S4 --> S5[5. Inside the framework<br/>topics 20-22, 24]
  S5 --> S6[6. Stronger tests, real services<br/>topics 25-28]
  S6 --> I[Interview prep]
```

One topic at a time is always `./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson07_parameterized.**'`
(change the package). The `%regex[...]` commands below run a whole step at once.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test -Dtest=CalculatorTest` | Change the expected `5` in `addsTwoNumbers` to `6` and read the failure | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: a cricket match](worked-example-cricket.md) | `./mvnw test -Dgroups=cricket` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [Foundations](01-foundations.md): a first test, assertions, lifecycle, display names | `./mvnw test -Dtest='%regex[.*lesson0[1-4]_.*]'` | Put three checks in one `assertAll` and make two of them fail | [Quiz](01-foundations.md#quiz), [interview sections 1 and 2](../interview-prep.md) |
| 2 | [Controlling what runs](02-controlling-what-runs.md): conditions, assumptions, tags, order, suites | `./mvnw test -Pno-browser -Dtest='%regex[.*lesson(0[56]\|1[25])_.*]'` | Tag one test `slow` and leave it out with `-DexcludedGroups=slow` | [Quiz](02-controlling-what-runs.md#quiz) |
| 3 | [Many cases, little code](03-many-cases-little-code.md): parameterized, nested, repeated, dynamic, timeouts | `./mvnw test -Dtest='%regex[.*lesson(0[7-9]\|1[01])_.*]'` | Add a row to `passwords.csv` | [Quiz](03-many-cases-little-code.md#quiz) |
| 4 | [Framework skills](04-framework-skills.md): extensions, parallel runs, Mockito, Selenium, Grid, JUnit 4 | `./mvnw test -Dtest='%regex[.*lesson(1[346-9]\|23)_.*]' -Dpractice.site=local` | Stub a different tax rate in `ShoppingCartMockitoTest` | [Quiz](04-framework-skills.md#quiz) |
| 5 | [Inside the framework](05-inside-the-framework.md): parameterized classes, your own conditions and templates, the Launcher API | `./mvnw test -Dtest='%regex[.*lesson2[0-24]_.*]'` | Add a country row to `CountryTaxClassTest` | [Quiz](05-inside-the-framework.md#quiz) |
| 6 | [Stronger tests, real services](06-stronger-tests-real-services.md): mutation testing, Testcontainers, Kafka, properties | `./mvnw test -Dtest='%regex[.*lesson2[5-8]_.*]'` | Run PIT on the weak tests and count the survivors | [Quiz](06-stronger-tests-real-services.md#quiz) |
| Next | [Enterprise notes](../enterprise-notes.md), [laptop files](../laptop-files.md) | `./mvnw verify` | Write a test for a class of your own | [Interview prep](../interview-prep.md) |

Steps 2 and 4 need a browser for the smoke suite and the Selenium tests; step 2's `-Pno-browser` leaves
them out. Step 6's PostgreSQL and Kafka tests need Docker and are skipped without it. At about an
hour a day, steps 0 to 3 take a week, and the rest another week or two.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command and read the report lines in the terminal. Each `@DisplayName` shows up there.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
