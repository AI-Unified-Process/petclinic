Feature: Quality requirements and constraints

  The non-functional requirements (NFR) and constraints (C) of AIUP PetClinic.

  C-010 versus the actor split: the use cases distinguish a Visitor (welcome page, vet directory, error page) from a
  Clinic User (all owner, pet, and visit management). With no authentication, that separation is a matter of which
  screens exist, not of enforced access control: anyone reaching the application can perform Clinic User actions.
  This is deliberate for the demo but would be the first thing to revisit for real deployment.

  NFR gaps: the vision states no thresholds for page response time, availability, concurrent users, or accessibility
  conformance. If those matter, they need to be supplied rather than invented here.

  @NFR-001 @priority:High @category:Performance
  Rule: NFR-001: Lists Load Incrementally

    Owner and veterinarian lists must fetch rows lazily as the user scrolls, with no user-visible page controls
    and no fixed page size.

    Checked by the scenarios of UC-002, UC-004

  @NFR-002 @priority:High @category:Scalability
  Rule: NFR-002: Constant Query Cost per Scroll

    The number of rows fetched per scroll step must not grow with the total number of records, so list
    performance is independent of database size.

    Checked by the scenarios of UC-002, UC-004

  @NFR-003 @priority:High @category:Usability
  Rule: NFR-003: Deterministic Ordering

    Every list has a defined sort order: owners and veterinarians by last name, then first name; an owner's pets
    alphabetically by name, wherever they are listed; a pet's visits by ascending date; a vet's specialties
    alphabetically; the pet types offered for a pet alphabetically by name.

    Checked by the scenarios of UC-002, UC-004, UC-005, UC-007, UC-008, UC-009

  @NFR-004 @priority:High @category:Security
  Rule: NFR-004: No Technical Detail Exposed

    Error pages show the failure message only; stack traces and other technical detail appear in server logs and
    never in the browser.

    Checked by the scenarios of UC-010

  @NFR-005 @priority:High @category:Usability
  Rule: NFR-005: Navigation Survives Failure

    The error view renders inside the application shell, so the navigation drawer and header stay functional
    after any failure.

    Checked by the scenarios of UC-010

  @NFR-006 @priority:High @category:Maintainability
  Rule: NFR-006: Use Case Test Coverage

    Every use case in docs/use_cases has at least one automated test, and each test method carries the @UseCase
    annotation naming the use case it covers.

    Checked outside Gherkin by UseCaseTraceabilityTest.

  @NFR-007 @priority:High @category:Maintainability
  Rule: NFR-007: Tests Run Against Real Database

    Automated tests execute against a real PostgreSQL instance started by Testcontainers - no in-memory database
    and no mocked persistence layer.

    Scenario: The database behind these scenarios
      Then the scenarios run against a real PostgreSQL 17

  @NFR-008 @priority:Medium @category:Maintainability
  Rule: NFR-008: Specification Traceability

    Every use case specification maps to exactly one UC<NNN><Name>Test class, so any use case can be verified by
    running one test class.

    Checked outside Gherkin by UseCaseTraceabilityTest.

  @NFR-009 @priority:High @category:Maintainability
  Rule: NFR-009: Schema Matches Entity Model

    The Flyway migrations reproduce every entity, attribute, type, length, NOT NULL, key, and uniqueness
    constraint in entity_model.feature with zero deviations; value rules such as the telephone format and the
    birth date are the form's (NFR-011).

    Checked by the scenarios of docs/entity_model.feature

  @NFR-010 @priority:High @category:Maintainability
  Rule: NFR-010: Uniform Code Structure

    Every feature package contains exactly the sub-packages ui and domain, with no service, DTO, or mapper
    classes; the build fails on any deviation.

    Checked outside Gherkin by ArchitectureTest.

  @NFR-011 @priority:High @category:Maintainability
  Rule: NFR-011: One Implementation per Rule

    Every input validation rule is reported to the user by exactly one implementation, the form, on the
    offending field; domain records carry no validation of their own. The database may back a rule up (NOT NULL,
    length, uniqueness) but never reports it to the user itself.

    No automated check.

  @NFR-012 @priority:High @category:Reliability
  Rule: NFR-012: Declared Transaction Boundary

    Every database write runs in a transaction declared on a repository method; no view opens or holds a
    transaction; the build fails on any deviation.

    Checked outside Gherkin by ArchitectureTest.

  @NFR-013 @priority:High @category:Maintainability
  Rule: NFR-013: Verified Completion

    A work session that changes code, specifications, or the build ends only after the sensors ran green on the
    changed state, and a use case or test case Status: line changes only after a coverage audit.

    Checked outside Gherkin by the hooks in .claude/hooks.

  @C-001 @priority:High @category:Technical
  Rule: C-001: Runtime Platform

    The application must run on Java 25.

    Scenario: Java version
      Then the build compiles for Java "25"
      And the application runs on Java "25"

  @C-002 @priority:High @category:Technical
  Rule: C-002: Application Framework

    The backend must use Spring Boot 4.1.1.

    Scenario: Spring Boot version
      Then the application runs on Spring Boot "4.1.1"

  @C-003 @priority:High @category:Technical
  Rule: C-003: Server-Side UI

    The user interface must be built with Vaadin Flow 25.2 - server-side Java views, no separate frontend
    project and no REST API behind the UI.

    Scenario: Vaadin version
      Then the build uses Vaadin "25.2"

    Scenario: No separate frontend project and no REST API
      Then the code contains none of "@RestController, @BrowserCallable, @Endpoint"

  @C-004 @priority:High @category:Technical
  Rule: C-004: Persistence Technology

    Database access must use jOOQ 3.21 with generated type-safe SQL; no ORM and no JPA entities.

    Scenario: jOOQ version
      Then the application runs on jOOQ "3.21"

    Scenario: No ORM
      Then the code contains none of "jakarta.persistence, org.hibernate"

  @C-005 @priority:High @category:Technical
  Rule: C-005: Database Platform

    PostgreSQL is the only supported database; tests and jOOQ code generation run against postgres:17-alpine.

    Scenario: Database image
      Then the build and the tests use the database image "postgres:17-alpine"

  @C-006 @priority:High @category:Technical
  Rule: C-006: Schema Ownership

    The database schema must be created and versioned exclusively by Flyway migrations under
    src/main/resources/db/migration.

    Scenario: Every table comes from a migration
      Then every table of the database is created by a migration under "src/main/resources/db/migration"

  @C-007 @priority:Medium @category:Operational
  Rule: C-007: Docker Required for Build

    Building and testing requires a running Docker daemon, because Testcontainers provides the database for both
    tests and jOOQ code generation.

    No automated check.

  @C-008 @priority:High @category:Business
  Rule: C-008: Specifications Rule

    docs/ is the source of truth. Where code and a use case specification disagree, the specification wins and
    the code is the defect.

    No automated check.

  @C-009 @priority:High @category:Business
  Rule: C-009: Parity With Spring PetClinic

    The domain model, terminology, screens, and business rules must follow the original Spring PetClinic sample;
    deviations require an explicit reason.

    No automated check.

  @C-010 @priority:High @category:Operational
  Rule: C-010: No Authentication

    The application ships without authentication or enforced authorization; it is assumed to run on a trusted
    clinic network.

    Scenario: No security library
      Then the application has no security library

  @C-011 @priority:Medium @category:Business
  Rule: C-011: Reference Data Maintained Externally

    Veterinarians, specialties, and pet types are loaded directly into the database; the application provides no
    screens to maintain them.

    Checked by the scenarios of UC-002, UC-007
