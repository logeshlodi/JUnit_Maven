package io.github.logeshlodi.junit5.lesson26_testcontainers;

import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * The singleton container pattern: one PostgreSQL for every test class that uses this holder,
 * started the first time a test asks for it, in place of one container per class.
 *
 * <p>There is no {@code stop()}: Testcontainers' cleanup container (Ryuk) removes it when the test
 * JVM ends. Suites with many database classes save minutes this way; the price is that classes
 * share the data, so each test must clean up or use its own rows.
 */
final class SharedPostgres {

    private static PostgreSQLContainer container;

    private SharedPostgres() {
    }

    static synchronized PostgreSQLContainer get() {
        if (container == null) {
            container = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"))
                    .withDatabaseName("shop")
                    .withInitScript("db/payments-schema.sql");
            container.start();
        }
        return container;
    }
}
