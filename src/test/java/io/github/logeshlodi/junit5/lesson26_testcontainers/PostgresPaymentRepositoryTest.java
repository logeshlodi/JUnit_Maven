package io.github.logeshlodi.junit5.lesson26_testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import io.github.logeshlodi.junit5.lesson26_testcontainers.Payment.Status;

/**
 * {@link PaymentRepository} against a real PostgreSQL 17 in Docker.
 *
 * <ul>
 *   <li>{@code @Testcontainers} is the JUnit extension that starts and stops the containers in
 *       {@code @Container} fields. {@code disabledWithoutDocker = true} skips the class (with a
 *       reason) on a machine without Docker, such as the Windows CI runner.</li>
 *   <li>The field is {@code static}, so one container serves every test in the class. A non-static
 *       field would start a new container for each test: cleaner, but much slower.</li>
 *   <li>{@code withInitScript} loads the schema. Real projects run their Flyway or Liquibase
 *       migrations here instead, so the tests also prove the migrations work.</li>
 *   <li>The image has a fixed tag ({@code postgres:17-alpine}), never {@code latest}: the tests
 *       should use the same major version as production.</li>
 * </ul>
 * Each test starts from empty tables ({@code TRUNCATE} in {@code @BeforeEach}), so the order of the
 * tests does not matter.
 */
@Testcontainers(disabledWithoutDocker = true)
@Tag("docker")
@DisplayName("Topic 26: PaymentRepository on a real PostgreSQL (Testcontainers)")
class PostgresPaymentRepositoryTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"))
            .withInitScript("db/payments-schema.sql");

    static PGSimpleDataSource dataSource;
    PaymentRepository repository;

    @BeforeAll
    static void connect() {
        // The container picks a free port on the host; never hard-code 5432.
        dataSource = new PGSimpleDataSource();
        dataSource.setUrl(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
    }

    @BeforeEach
    void emptyTables() throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement sql = connection.createStatement()) {
            sql.execute("TRUNCATE payment_audit, payments RESTART IDENTITY");
        }
        repository = new PaymentRepository(dataSource);
    }

    @Test
    @DisplayName("a saved payment can be read back with the same values")
    void savesAndReadsBack() throws SQLException {
        Payment payment = new Payment("ref-1", "Coffee Corner", new BigDecimal("4.50"), Status.AUTHORISED);

        assertThat(repository.saveOnce(payment)).isTrue();

        assertThat(repository.find("ref-1")).contains(payment);
        assertThat(repository.find("missing")).isEmpty();
    }

    @Test
    @DisplayName("saving the same reference twice keeps one row (ON CONFLICT DO NOTHING)")
    void secondSaveWithSameReferenceIsIgnored() throws SQLException {
        Payment first = new Payment("ref-2", "Coffee Corner", new BigDecimal("4.50"), Status.CAPTURED);
        Payment resent = new Payment("ref-2", "Coffee Corner", new BigDecimal("999.00"), Status.CAPTURED);

        assertThat(repository.saveOnce(first)).isTrue();
        assertThat(repository.saveOnce(resent)).isFalse();

        assertThat(repository.find("ref-2")).get().extracting(Payment::amount).isEqualTo(new BigDecimal("4.50"));
    }

    @Test
    @DisplayName("the database's check constraint rejects a zero amount")
    void checkConstraintRejectsZeroAmount() {
        Payment zero = new Payment("ref-3", "Coffee Corner", BigDecimal.ZERO, Status.AUTHORISED);

        assertThatThrownBy(() -> repository.saveOnce(zero))
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("payments_amount_check");
    }

    @Test
    @DisplayName("the captured total adds up captured payments only, per merchant")
    void capturedTotalCountsCapturedPaymentsOnly() throws SQLException {
        repository.saveOnce(new Payment("a", "Book Shop", new BigDecimal("10.00"), Status.CAPTURED));
        repository.saveOnce(new Payment("b", "Book Shop", new BigDecimal("2.25"), Status.CAPTURED));
        repository.saveOnce(new Payment("c", "Book Shop", new BigDecimal("50.00"), Status.AUTHORISED));
        repository.saveOnce(new Payment("d", "Coffee Corner", new BigDecimal("3.00"), Status.CAPTURED));

        assertThat(repository.capturedTotal("Book Shop")).isEqualByComparingTo("12.25");
        assertThat(repository.capturedTotal("Nobody")).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("a refund changes the status and writes one audit row")
    void refundWritesAuditRow() throws SQLException {
        repository.saveOnce(new Payment("ref-5", "Book Shop", new BigDecimal("20.00"), Status.CAPTURED));

        repository.refund("ref-5", "Customer returned the book");

        assertThat(repository.find("ref-5")).get().extracting(Payment::status).isEqualTo(Status.REFUNDED);
        assertThat(repository.auditRows("ref-5")).isEqualTo(1);
    }

    @Test
    @DisplayName("a failed refund rolls back: the status stays CAPTURED and no audit row is left")
    void failedRefundRollsBack() throws SQLException {
        repository.saveOnce(new Payment("ref-6", "Book Shop", new BigDecimal("20.00"), Status.CAPTURED));

        // reason is NOT NULL, so the audit insert fails after the status update already ran.
        assertThatThrownBy(() -> repository.refund("ref-6", null)).isInstanceOf(SQLException.class);

        assertThat(repository.find("ref-6")).get().extracting(Payment::status).isEqualTo(Status.CAPTURED);
        assertThat(repository.auditRows("ref-6")).isZero();
    }
}
