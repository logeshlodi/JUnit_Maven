# Event-driven testing with Kafka

**What:** Topic 27 tests a Kafka consumer (`LedgerConsumer`) that turns payment events into a
ledger, against a real Kafka broker started by Testcontainers (`apache/kafka-native:4.1.1`).
`LedgerTest` checks the same rules without Docker.

**Why:** Microservices in payments, retail and banking talk through events: payment authorised,
captured, refunded. Bugs in these systems are rarely in one service; they are in the space between
them. An event arrives twice, arrives out of order, never arrives, or cannot be read and blocks
everything behind it. A unit test with a mocked consumer cannot show any of that, because it does
not have partitions, offsets, consumer groups or redelivery. A real broker in a container does, and
starts in about a second.

**What the tests prove:**

| Test | Risk it covers |
| --- | --- |
| `orderIsKeptPerPayment` | Kafka keeps order only inside a partition. The key (payment id) chooses the partition, so a capture is never processed before its authorisation. Three partitions make the test meaningful. |
| `duplicatesAreIgnored` | Delivery is at least once. The consumer remembers event ids, so a redelivered capture is not counted twice. |
| `poisonMessageGoesToDeadLetterTopic` | A record that cannot be parsed would be retried for ever and block the partition. It goes to `<topic>.dlq` with the reason in a header, and later events still flow. |
| `restartResumesFromCommittedOffset` | Offsets are committed after processing. After a restart the consumer reads only what it had not finished: nothing lost, nothing repeated. |
| `sendIsAcknowledged` | `acks=all` with an idempotent producer: the send returns the partition and offset once the broker has the record. |

| File | What it shows |
| --- | --- |
| `PaymentEvent` | the event, its wire format, and parsing that rejects poison messages |
| `PaymentEventProducer` | key = payment id, `acks=all`, `enable.idempotence=true` |
| `LedgerConsumer` | manual commits after processing, dead-letter topic with an error header |
| `Ledger` | the idempotent consumer: duplicates by event id are ignored |
| `KafkaEventsTest` | a topic and consumer group per test, Awaitility instead of sleeps, a checker consumer that reads the DLQ |

## Run it

Docker must be running, as for topic 26.

```bash
./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson27_kafka_events.**'
```

Without Docker, `KafkaEventsTest` is skipped and `LedgerTest` still runs. In CI the Linux job fails
if the Kafka tests were skipped.

Try it: set `ENABLE_AUTO_COMMIT_CONFIG` to `true` in `LedgerConsumer` and remove `commitSync()`, then
run the restart test a few times. Or send every event with the key `null` and watch the ordering test
fail, because the events now spread over three partitions.

## How to test event-driven systems

- **Wait for outcomes, never sleep.** `await().atMost(20s).untilAsserted(...)` polls until the
  assertion holds and fails with the last value seen. A sleep is either too short (flaky) or too long (slow).
- **Isolate each test.** A new topic name and consumer group per test, so no test reads another's events.
- **Assert on the effect, then on the topic.** Check the ledger (the business result) first; read
  the dead-letter topic with a separate consumer to check what the code wrote.
- **Test the failure paths on purpose:** duplicates, wrong order on different keys, poison messages,
  restarts, a slow consumer (rebalance), a broker restart.
- **Keep business rules in plain classes** (`Ledger`) and test them without Kafka; use the broker test
  for the wiring.
- **Contract of the event**: in real systems the event schema lives in a schema registry (Avro, JSON
  Schema, Protobuf) and a compatibility check runs in CI, so a producer change cannot break consumers.

## Interview questions

**Beginner**
- *Topic, partition, offset?* A topic is a named stream; it is split into partitions for parallelism;
  each record in a partition has an increasing offset. Consumers remember the offset they reached.
- *What is a consumer group?* Consumers sharing a group id share the partitions: each partition is read
  by one member. A second group reads the same topic independently. (`group` in `KafkaEventsTest`)
- *Does Kafka keep order?* Only within one partition. Send related events with the same key.
- *Why not `Thread.sleep` in an async test?* It makes the test slow and still flaky. Poll for the
  result with a timeout (Awaitility).
- *How do you get a broker for a test?* Testcontainers `KafkaContainer`, which gives
  `getBootstrapServers()` on a random port.

**Intermediate**
- *At-most-once, at-least-once, exactly-once?* Commit before processing: a crash loses records (at most
  once). Commit after: a crash replays them (at least once), so consumers must be idempotent.
  Exactly-once needs Kafka transactions and is limited to Kafka-to-Kafka flows.
- *What makes a consumer idempotent?* It recognises an event it has seen (event id, or a natural key
  such as payment id plus state) and does not apply it again. (`Ledger.apply`)
- *What is a dead-letter topic?* Where records that fail permanently go, with the reason, so they do not
  block the partition and can be inspected or replayed later.
- *What do `acks=all` and `enable.idempotence` do?* The send is confirmed only when all in-sync replicas
  have the record, and producer retries do not write duplicates.
- *How do you test what a service publishes?* Subscribe a separate test consumer with its own group
  from the earliest offset and wait for the expected records (`readAll`).

**Advanced**
- *A capture is processed before its authorisation in production. Where do you look?* Keys (were the
  events keyed by something else?), the number of partitions changing, retries with
  `max.in.flight.requests` above 1 without idempotence, or two producers for one entity.
- *How would you test a rebalance?* Start a second consumer in the same group while records flow and
  assert that no record is lost or applied twice (with an idempotent consumer, duplicates may arrive
  but must not change the result).
- *Schema evolution?* Add fields as optional with defaults, never rename or remove required ones;
  enforce it with the schema registry's compatibility mode and a CI check on the schema change.
- *How do you test ordering and timing without flakiness?* Make the order observable (history per key),
  assert on the final state with a timeout, and do not rely on timing between different keys.
- *Contract testing for events?* Pact supports message pacts: the consumer states the event shape it
  needs, the provider's build verifies it produces that shape. It complements a schema registry.
- *Retry topics?* For temporary failures (a downstream API is down) a consumer can publish to
  `retry-1m`, `retry-10m` topics before the DLQ. Test that each attempt happens and the DLQ gets the record last.

**Common mistakes:** one topic shared by all tests; `Thread.sleep(5000)`; asserting on the order
of events with different keys; auto-commit with a consumer that can crash mid-batch; swallowing parse
errors so poison messages vanish; testing only with a mocked `KafkaConsumer`.

### Official documentation

- [Apache Kafka documentation](https://kafka.apache.org/documentation/)
- [Testcontainers Kafka module](https://java.testcontainers.org/modules/kafka/)
- [Awaitility](https://github.com/awaitility/awaitility/wiki/Usage)
