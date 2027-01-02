# Chapter 6: stronger tests, real services (topics 25 to 28)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Advanced
- **You need first:** [Chapter 4: framework skills](04-framework-skills.md). Docker for topics 26
  and 27 (without it those tests are skipped, not failed).
- **By the end you can:** tell whether your tests would notice a bug, test code against a real
  database and a real Kafka broker, and write a rule that holds for every input

## The big picture

```mermaid
flowchart TB
  Q{How good are<br/>my tests?} --> MUT[Mutation testing, PIT<br/>topic 25: plant small bugs]
  Q --> PROP[Property-based, jqwik<br/>topic 28: hundreds of inputs]
  R{Does my code work<br/>with the real service?} --> TC[Testcontainers<br/>topic 26: PostgreSQL in Docker]
  R --> KF[Kafka in Docker<br/>topic 27: events]
  TC & KF --> D[(Docker on your machine<br/>or the Linux CI runner)]
```

## Idea: mutation testing (topic 25)

### What it is

A tool called **PIT** makes many small changes to your code, one at a time: `>=` becomes `>`, a
`+ 3` disappears. Each changed copy is a **mutant**. If a test fails, the mutant is **killed**.
If every test still passes, it **survived**, and a real bug like it would go unnoticed.

### Why we need it

**Coverage** only says which lines ran during the tests. A test can run a line and check nothing.
Mutation testing asks the harder question: would the tests notice if this line were wrong?

### Cricket comparison

A coach who secretly moves one fielder a few metres before each ball, to see whether the captain
notices. A captain who never notices is not really watching the field. Surviving mutants are the
moves nobody noticed.

### In this repository

[`DeliveryFee.java`](../../src/main/java/io/github/logeshlodi/junit5/domain/DeliveryFee.java) is
tested twice, with the same line coverage:
[`WeakDeliveryFeeTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson25_mutation_testing/WeakDeliveryFeeTest.java)
lets mutants survive, and
[`StrongDeliveryFeeTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson25_mutation_testing/StrongDeliveryFeeTest.java)
kills them all. [mutation-testing.md](../mutation-testing.md) explains each survivor.

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation -DtargetTests='*WeakDeliveryFeeTest'
```

The second command fails on purpose: the profile asks for every mutant to be killed, and the weak
tests kill 4 of 7. The report is in `target/pit-reports/index.html`.

### Common mistake

Chasing 100% line coverage and stopping there. Check the edges too: exactly 50 euros, just below
it, and express on and off. That is what kills the mutants.

## Idea: Testcontainers (topic 26)

### What it is

**Testcontainers** is a library that starts a real service, here PostgreSQL 17, in a **Docker
container** for the tests, and removes it afterwards. A container is a small, throwaway computer
with one program in it.

### Why we need it

A fake database behaves like the real one only as far as you wrote it. Constraints, transactions
and SQL mistakes show up only on the real thing. Testcontainers gives every developer and every
CI run the same real database, with no installing.

### Cricket comparison

Playing a practice match on the actual final's pitch, not on a look-alike. Only the real pitch
shows how it really turns and bounces.

### In this repository

- [`PostgresPaymentRepositoryTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson26_testcontainers/PostgresPaymentRepositoryTest.java):
  save and read back, a rejected amount, a refund that rolls back, and more. The schema is
  [`payments-schema.sql`](../../src/test/resources/db/payments-schema.sql).
