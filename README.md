# activiti-with-OSGI

A small sandbox project that runs a BPMN 2.0 process on the **Activiti 5.9**
process engine, wired together with **Spring 3.1** and an in-memory **H2**
database. The process calls plain Java classes as service tasks, so it shows
the two common ways of hooking business logic into Activiti:

- a `JavaDelegate` (`services.Service_JavaDelegate`), and
- an `ActivityBehavior` (`services.Service_ActivitiBehaviour`).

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
  for it instead of running it inline. The job takes about five seconds
  (the delegate sleeps while printing progress dots).
- The join waits for both branches before `second` runs.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java (source level 1.6 in the Eclipse settings) |
| Process engine | Activiti 5.9 (`activiti-engine`, `activiti-spring`) |
| DI / transactions | Spring 3.1.1 (context, JDBC, tx, test) |
| Persistence | H2 (in-memory, test scope), OpenJPA 1.2.2 as JPA provider |
| Logging | java.util.logging routed to SLF4J via `jul-to-slf4j`, log4j config for tests |
| Tests | JUnit 4.10, SpringJUnit4ClassRunner |
| Build | Maven (`pom.xml`), Eclipse project files included |

## Project structure

```
pom.xml                                   Maven build and dependencies
.project / .classpath / .settings/        Eclipse / Activiti Designer project files
src/main/java/services/                   Service tasks used by the BPMN process
src/main/resources/diagrams/              BPMN process definition
src/test/java/transaction/                Integration test and its Spring context
  ├─ TestingTransaction.java              deploys, runs and checks the process
  ├─ AbstractTest.java                    routes java.util.logging to SLF4J
  └─ activiti-context.xml                 Spring context: H2, transactions, engine
src/test/java/custom-persistence.xml      OpenJPA persistence unit (test context)
src/test/java/log4j*.{xml,properties}     test logging configuration
```

## Prerequisites

- JDK 6 or newer (the code is compiled with Maven's defaults; the Eclipse
  project is set to Java 1.6)
- Maven 3.x
- Network access to Maven Central and to the Activiti repository configured
  in `pom.xml`

## Build and run

Run the integration test, which is the only executable entry point:

```bash
mvn test
```

The test deploys `MyProcess`, starts an instance, executes the async job
manually and asserts that no instance of the process is left afterwards.
Expect console output from the service tasks and roughly 5 seconds of
delay for the async job.

To build the JAR without running the tests:

```bash
mvn package -DskipTests
```

In Eclipse, import the folder as an existing Maven project. The `.classpath`
and `.project` files are already in place.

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
- The Activiti Maven repository is reached through `maven.alfresco.com`,
  which may no longer be available; if the build cannot resolve Activiti, use
  Maven Central or a local mirror.

## License

No license file is included. All rights remain with the author until one is added.
