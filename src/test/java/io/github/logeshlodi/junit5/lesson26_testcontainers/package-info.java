/**
 * Topic 26, Testcontainers: tests against a real PostgreSQL that runs in Docker for the length of
 * the test class, instead of an in-memory fake. {@code PaymentRepository} is plain JDBC code;
 * {@code PostgresPaymentRepositoryTest} checks it against the real database (constraints,
 * {@code ON CONFLICT}, transactions), and {@code SharedPostgresTest} shows the singleton pattern
 * that teams use to start one container for many classes. Without Docker the tests are skipped.
 * Learning note and interview questions: {@code docs/testcontainers.md}.
 */
package io.github.logeshlodi.junit5.lesson26_testcontainers;
