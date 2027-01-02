# Worked example: a cricket match

Your first real tests, one step at a time, on numbers you already know how to read: a one-day
match's scorecard. About 30 minutes. No browser, no database, no Docker. The teams and players are
made up.

- **Code under test:** [`StrikeRate`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/StrikeRate.java),
  [`Overs`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/Overs.java),
  [`NetRunRate`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/NetRunRate.java),
  [`Innings`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/Innings.java)
  and [`BatterScore`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/BatterScore.java)
- **Test data:** [`src/test/resources/data/cricket-batters.csv`](../../src/test/resources/data/cricket-batters.csv)
- **Tests:** [`lesson00_cricket_worked_example`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example),
  40 tests in four classes, all tagged `cricket`
- **Run it all:** `./mvnw test -Dgroups=cricket`

## The match

Mumbai Mavericks made 250 in their 50 overs. Chennai Chargers need 251 to win. After 32 overs they
are 182 for 3. Rohan Iyer (64 off 58 balls) and Kabir Nair (31 off 37) are batting. Over 33 goes
4, 1, 0, 6, 2, 1.

Three cricket rules matter for the tests:

- An over has 6 legal balls, so `32.4` overs means 32 overs and 4 balls: 196 balls, not a decimal.
- An odd number of runs (1, 3, 5) swaps the batters' ends, so the other batter faces the next ball.
- At the end of every over the ends swap too, because the next over is bowled from the other end.

```mermaid
flowchart LR
  CSV[cricket-batters.csv<br/>one row per batter] --> SRT[StrikeRateTest<br/>steps 1 to 3]
  SRT --> SR[StrikeRate]
  NRT[NetRunRateTest<br/>step 4] --> OV[Overs] & NRR[NetRunRate]
  IT["InningsTest<br/>step 5: @Nested"] --> INN[Innings]
  OBO["OverByOverTest<br/>step 6: @TestFactory"] --> INN
  INN --> BS[BatterScore] --> SR
  INN --> OV
```

The classes under test live next to their tests, in `src/test/java`, because they exist only for
this lesson. In a real project they would be in `src/main/java`.

## Step 0: test it by hand first

Before any code, write down what you expect, the way a scorer would check a scorecard:

| You check | You expect |
| --- | --- |
| Rohan Iyer's strike rate, 64 off 58 | `64 × 100 ÷ 58 = 110.34`, shown as `110.3` |
| A batter on 0 off 0 balls | `0.0`, not a crash |
| 48.2 overs, counted in balls | `48 × 6 + 2 = 290` |
| After 32 overs, chasing 251 | `Need 69 runs from 108 balls` |
| After the first ball of over 33 (a FOUR) | `CHE 186/3`, `32.1` overs, Iyer still on strike |
| After the whole of over 33 | `CHE 196/3`, `33.0` overs, Nair on strike for over 34 |

This table is a set of **test cases**: what to do and what should happen. The steps below turn each
row into a JUnit test.

## Step 1: a first test (arrange, act, assert)

A strike rate is runs for every 100 balls, to one decimal place.
[`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/StrikeRate.java):

```java
return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
```

The first test in
[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/StrikeRateTest.java)
has the three parts of every test:

```java
@Test
@DisplayName("Rohan Iyer, 64 off 58 balls, has a strike rate of 110.3")
void rohanIyer() {
    int runs = 64;                                          // arrange
    int balls = 58;

    String strikeRate = StrikeRate.of(runs, balls).toString();   // act

    assertEquals("110.3", strikeRate);                      // assert
}
```

Run it: `./mvnw test -Dtest=StrikeRateTest`. The `@DisplayName` is the line you read in the report.

## Step 2: the edges, and exceptions

A good tester checks the edges a scorer knows. Before the first ball a batter has faced 0 balls,
and dividing by 0 would crash, so the code returns `0.0`. Negative runs are impossible, so the code
refuses them, and the test checks both the exception and its message:

```java
IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> StrikeRate.of(-1, 10));

assertEquals("Runs and balls cannot be negative: -1 off 10", error.getMessage());
```

## Step 3: one test, every batter (test data from a CSV file)

The batting card is a small table, so it lives in a CSV file:

```csv
batter,runs,balls,strikeRate
Arjun Mehta,52,61,85.2
Rohan Iyer,64,58,110.3
```

One test method reads every row, and the report shows one line per batter:

```java
@ParameterizedTest(name = "{0}: {1} off {2} is {3}")
@CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
void matchesTheScorecard(String batter, int runs, int balls, String strikeRate) {
    assertEquals(strikeRate, StrikeRate.of(runs, balls).toString(), batter);
}
```

This is **data-driven testing**: add a batter to the file and you have a new test, with no new code.

## Step 4: overs are not decimals (more data, and assertAll)

[`NetRunRateTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/NetRunRateTest.java)
checks [`Overs`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/Overs.java)
with a small table written in the test (`@CsvSource`), and refuses what no scoreboard would show
(`32.6`, `-1.0`, `thirty`) with `@ValueSource`.