- [`SharedPostgres.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson26_testcontainers/SharedPostgres.java)
  starts one container for many classes.
- `@Testcontainers(disabledWithoutDocker = true)` skips the class with a reason when Docker is
  missing, as on the Windows CI runner.

```bash
./mvnw test -Dgroups=docker
```

More in [testcontainers.md](../testcontainers.md).

### Common mistake

Letting one test's rows stay in the table for the next test. Empty the tables in `@BeforeEach`,
as this test class does, so the order of tests never matters.

## Idea: event testing with Kafka (topic 27)

### What it is

**Kafka** passes messages, called **events**, from a **producer** to a **consumer** through a
**topic**. Here the events are payments (captured, refunded) and the consumer keeps a ledger.
The tests start a real Kafka broker in Docker with Testcontainers.

### Why we need it

Event systems fail in their own ways: events arrive twice, in a different order, or broken. The
tests prove the ledger stays right when that happens.

### Cricket comparison

The ball-by-ball feed that a scoring app receives. If the same ball arrives twice, the score must
not count it twice. If a garbled message arrives, it is put aside and the next balls still come
through. That is exactly what `duplicatesAreIgnored` and `poisonMessageGoesToDeadLetterTopic` check.

### In this repository

- [`KafkaEventsTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson27_kafka_events/KafkaEventsTest.java):
  order per key, duplicates, a **dead-letter topic** for broken messages, and a restart that
  carries on from the last saved position (the **offset**).
- [`LedgerTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson27_kafka_events/LedgerTest.java)
  tests the ledger rules with no Kafka at all.

More in [kafka-event-testing.md](../kafka-event-testing.md).

### Common mistake

Waiting for an event with `Thread.sleep`. The tests here use **Awaitility**, which checks again
and again until the event has arrived or the time is up.

## Idea: property-based testing (topic 28)

### What it is

Instead of a few examples, you write a **property**: a rule that must hold for every input, such as
"instalments always add up to the total". **jqwik** makes hundreds of inputs and tries them. When
one fails, it **shrinks** it to the smallest input that still fails.

### Why we need it

People pick the inputs they already thought about. A generator also tries the odd ones: zero, huge
numbers, long strings. Shrinking then hands you a failing case small enough to read.

### Cricket comparison

A bowling machine on random settings: any length, any line, any speed. A batter who survives
300 random balls has a sounder technique than one who faced six chosen ones.

### In this repository

[`PaymentPropertiesTest.java`](../../src/test/java/io/github/logeshlodi/junit5/lesson28_property_based/PaymentPropertiesTest.java)
checks card-number check digits, instalments, money formatting and a ledger that never goes
negative. jqwik is a second engine on the JUnit Platform, so Maven runs it with everything else.

```bash
./mvnw test -Dtest=PaymentPropertiesTest
```

More in [property-based-testing.md](../property-based-testing.md).

### Common mistake

Writing a property that repeats the code under test (computing the answer the same way as the
code). It then agrees with every bug. State a rule from outside: "parse after format gives back
the same value".

## Try it yourself

1. Run PIT on the weak tests (the second command above) and count the survivors in the report.
2. Read one surviving mutant, then find the test in `StrongDeliveryFeeTest` that kills it.
3. With Docker running, run `./mvnw test -Dgroups=docker`. Then stop Docker and run it again: the
   tests are skipped with a reason.

## Quiz

1. What does it mean when a mutant survives?
   <details><summary>Answer</summary>PIT changed the code and every test still passed, so a real bug like that change would go unnoticed.</details>
2. Why test against a real PostgreSQL instead of a fake?
   <details><summary>Answer</summary>Constraints, transactions and real SQL only behave correctly on the real database. A fake only does what you wrote into it.</details>
3. What is a dead-letter topic for?
   <details><summary>Answer</summary>A place for messages the consumer cannot read, with the reason, so one broken message does not stop all the ones after it.</details>
4. What does shrinking do?
   <details><summary>Answer</summary>When a property fails, jqwik makes the failing input smaller and smaller while it still fails, and reports the smallest one.</details>

## Summary

- Coverage says what ran; mutation testing says what the tests would notice.
- Testcontainers gives every run the same real service in Docker, and skips cleanly without it.
- Event tests check duplicates, order and broken messages.
- Properties state rules for every input; jqwik finds and shrinks the counter-example.

## Next

[Enterprise notes](../enterprise-notes.md) for how a company runs all this at scale, and the
[interview prep](../interview-prep.md). Back to the [learning order](README.md).
