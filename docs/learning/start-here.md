# Start here

This repository has 28 numbered topics, from your first `@Test` to mutation testing and Kafka.
Nobody needs all of it on day one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then steps 1 and 2 | Selenium, Grid, the Launcher API, Testcontainers, Kafka |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Steps 1 to 4 | Step 5; Docker topics until you have Docker |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on manual and automated testing | The worked example's "test it by hand first", then steps 1 to 3 | Extensions and parallel runs until step 3 feels easy |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Steps 4 to 6, then [interview prep](../interview-prep.md) | Step 0 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 25. See [Setup](../setup-and-troubleshooting.md).
- Nothing else for most topics: `./mvnw` downloads Maven and the libraries.
- A browser (Chrome, Firefox or Edge) only for the Selenium topics 17, 18 and 23.
- Docker only for topics 18 (a local Grid), 26 (PostgreSQL) and 27 (Kafka). Without Docker those
  tests are skipped with a reason, not failed.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-junit5.git
cd learn-junit5
./mvnw test -Dtest=CalculatorTest      # your first JUnit test, a minute or two the first time
./mvnw test -Dgroups=cricket           # the cricket worked example: 40 tests, no browser
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
