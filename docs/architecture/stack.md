# Stack

**For the agent:** read before writing code. This file is the AI Unified Process record of the technical layers,
independent of how the team documents its architecture. The Layers table says which layer skill builds and tests
each technical layer: `/use-case-implement` runs the Skill column bottom-up, `/use-case-test` runs the Test skill
column from the integration layer up, and `/use-case-coverage` searches for the markers in the last table.

**Last updated:** 2026-10-11

## Layers

| Layer       | Technology                            | Skill            | Test skill            | Location                                                                |
|-------------|---------------------------------------|------------------|-----------------------|-------------------------------------------------------------------------|
| Migration   | Flyway, PostgreSQL 18                 | flyway-schema    | –                     | src/main/resources/db/migration                                         |
| Persistence | jOOQ                                  | jooq-persistence | jooq-persistence-test | ai.unified.process.demo.book.library.<feature>.domain (repositories)    |
| Client      | –                                     | –                | –                     | –                                                                       |
| Service     | Spring Boot 4.1                       | spring-service   | spring-service-test   | ai.unified.process.demo.book.library.<feature>.domain (services)        |
| API         | –                                     | –                | –                     | –                                                                       |
| UI          | Vaadin Flow 25                        | vaadin-flow-ui   | vaadin-flow-ui-test   | ai.unified.process.demo.book.library.<feature>.ui                       |
| E2E         | Playwright for Java with Drama Finder | –                | vaadin-e2e-test       | src/test/java (*IT classes)                                             |

**Integration layer:**

| Use case offered through | Tested in | Test skill            |
|--------------------------|-----------|-----------------------|
| UI                       | UI        | `vaadin-flow-ui-test` |
| Service                  | Service   | `spring-service-test` |

A layer the project does not have is marked `–` in every column (a UI layer in a REST service). The Integration
layer table keeps a row only when the project has that layer: a REST service drops the UI row, a project whose
UI sits on the persistence layer (footnote ¹ of the layer catalog) drops the Service row. Its Test skill column names
what the Layers table names for the layer in Tested in (`–` while the skill is not installed). A use
case is tested in the first row its `**Layers:**` line names, or in the first row when it has no such line. That layer's tests run in process against the real database
and exercise every layer below it, so `/use-case-test` runs its test skill and the ones above it and writes no tests
of their own for the layers below unless a run names them (`/use-case-test UC-001 persistence`).

**E2E scope:** Use cases and test cases

`Use cases and test cases`: `/use-case-test` adds a browser test to every use case offered through the UI, and
`/test-case-implement` automates the TC-* journeys. `Test cases only`: browser tests are written for the journeys
alone, and a use case is tested in its integration layer. A project without an E2E layer drops the line.

The technologies are fixed by the requirements: Java 25 (C-001), Spring Boot 4.1 (C-002), Vaadin Flow 25 as a
server-side web UI (C-003), jOOQ (C-004), PostgreSQL 18 (C-005), and versioned Flyway migrations (C-006). The views
call the service layer, never a repository, as `docs/architecture.md` records (`ui → service → repository`). The
project has no API layer and calls no external system.

## Module layout

A flat single Maven module with the root package `ai.unified.process.demo.book.library`, organized package by
feature as `docs/architecture.md` describes:

- Each feature (named after an entity, e.g. `catalog`, `loan`, `member`) is a package under the root with two
  subpackages: `ui` for the Vaadin views, dialogs, and forms, and `domain` for the jOOQ repositories, the services,
  and the records.
- `core` holds what two or more features share: `core.configuration`, `core.security`, `core.ui.layout`
  (`MainLayout`), and `core.ui.components`.
- jOOQ generates its classes from the Flyway migrations into `ai.unified.process.demo.book.library.db`.
- Production migrations live in `src/main/resources/db/migration`, test data migrations in
  `src/test/resources/db/migration`.
