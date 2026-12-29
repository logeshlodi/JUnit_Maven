package io.github.logeshlodi.junit5.lesson26_testcontainers;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import javax.sql.DataSource;

/**
 * Plain JDBC code for the {@code payments} table, the kind of code that only a real database can
 * test well: it relies on PostgreSQL's {@code ON CONFLICT}, on a check constraint and on a
 * transaction. Schema: {@code src/test/resources/db/payments-schema.sql}.
 */
public class PaymentRepository {

    private final DataSource dataSource;

    public PaymentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Saves a payment once. A second save with the same reference changes nothing and returns
     * {@code false}: card networks resend messages, so the insert must be idempotent.
     */
    public boolean saveOnce(Payment payment) throws SQLException {
        String sql = """
                INSERT INTO payments (reference, merchant, amount, status) VALUES (?, ?, ?, ?)
                ON CONFLICT (reference) DO NOTHING""";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setString(1, payment.reference());
            insert.setString(2, payment.merchant());
            insert.setBigDecimal(3, payment.amount());
            insert.setString(4, payment.status().name());
            return insert.executeUpdate() == 1;
        }
    }

    public Optional<Payment> find(String reference) throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement select = connection.prepareStatement(
                        "SELECT reference, merchant, amount, status FROM payments WHERE reference = ?")) {
            select.setString(1, reference);
            try (ResultSet row = select.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Payment(row.getString("reference"), row.getString("merchant"),
                        row.getBigDecimal("amount"), Payment.Status.valueOf(row.getString("status"))));
            }
        }
    }

    /** The total of the merchant's captured payments; zero when there are none. */
    public BigDecimal capturedTotal(String merchant) throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement sum = connection.prepareStatement(
                        "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE merchant = ? AND status = 'CAPTURED'")) {
            sum.setString(1, merchant);
            try (ResultSet row = sum.executeQuery()) {
                row.next();
                return row.getBigDecimal(1);
            }
        }
    }

    /**
     * Refunds a captured payment and writes the audit row in one transaction: either both rows
     * change or neither does.
     */
    public void refund(String reference, String reason) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE payments SET status = 'REFUNDED' WHERE reference = ? AND status = 'CAPTURED'");
                    PreparedStatement audit = connection.prepareStatement(
                            "INSERT INTO payment_audit (reference, reason) VALUES (?, ?)")) {
                update.setString(1, reference);
                if (update.executeUpdate() != 1) {
                    throw new IllegalStateException("No captured payment " + reference);
                }
                audit.setString(1, reference);
                audit.setString(2, reason);
                audit.executeUpdate();
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public int auditRows(String reference) throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement count = connection.prepareStatement(
                        "SELECT COUNT(*) FROM payment_audit WHERE reference = ?")) {
            count.setString(1, reference);
            try (ResultSet row = count.executeQuery()) {
                row.next();
                return row.getInt(1);
            }
        }
    }
}
