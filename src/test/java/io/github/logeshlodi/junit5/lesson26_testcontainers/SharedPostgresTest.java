package io.github.logeshlodi.junit5.lesson26_testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Uses {@link SharedPostgres}: no {@code @Testcontainers} extension, the holder starts the container
 * once. {@code @EnabledIfDockerAvailable} skips the class without Docker, as
 * {@code disabledWithoutDocker} does in {@link PostgresPaymentRepositoryTest}.
 */
@EnabledIfDockerAvailable
@Tag("docker")
@DisplayName("Topic 26: one shared PostgreSQL container (singleton pattern)")
class SharedPostgresTest {

    @Test
    @DisplayName("every caller gets the same running container")
    void sameContainerEveryTime() {
        PostgreSQLContainer first = SharedPostgres.get();

        assertThat(SharedPostgres.get()).isSameAs(first);
        assertThat(first.isRunning()).isTrue();
        assertThat(first.getDatabaseName()).isEqualTo("shop");
    }

    @Test
    @DisplayName("it is a real PostgreSQL 17 with the payments schema loaded")
    void realPostgresWithSchema() throws SQLException {
        PostgreSQLContainer postgres = SharedPostgres.get();

        try (Connection connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(),
                postgres.getPassword()); Statement sql = connection.createStatement()) {
            try (ResultSet version = sql.executeQuery("SHOW server_version")) {
                version.next();
                assertThat(version.getString(1)).startsWith("17.");
            }
            try (ResultSet table = sql.executeQuery("SELECT to_regclass('public.payments')")) {
                table.next();
                assertThat(table.getString(1)).isEqualTo("payments");
            }
        }
    }
}
