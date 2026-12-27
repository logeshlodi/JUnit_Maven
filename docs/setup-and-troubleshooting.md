# Setup and troubleshooting

## Step-by-step setup

1. Install JDK 25. Check: `java -version` prints `25`. On Windows set `JAVA_HOME` to the JDK folder.
2. Clone: `git clone https://github.com/logeshlodi/learn-junit5.git` and `cd learn-junit5`.
3. Build and test: `./mvnw verify` (Windows: `mvnw.cmd verify`). The first run downloads Maven and the libraries.
4. Open the HTML coverage report: `target/site/jacoco/index.html`.
5. Optional, for topic 18: install Docker and run `docker compose up -d` in this folder.

## Commands

| Goal | Command |
| --- | --- |
| Compile only | `./mvnw compile test-compile` |
| Tests | `./mvnw test` |
| Tests, coverage and enforcer checks | `./mvnw verify` |
| Without browsers | `./mvnw verify -Pno-browser` |
| HTML test report | `./mvnw verify surefire-report:report-only` |
| Clean build | `./mvnw clean verify` |
| See the dependency tree | `./mvnw dependency:tree` |
| Check for newer versions | `./mvnw versions:display-dependency-updates` |

## IDE configuration

**IntelliJ IDEA**
1. File > Open > select `pom.xml` > Open as Project.
2. File > Project Structure > SDK: 25; language level: 25.
3. Run a test: the green arrow next to the class or method. For browser options, edit the run
   configuration and add VM options such as `-Dbrowser=firefox -Dheadless=false`.
4. Enable annotation display names: the test runner already shows `@DisplayName` text.

**Eclipse**
1. Preferences > Java > Installed JREs: add a JDK 25.
2. File > Import > Maven > Existing Maven Projects > select the `learn-junit5` folder.
3. Right-click a class > Run As > JUnit Test. VM arguments go in Run Configurations > Arguments.
4. If Eclipse shows old errors after a pull, right-click the project > Maven > Update Project.

**VS Code**
1. Install the "Extension Pack for Java" (it includes the Test Runner for Java).
2. File > Open Folder > `learn-junit5`. The Testing view lists every test.
3. VM options: add `"java.test.config": { "vmArgs": ["-Dheadless=false"] }` to your user settings.

## CI execution

GitHub Actions runs [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) on each push and pull request.
To run the same thing in Jenkins or Azure DevOps, use a JDK 25 agent and call `./mvnw -B -ntp verify`
in `learn-junit5`; publish `target/surefire-reports/*.xml` with the JUnit publisher and archive
`target/screenshots`. For Grid tests, set `SELENIUM_REMOTE_URL` from a credential or secret.

## Docker execution

```bash
docker compose up -d                       # hub + Chrome node + Firefox node
SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote
BROWSER=firefox SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote
docker compose down
```

Watch the sessions at http://localhost:4444/ui. The ui tests (topic 17) run a local browser because
the Grid containers cannot see the local practice site (`-Dpractice.site=local`) on your machine's
loopback address.

## Troubleshooting

| Problem | Cause and fix |
| --- | --- |
| `Java 25 or newer is required` | `JAVA_HOME` points at an older JDK. Point it at JDK 25 and open a new terminal. |
| `./mvnw: Permission denied` | Run `chmod +x mvnw` once (Git on Windows can lose the flag). |
| `No tests were executed` with `-Dtest=` | The name does not match. Use the simple class name, `Class#method`, or a package pattern `io.github.logeshlodi.junit5.lesson07_parameterized.**`. |
| `SessionNotCreatedException` | No browser installed, or a company policy blocks the download. Install Chrome, choose another `-Dbrowser`, or use `-Pno-browser`. |
| Browser tests hang on a server | Keep the default headless mode; on Linux without a display, `-Dheadless=false` cannot open a window. |
| Remote tests show as skipped | Intended when `SELENIUM_REMOTE_URL` is not set. Start the Grid and set it. |
| `Could not start a new session` from the Grid | The node is still starting; wait for `http://localhost:4444/status` to say ready, or the node has no free slot. |
| Mockito: "Mockito is currently self-attaching" warning | You ran tests outside Maven without the agent. In the IDE, add `-javaagent:<path to mockito-core jar>` or ignore it locally; Maven loads the agent. |
| `ParameterResolutionException` | A test asks for a parameter no extension provides. Check `@ExtendWith`/`@BrowserTest`, and that parameterized arguments come before injected ones. |
| JUnit 4 tests do not run | The Vintage engine is missing, or the class is not `public`. Both are needed for JUnit 4. |
| A test passes alone but fails in the suite | Shared state between tests (static fields, system properties, files). Isolate it or add `@ResourceLock`. |