- Tests live in `src/test/java` under the same packages: Browserless tests extend `AbstractBrowserlessTest`
  (`core.ui`), end-to-end tests (`*IT`) extend Drama Finder's `AbstractBasePlaywrightIT`, and the Testcontainers
  database comes from `TestcontainersConfiguration`. `ArchitectureTest` checks three package rules: nothing
  accesses `ui`, `core` does not access the features, and only `ui` and `security` use Vaadin.

## Commands

| Purpose           | Command                                                                                  |
|-------------------|------------------------------------------------------------------------------------------|
| Build             | `./mvnw compile` (migrates a Testcontainers database and generates the jOOQ classes)     |
| Unit tests        | `./mvnw test` (ArchUnit and Browserless tests)                                           |
| Integration tests | `./mvnw test` (the Browserless tests run in process against the Testcontainers database) |
| End-to-end tests  | `./mvnw verify` (runs the `*IT` classes with Failsafe)                                   |

## Markers

Each layer skill keeps its own rows here: on every run it checks that the rows for its layer match its marker
reference and corrects them. Do not edit the rows by hand; rerun the layer skill instead.

| Layer       | Skill               | Kind | Marker to grep for                                                                                                    |
|-------------|---------------------|------|-----------------------------------------------------------------------------------------------------------------------|
| All         | –                   | Code | `// UC-XXX BR-YYY:` directly above the method, query condition, or validator that enforces the rule                   |
| Migration   | flyway-schema       | Code | `-- UC-XXX BR-YYY:` directly above the `CHECK`, `UNIQUE`, index, or trigger that enforces the rule                    |
| Migration   | flyway-schema       | Name | `src/main/resources/db/migration/V*__*.sql`, named after the tables they change, never after a use case — search them by table and column |
| Persistence | jooq-persistence    | Code | `// UC-XXX BR-YYY:` directly above the jOOQ `.where(...)`/`.and(...)` condition or query that enforces the rule |
| Persistence | jooq-persistence    | Name | `<Aggregate>Repository` (`@Repository` with a `DSLContext`, or the adapter implementing that outbound port in a hexagonal layout), named after the aggregate root, never a use case |
| Service     | spring-service      | Code | `// UC-XXX BR-YYY:` directly above the service method or guard clause that enforces the rule                          |
| Service     | spring-service      | Code | `UC-XXX` in the Javadoc of the public service method that realizes a step or an alternative flow                      |
| Service     | spring-service      | Name | `<Entity>Service` classes annotated `@Service`; domain exceptions `<Reason>Exception`                                  |
| UI          | vaadin-flow-ui      | Code | `UC-XXX` in the view's class Javadoc (`/** UC-XXX <Use Case Name>. */`)                                                |
| UI          | vaadin-flow-ui      | Code | `// UC-XXX BR-YYY:` directly above the `Binder` validator or UI guard that enforces the rule                           |
| UI          | vaadin-flow-ui      | Name | `@Route` view class `<Name>View` named after the use case (`ManagePersonsView` for "Manage Persons")                   |
| UI          | vaadin-flow-ui-test | Test | `@UseCase(id = "UC-XXX", scenario = "…", businessRules = {"BR-YYY"}, requirements = {"NFR-XXX"})` on every Browserless test method |
| UI          | vaadin-flow-ui-test | Name | `UC<id><Name>Test`, e.g. `UC001ManagePersonsTest`, extending `SpringBrowserlessTest` or the project's subclass of it |
| E2E         | vaadin-e2e-test     | Test | `@DisplayName("UC-XXX: …")` on the class and one `@Nested` `@DisplayName("A<n>: …")` per alternative flow             |
| E2E         | vaadin-e2e-test     | Test | `@TestCase(id = "TC-XXX", useCases = {…})` on the class, `@DisplayName("TC-XXX: …")`, and one `// Step <n>: <name>` comment per Flow row |
| E2E         | vaadin-e2e-test     | Name | `UC<id><Name>IT` for a use case, `TC<id><Name>IT` for a test case journey                                              |
