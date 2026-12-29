# Testcontainers: tests with a real database

**What:** [Testcontainers](https://java.testcontainers.org/) is a Java library that starts real
services (PostgreSQL, MySQL, Kafka, Redis, a browser, any Docker image) in Docker containers for a
test, and removes them afterwards. Topic 26 tests JDBC code against a real PostgreSQL 17.

**Why:** In-memory databases such as H2 are fast, but they are not your production database. They
accept SQL that PostgreSQL rejects and reject SQL that only PostgreSQL has (`ON CONFLICT`, `JSONB`,
its own error codes). A test against a fake can pass while the real query fails. With
Testcontainers every developer and every CI run gets the same real database, with nothing to
install and no shared test server that someone else's data can break. This is the usual way to
test repositories, migrations and services in backend and API testing.

**How it works:**

1. `@Testcontainers` (the JUnit Jupiter extension) finds `@Container` fields and starts them before
   the tests. A `static` field means one container for the whole class.
2. `PostgreSQLContainer` waits until the database accepts connections, then gives you
   `getJdbcUrl()`, `getUsername()` and `getPassword()`. The port on your machine is random, so two
   builds never clash.
3. `withInitScript("db/payments-schema.sql")` creates the tables. In a real project you run the
   project's Flyway or Liquibase migrations here.
4. After the class, the container stops. If the JVM crashes, Testcontainers' helper container
   (Ryuk) still removes everything it started.

| File | What it shows |
| --- | --- |
| `lesson26_testcontainers/PaymentRepository` | plain JDBC: idempotent insert with `ON CONFLICT`, a sum query, a refund in one transaction |
| `lesson26_testcontainers/PostgresPaymentRepositoryTest` | `@Testcontainers(disabledWithoutDocker = true)`, a static `@Container`, a clean table per test, a check constraint, a rollback |
| `lesson26_testcontainers/SharedPostgres`, `SharedPostgresTest` | the singleton container pattern: one container for many classes, `@EnabledIfDockerAvailable` |
| `src/test/resources/db/payments-schema.sql` | the schema with the constraints the tests rely on |

## Run it

You need Docker running (Docker Desktop on Windows and macOS, or Docker Engine on Linux).

```bash
./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson26_testcontainers.**'
```

The first run pulls `postgres:17-alpine` (about 100 MB); later runs start in a few seconds. Without
Docker the eight tests are **skipped** with the reason "Docker is not available", and the build stays
green. To leave them out on purpose: `./mvnw test -DexcludedGroups=docker`.

In CI, the `verify (ubuntu-latest)` job runs them on GitHub's Docker and fails if they were skipped.
The Windows runner has no Linux containers, so they are skipped there on purpose.

Try it: remove `ON CONFLICT (reference) DO NOTHING` from `saveOnce`. The duplicate test now fails
with PostgreSQL's real error (`duplicate key value violates unique constraint "payments_pkey"`),
which is what production would do.

## Interview questions

**Beginner**
- *What is Testcontainers?* A library that runs throwaway Docker containers from test code, so tests
  use the real database, message broker or service instead of a fake. (`PostgresPaymentRepositoryTest`)
- *What do you need on the machine?* Docker (or a compatible runtime such as Podman or Colima) and
  the Testcontainers modules for JUnit and the service, here `testcontainers-junit-jupiter` and
  `testcontainers-postgresql`.
- *Why not H2?* H2 is not PostgreSQL. SQL dialect, constraints, types and error messages differ, so a
  passing H2 test does not prove the production query works.
- *How do you connect to the container?* Ask it: `getJdbcUrl()`, `getUsername()`, `getPassword()`.
  Never hard-code port 5432; the host port is random.

**Intermediate**
- *Static vs instance `@Container` field?* Static: one container for the class (fast; reset the data
  in `@BeforeEach`). Instance: a fresh container for every test (fully isolated, much slower).
- *How do you keep tests independent with a shared container?* Empty the tables before each test
  (`TRUNCATE`), use unique ids per test, or run each test in a transaction and roll it back.
- *How do you load the schema?* `withInitScript` for a lesson; in a real project run the Flyway or
  Liquibase migrations against the container, which also tests the migrations.
- *What happens on a laptop without Docker?* `disabledWithoutDocker = true` or
  `@EnabledIfDockerAvailable` skips the tests with a reason instead of failing them.
- *Why pin the image tag?* `postgres:latest` changes under you. Use the same major version as
  production (`postgres:17-alpine`), and let Dependabot or Renovate propose updates.

**Advanced**
- *How do you make a big suite with many database classes fast?* Start one container per JVM (the
  singleton pattern in `SharedPostgres`), run migrations once, and clean data per test. Locally you
  can also reuse containers between runs (`withReuse(true)` and `testcontainers.reuse.enable=true`),
  but not in CI.
- *What is Ryuk?* A small container Testcontainers starts first. It removes the test containers
  when the test JVM ends, even after a crash, so nothing is left running.
- *How does Testcontainers fit Spring Boot?* `@ServiceConnection` on the container field (Spring
  Boot 3.1+) sets the datasource properties; before that, `@DynamicPropertySource`.
- *Which other containers do testers use?* Kafka (`KafkaContainer`) for event tests, WireMock or
  MockServer for third-party APIs, Selenium (`BrowserWebDriverContainer`) for browsers, LocalStack
  for AWS, and `GenericContainer` with a wait strategy for any image.
- *Testcontainers in CI?* GitHub's Linux runners have Docker. On Kubernetes runners you need
  Docker-in-Docker or a remote Docker host; Testcontainers Cloud is a paid option.

**Common mistakes:** hard-coding ports or `localhost:5432`; `latest` tags; a container per test
method without a reason; tests that depend on data another test left behind; assuming Docker exists
on every machine instead of skipping cleanly.

### Official documentation

- [Testcontainers for Java](https://java.testcontainers.org/)
- [JUnit 5 integration](https://java.testcontainers.org/test_framework_integration/junit_5/)
- [PostgreSQL module](https://java.testcontainers.org/modules/databases/postgres/)
