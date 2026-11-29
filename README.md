# activiti-with-OSGI

A small sandbox project that runs a BPMN 2.0 process on the **Activiti 5.22.0**
process engine, wired together with **Spring 4.3** and an in-memory **H2**
database. The process calls plain Java classes as service tasks, so it shows
the two common ways of hooking business logic into Activiti:

- a `JavaDelegate` (`services.Service_JavaDelegate`), and
- an `ActivityBehavior` (`services.Service_ActivitiBehaviour`, extends `AbstractBpmnActivityBehavior` and leaves the activity after printing).

> The name mentions OSGi, but the project does not contain OSGi bundle
> metadata (no `MANIFEST.MF`, no Blueprint/Declarative Services) yet. It is a
> plain Maven JAR for now.

## The sample process

`src/main/resources/diagrams/MyProcess.bpmn20.xml` (process key `myProcess`):

```
Start
  └─► Parallel gateway (fork)
        ├─► first_top     (async service task, Service_JavaDelegate)
        │                 └─► Parallel gateway (join) ─┐
        └─► first_buttom  (service task, Service_JavaDelegate) ─┘
                                                       └─► second (Service_ActivitiBehaviour) ─► End
```

- `first_top` is marked `activiti:async="true"`, so the engine creates a job
  for it instead of running it inline. The job simulates work for
  `workDurationMs` milliseconds (default 5000, see below) while printing
  progress dots.
- The join waits for both branches before `second` runs.

### Process variables

| Variable | Type | Default | Used by | Effect |
| --- | --- | --- | --- | --- |
| `workDurationMs` | number or numeric string, `>= 0` | `5000` | `Service_JavaDelegate` (`first_top`, `first_buttom`) | Simulated work time in ms. Invalid or negative values fail the task with an `IllegalArgumentException`. |

Example: start the process with a short duration, e.g. `runtimeService.startProcessInstanceByKey("myProcess", vars)` with
`vars.put("workDurationMs", 0)`.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java, source/target 1.8 (`maven.compiler.*` in `pom.xml`) |
| Process engine | Activiti 5.22.0 (`activiti-engine`, `activiti-spring`) |
| DI / transactions | Spring 4.3.30 (context, JDBC, tx, ORM, test); `spring.version` in `pom.xml` |
| Persistence | H2 (in-memory, test scope), OpenJPA 1.2.2 as JPA provider |
| Logging | java.util.logging routed to SLF4J via `jul-to-slf4j`, log4j config for tests |
| Tests | JUnit 4.13.2, SpringJUnit4ClassRunner, `java.lang.reflect.Proxy` stubs for engine interfaces |
| Build | Maven (`pom.xml`), Eclipse project files included |
| CI | GitHub Actions (`.github/workflows/ci.yml`): JDK 8 (Temurin), `mvn -B verify` |

## Project structure

```
pom.xml                                   Maven build and dependencies
.github/workflows/ci.yml                  CI: build and tests on push and pull request
.project / .classpath / .settings/        Eclipse / Activiti Designer project files
src/main/java/services/                   Service tasks used by the BPMN process
src/main/resources/diagrams/              BPMN process definition
src/test/java/services/                   Unit tests for the service tasks (no engine)
  ├─ Service_JavaDelegateTest.java        duration parsing and execution
  └─ Service_ActivitiBehaviourTest.java   business key message (leaving is tested by the process test)
src/test/java/transaction/                Integration test and its Spring context
  ├─ TestingTransaction.java              deploys, runs and checks the process
  ├─ AbstractTest.java                    routes java.util.logging to SLF4J
  └─ activiti-context.xml                 Spring context: H2, transactions, engine
src/test/java/custom-persistence.xml      OpenJPA persistence unit (test context)
src/test/java/log4j*.{xml,properties}     test logging configuration
```

## Prerequisites

- JDK 8 (the CI uses Temurin 8; the code targets Java 1.8 bytecode, so newer
  JDKs that still support `-source 8` should work too)
- Maven 3.x
- Network access to Maven Central (Activiti 5.22.0 is published there; the
  former Alfresco repository is no longer used)

## Build and run

Run all tests (unit and integration tests):

```bash
mvn test
```

- `services.Service_JavaDelegateTest` and `services.Service_ActivitiBehaviourTest`
  check the duration handling and the log message without an engine.
- `transaction.TestingTransaction` deploys `MyProcess`, starts an instance
  with `workDurationMs = 0`, executes the one async job manually, and asserts
  that exactly one job ran and that no instance of the process is left.

To run the same checks as CI (tests plus packaging):

```bash
mvn -B verify
```

To build the JAR without running the tests:

```bash
mvn package -DskipTests
```

Running the process without the variable (default 5000 ms) takes about 5
seconds longer; set `workDurationMs` to change it.

In Eclipse, import the folder as an existing Maven project. The `.classpath`
and `.project` files are already in place.

## Continuous integration

`.github/workflows/ci.yml` runs `mvn -B verify` on every push and pull
request, on `ubuntu-latest` with Temurin JDK 8. The Maven cache is restored
between runs.

## Configuration

There are no environment variables and no credentials to provide. All
settings live in `src/test/java/transaction/activiti-context.xml`:

| Setting | Value | Notes |
| --- | --- | --- |
| JDBC URL | `jdbc:h2:mem:activiti;DB_CLOSE_DELAY=1000` | In-memory H2, data is lost after the JVM exits |
| DB user | `sa`, empty password | H2 default for local testing only; do not reuse for a real database |
| `databaseSchemaUpdate` | `true` | Activiti creates or updates its tables on start-up |
| `jobExecutorActivate` | `false` | Jobs are executed explicitly by the test |
| `mailServerHost` / `mailServerPort` | `localhost` / `5025` | Only relevant if mail tasks are added; not used today |

For a real deployment, move the datasource settings out of the XML (for
example into a properties file or JNDI) and keep secrets out of version
control.

## Status and known limitations

- This is a learning/sandbox project, not a deployable application: there is
  no `main` method and no web or OSGi layer.
- `custom-persistence.xml` lists the class `org.activiti.spring.test.jpa.LoanRequest`,
  which is an example entity from the Activiti sources and is not part of this
  project. The JPA setup is therefore not exercised meaningfully yet.
- The project moved from Activiti 5.9 (only available on the Alfresco
  repository, which is gone) to Activiti 5.22.0 from Maven Central. The
  Spring line was raised from 3.1 to 4.3 because `activiti-spring` 5.22
  requires Spring 4, and the JPA API is now `javax.persistence-api` 2.2.

## License

No license file is included. All rights remain with the author until one is added.