Then it checks **net run rate**, the points-table tie-breaker: runs scored per over minus runs
given away per over. 251 in 48.2 overs against 250 in 50 is `251 ÷ (290 ÷ 6) − 250 ÷ 50 = 0.193`.
`assertAll` runs every check and reports every failure, not only the first:

```java
assertAll("Chennai Chargers v Mumbai Mavericks",
        () -> assertEquals(290, faced.balls(), "balls faced"),
        () -> assertEquals("48.2", faced.toString(), "overs on the scoreboard"),
        () -> assertEquals("0.193", NetRunRate.of(251, faced, 250, bowled).toString(), "net run rate"));
```

The points table for four teams is a text block in `@CsvSource`, one row per team.

## Step 5: one group per innings (@Nested and @BeforeEach)

[`InningsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/InningsTest.java)
has a `@Nested` class for each innings. Each has its own `@BeforeEach`, so every test starts from
the same scoreboard:

```java
@BeforeEach
void scoreAfter32Overs() {
    chennai = Innings.resume("CHE", 182, 3, Overs.parse("32.0"),
            new BatterScore("Rohan Iyer", 64, 58), new BatterScore("Kabir Nair", 31, 37));
}
```

Inside the chase, a third group bowls the whole of over 33 in its own `@BeforeEach`, then checks
the score and who faces next. The single off the last ball swaps the ends, and the end of the over
swaps them back, so Kabir Nair, on 40 off 41, faces over 34. The report reads like the match:

```text
Worked example: Chennai Chargers v Mumbai Mavericks
  First innings: Mumbai Mavericks bat
  Second innings: Chennai Chargers chase 251
    after the whole of over 33: 4, 1, 0, 6, 2, 1
```

## Step 6: one test per ball (@TestFactory)

[`OverByOverTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson00_cricket_worked_example/OverByOverTest.java)
makes its tests while it runs, one per ball, like a commentary feed that sends one line per ball:

```java
return OVER_33.stream().map(ball -> dynamicTest(
        ball.overs() + ": " + ball.runs() + " run(s), " + ball.score() + ", " + ball.striker() + " on strike",
        () -> {
            chennai.ball(ball.runs());
            assertEquals(ball.score(), chennai.score());
            assertEquals(ball.overs(), chennai.overs().toString());
            assertEquals(ball.striker(), chennai.striker());
        }));
```

The six balls share one `Innings` and run in order, because each ball follows the one before.

## Step 7: run only the cricket tests (tags)

Every class here has `@Tag("cricket")`, so one command runs the whole example and nothing else:

```bash
./mvnw test -Dgroups=cricket
```

## Break it on purpose

Each change below should make exactly one test fail. Make it, run `./mvnw test -Dgroups=cricket`,
read the failure, then put it back.

1. In `cricket-batters.csv`, change Rohan Iyer's runs from 64 to 65. Only his CSV row fails.
2. In `StrikeRate.of`, change `BigDecimal.ZERO.setScale(1)` to `BigDecimal.ZERO`. Only the
   "0.0 before the first ball" test fails: the answer is now `0`, not `0.0`.
3. In `OverByOverTest`, change the striker after ball `32.2` from `"Kabir Nair"` to
   `"Rohan Iyer"`. Only that ball's test fails, because a single swaps the ends.

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | `@Test`, arrange, act, assert, `@DisplayName` | [Chapter 0](00-start-from-zero.md), [Chapter 1](01-foundations.md) |
| 2 | `assertThrows`, edge cases | [Chapter 1](01-foundations.md) |
| 3 | `@ParameterizedTest` with a CSV file | [Chapter 3](03-many-cases-little-code.md) |
| 4 | `@CsvSource`, `@ValueSource`, `assertAll` | [Chapter 1](01-foundations.md), [Chapter 3](03-many-cases-little-code.md) |
| 5 | `@Nested`, `@BeforeEach` | [Chapter 1](01-foundations.md), [Chapter 3](03-many-cases-little-code.md) |
| 6 | `@TestFactory`, dynamic tests | [Chapter 3](03-many-cases-little-code.md) |
| 7 | `@Tag` and `-Dgroups` | [Chapter 2](02-controlling-what-runs.md) |
