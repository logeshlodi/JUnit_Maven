# More ways: your earlier laptop examples

The `laptop-files` branch (commit `93e16f9`) holds work that was still uncommitted in an old
clone, under the old nested `JUnit_Maven/` folder and the old `JUnit_Maven` package. This page
says where each file lives now. Where the repository already had a modernized version, the
laptop version is kept next to it as a second approach, so the topic shows more than one way.

## Topic map: both ways

| Topic | Modernized example | Second approach (laptop) | What is different |
| --- | --- | --- | --- |
| 3. Lifecycle | `t03_lifecycle/LifecycleTest`, `PerClassLifecycleTest` | `t03_lifecycle/LoginTests` | Same hook order, told as a UI suite: a DB connection per class, a browser per test. Nothing real is opened, so it runs offline. |
| 18. Remote Grid | `t18_remote_grid/RemoteBrowserTest` (new session per test), `t19_junit4_migration/RemoteBrowserJUnit4Test` (JUnit 4 original) | `t18_remote_grid/RemoteBrowserDesiredCapabilitiesTest` | JUnit 5 with `@TestInstance(PER_CLASS)`, so `@BeforeAll` opens one Grid session for the whole class and a second test proves the session is reused. It opens the live `https://www.selenium.dev/selenium/web/web-form.html` (CI's `browser tests on live sites` job); `-Dpractice.site=local` opens the repo's own `site/web-form.html` instead (as a `data:` URL the Grid browser can load), which CI's `remote` job uses; `-Dremote.page.url=...` opens any other page. |

## Run them

```bash
./mvnw test -Dtest=LoginTests
# A local Grid first: docker compose up -d
SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dtest='RemoteBrowser*'
```

Without `SELENIUM_REMOTE_URL` the Grid test is skipped, not failed. CI's `remote` job starts a
Grid in Docker and runs every `RemoteBrowser*` class, so the shared-session version is checked
there too.

## Where each laptop file went

| Laptop file | Now |
| --- | --- |
| `JUnit_Maven/src/main/java/JUnit_Maven/LoginTests.java` (new) | `src/test/java/com/lodi/junit/t03_lifecycle/LoginTests.java`. Moved to `src/test` so Maven runs it; SLF4J instead of `System.out`; each test asserts. |
| `JUnit_Maven/src/test/java/JUnit_Maven/AppTest.java` (edited) | His edit replaced the JUnit 4 `assertTrue(true)` with the same content as `LoginTests`, so it is covered by `LoginTests`. `t01_basics/AppTest` (tests of `App.greet`) is unchanged. |
| `JUnit_Maven/src/test/java/JUnit_Maven/desiredCapabilities.java` (edited, JUnit 4 to 5) | `src/test/java/com/lodi/junit/t18_remote_grid/RemoteBrowserDesiredCapabilitiesTest.java`. His non-static `@BeforeAll`/`@AfterAll` need `@TestInstance(PER_CLASS)`, now added; the Grid comes from `SELENIUM_REMOTE_URL`; options classes replace `DesiredCapabilities`. |
| `JUnit_Maven/src/main/java/JUnit_Maven/App.java` (deleted on the laptop) | Not deleted: `src/main/java/com/lodi/junit/App.java` is the class `t01_basics/AppTest` tests. |
| `JUnit_Maven/pom.xml` | `pom.xml` already has newer versions of everything; see the pull request for each line. |
| `.classpath`, `.project`, `.settings/` | Not in Git: Eclipse regenerates them from `pom.xml` (see `.gitignore`). |
