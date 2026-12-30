/**
 * Topic 27, testing event-driven code with Kafka: a real broker in Docker (Testcontainers), a
 * producer keyed by payment id, and a consumer under test that keeps a ledger. The tests cover what
 * goes wrong in event systems: ordering per key, duplicate delivery (at-least-once), a poison message
 * that must go to a dead-letter topic, and a restart that must neither lose nor repeat events. They
 * wait with Awaitility instead of {@code Thread.sleep}. {@code LedgerTest} checks the same rules
 * without Docker. Learning note and interview questions: {@code docs/kafka-event-testing.md}.
 */
package io.github.logeshlodi.junit5.lesson27_kafka_events;
