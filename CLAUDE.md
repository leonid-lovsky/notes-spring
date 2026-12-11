# notes-spring

This repository shows the evolution of one application from a classic monolith to a distributed, configurable, resilient system. Its purpose is to master Spring technologies and to demonstrate them to employers, following the path from junior to senior and architect with standard tools and without exotic choices.

The application is the same in every stage: notes written in Markdown, users with registration, pages in several languages, note sharing with roles, editing of a shared note by several users, notifications on the pages with a live feed over Server-Sent Events, by email, on the desktop and on a mobile device, and full-text search of notes. The first stage is an elementary monolith with server-rendered pages; every following stage adds one step — a technology, a pattern or a function — so the functionality grows stage by stage. The HTTP API appears in stage 12, its contract is fixed by the acceptance tests in 14, and from then on it grows only by addition: behaviour defined in an earlier stage does not change. Stage 36 changes the authentication method once, from HTTP Basic to OAuth 2.0 / OpenID Connect.

The code and the documentation of the previous attempt of the project are kept under the tag `legacy-2026-11` and serve as a reference only.

## Stages

Every stage is a standalone application in its own directory. The first stage is always `01-monolith`; every following stage starts as a copy of the previous one and adds one key step, motivated by a problem of the previous stage. A directory is named after the full official name of the key technology of its stage, in lower case with hyphens and without abbreviations (`docker-compose`, `spring-boot-actuator`, `spring-cloud-gateway`); a stage whose step is a pattern or a function is named after the full name of that pattern or function (`command-query-separation`, `saga`, `in-app-notifications`, `email-verification`); only `monolith` names the baseline. Patterns and supporting practices — contract tests, failure tests, page tests — belong to the stage of the step that introduces them. The number of stages is not limited, and the levels may have different numbers of stages. The order of the stages that are not yet built is flexible: an argument about a stage is weighed on its merits, and a better order changes the plan rather than being rejected because of the current one. Each stage is described in its `README.md`; the reasoning behind the whole sequence is in `docs/adr/0001-evolution-in-stages.md`.

| Directory | Change | Level |
|---|---|---|
| `01-monolith` | notes owned by users in the browser, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Jakarta Validation, Spring Security, Spring Data JPA on Hibernate, PostgreSQL or MySQL selected by profile, its server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`, `@Transactional`; tests against every DBMS with Testcontainers | junior |
| `02-markdown` | notes in Markdown | junior |
| `03-pagination` | paginated and sorted list of notes | junior |
| `04-command-query-separation` | commands and queries separated in the services | junior |
| `05-flyway` | versioned schema migrations for every DBMS | junior |
| `06-method-security` | note sharing with roles | junior |
| `07-optimistic-locking` | a save over a newer change of a note is refused | junior |
| `08-in-app-notifications` | notifications on the pages of the application from Spring application events | junior |
| `09-server-sent-events` | live notification feed | junior |
| `10-websocket` | who has a note open and who edits it, saved changes at once on every open page | junior |
| `11-email-notifications` | notifications by email | junior |
| `12-rest-api` | JSON REST API with HTTP Basic next to the pages | junior |
| `13-problem-details` | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| `14-rest-assured` | black-box acceptance tests; the contract of the API is fixed | junior |
| `15-spring-rest-docs` | API documentation from tests | junior |
| `16-openapi` | springdoc-openapi, Swagger UI | junior |
| `17-spring-boot-actuator` | health, info and metrics endpoints | junior |
| `18-structured-logging` | structured JSON logs | junior |
| `19-docker` | container image with `bootBuildImage` | junior |
| `20-docker-compose` | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| `21-twelve-factor-app` | configuration from the environment, stateless processes, one image for every environment | junior |
| `22-nginx` | TLS reverse proxy in front of the application | junior |
| `23-github-actions` | build and test pipeline | junior |
| `24-jenkins` | second equal pipeline, Configuration as Code | junior |
| `25-amazon-web-services` | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| `26-spring-cache-abstraction` | cache of frequent reads in memory | middle |
| `27-redis-cache` | the same cache in Redis | middle |
| `28-spring-session` | session in Redis, two instances | middle |
| `29-redis-pub-sub` | live feed and note presence across instances | middle |
| `30-prometheus` | metrics collection and alerts | middle |
| `31-grafana` | dashboards | middle |
| `32-grafana-loki` | logs collected in Grafana Loki | middle |
| `33-spring-modulith` | module boundaries, event publication registry | middle |
| `34-elasticsearch` | full-text search in a separate read model | middle |
| `35-spring-batch` | rebuild of the search index by a batch job | middle |
| `36-spring-authorization-server` | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| `37-email-verification` | email confirmation in `auth-server` | middle |
| `38-phone-verification` | phone confirmation in `auth-server` through Amazon SNS | middle |
| `39-multi-factor-authentication` | second factor with Spring Security | middle |
| `40-keycloak` | Keycloak instead of `auth-server`, realm as code | middle |
| `41-google-docs-export` | export of a note to Google Docs | middle |
| `42-spring-cloud-gateway` | single entry point that hides how the system is split | senior |
| `43-token-relay` | browser sign-in at the gateway, token relay | senior |
| `44-react` | single-page application behind the gateway | senior |
| `45-collaborative-editing` | several editors type in one note at the same time, merged by a CRDT | senior |
| `46-progressive-web-app` | installable application that works offline | senior |
| `47-web-push` | desktop notifications by Web Push, also with the application closed | senior |
| `48-react-native` | mobile client, public OAuth2 client with PKCE | senior |
| `49-mobile-push-notifications` | push notifications to the mobile client through Amazon SNS | senior |
| `50-rabbitmq` | notifications as the first separate service | senior |
| `51-apache-kafka` | Apache Kafka as the alternative broker selected by configuration | senior |
| `52-micrometer-tracing` | trace context across processes, trace identifiers in the logs | senior |
| `53-grafana-tempo` | traces stored and shown in Grafana | senior |
| `54-spring-cloud-openfeign` | every module a service, calls through OpenFeign as an intermediate step | senior |
| `55-http-service-clients` | Spring HTTP service clients instead of OpenFeign | senior |
| `56-spring-cloud-contract` | consumer-driven contract tests | senior |
| `57-saga` | sagas over broker events with compensation | senior |
| `58-spring-cloud-config` | central configuration and encrypted secrets | senior |
| `59-eureka` | service discovery, Spring Cloud LoadBalancer | senior |
| `60-spring-framework-resilience-features` | timeouts and retries with Spring Framework | senior |
| `61-resilience4j` | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| `62-gateway-rate-limiting` | request rate limiter of the gateway | senior |
| `63-graphql` | combined reads across services next to the unchanged REST API | senior |
| `64-grpc` | hot internal call over gRPC | senior |
| `65-kubernetes` | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| `66-kubernetes-service-discovery-and-configuration` | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| `67-horizontal-pod-autoscaling` | services scale with load | senior |
| `68-graalvm` | native images with Spring AOT | senior |
| `69-domain-driven-design` | aggregates, value objects, domain events | architect |
| `70-hexagonal-architecture` | storage port and contract test; PostgreSQL and MySQL | architect |
| `71-mongodb` | second storage adapter on Spring Data MongoDB | architect |
| `72-command-query-responsibility-segregation` | separate read and write models of the notes service | architect |
| `73-event-sourcing` | notes stored as a sequence of events | architect |
| `74-spring-ai` | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| `75-spring-webflux` | second web stack, choice by measurement | architect |

Some topics are planned but not yet placed in the sequence: their stages, their place and the part of the application or a separate application that uses them are decided later.

- Server-side rendering of single-page applications in React, Vue and similar frameworks: search engine optimisation, a faster first display of a page and previews of links.

### How a stage is built

The project grows iteratively, smoothly, linearly and atomically. Every milestone is a working application, a separate project and a separate directory; there are no milestones inside a directory. Each stage adds the smallest step that still gives a working result, and a stage that does two things is split. Simple and elementary technologies and patterns come first, complex and advanced ones last; the first stage contains only what a junior uses in a first application, and a tool that needs knowledge from a later stage — Docker Compose needs the Docker images of 19 — comes after that stage. Within that order a step comes after the step it builds on, the Spring way comes before an external technology for the same task, alternatives come next to each other — the first one, then the second one selected by configuration or replacing the first (Spring Cache Abstraction in memory and Redis, GitHub Actions and Jenkins, Spring Authorization Server and Keycloak, RabbitMQ and Apache Kafka, Spring Cloud OpenFeign and HTTP service clients) — and a step that needs several processes comes after the system is distributed. Every requirement of the application is a visible stage of its own rather than a detail of another stage. The sequence of directories shows three lines at once: the development of the project, the mastering of technologies, and the roadmap of a developer — junior, middle, senior and architect stages in the order in which a Spring developer usually learns the technologies. The last stages call for an architectural decision based on trade-offs and measurements rather than for one more technology.

Stages are built strictly one after another. Work on a stage starts with a commit that copies the previous directory, so the history shows what the stage changed.

Inside a stage the work goes in vertical slices: each function is built through every layer at once, from the database to the user interface, so that something working can be tried in the browser as early as possible. The user interface of a function is written together with the backend that serves it, never after the whole backend. A slice is built in small atomic steps, each of which changes as few layers as it can, keeps the application working and adds one thing that can be tried in the browser — for example, the page with an empty form, then the creation of the record, then each answer to a rejected input. While the structure of the application is still taking shape, as in `01-monolith`, the tests are not written slice by slice: each slice is checked in the browser with `bootRun`, and the tests are written once the structure is settled, so that they are not rewritten with every change; a stage is still finished only with its tests.

Every stage is ready to be tested, operated and shown to an employer, and reflects one pragmatic step in skills and technology stack — no more than the step needs. At every stage the application is a whole, finished product: every part that it has works, is complete and structured, is styled and convenient to use, so a stage adds a function only together with everything that a user of a finished product expects of it, and a stage that adds only infrastructure leaves the product as whole as it was. The same holds for every level of maturity: a version with stubbed data is a working product whose data are not real yet, and a minimum viable product is complete, styled, structured and convenient, with fewer functions rather than rougher ones; neither is a draft with known defects. A stage is finished when the system starts with one command — in 01–18 the application through `bootRun` against the server of its DBMS started by hand in a Docker container with `docker run`, in 19 the application image with `docker run`, from 20 `bootRun` with the DBMS server started by Spring Boot Docker Compose support and the whole stage from the Compose file; the application always runs against a real DBMS server, and the tests against the server that Testcontainers starts — the acceptance tests (from 14) and the tests of the stage pass, the `README.md` is complete and the key decisions are recorded in ADRs. A finished stage is frozen: only bugs and vulnerabilities are fixed in it, and Dependabot keeps its dependencies up to date.

Every stage is a standalone Gradle build with its own `settings.gradle` and wrapper, in the Groovy DSL that Spring Initializr generates; there is no root build and no shared `build-logic`. CI follows the same layout: one pipeline per stage, triggered only by changes in the stage directory. The pipeline appears in 23 (GitHub Actions); Jenkins joins in 24 as an equal pipeline with the same steps. Both pipelines call the same Gradle tasks, so the build logic is not duplicated.

Stages 20–64 run with Docker Compose, stages from 65 on Kubernetes (k3s), both locally and in CI. From 25 every stage is ready for deployment on Amazon Web Services: the Compose files or Kubernetes manifests and the deployment step of the pipelines are in place, but the deployment step stays switched off. It is switched on when the job search starts, because a link to a running system is worth more than a link to code.

### Repository history

The public repository is a portfolio, so its history is clean, tidy and linear. The work happens on the `auth` branch until `01-monolith` is implemented and has been tried on a server. At that point `main` starts a new history from the state of that moment, and the repository gets a `LICENSE`; the previous history, the `auth` branch and the `legacy-2026-11` tag move to a private archive repository and are removed from the public one. This rewrite of public history happens once, only on an explicit request of the user and after the archive has been checked.

From then on the history stays linear: no merge commits, every change is rebased onto `main`, and the repository is configured to require a linear history. Every commit builds and passes the tests, and its message follows Conventional Commits in English (`feat:`, `fix:`, `docs:`, `build:`, `ci:`, `test:`, `refactor:`).

### Acceptance tests

The `acceptance-tests/` directory contains one black-box test suite that runs against every stage from 14 over HTTP only and proves that behaviour defined in an earlier stage does not change; only the authentication method changes once, in 36. It is grouped by capability — notes, sharing, notifications, live feed, search — and knows only the public API and its parameters: the base URL, the credentials of a test user, the issuer URL for a system that accepts tokens and the capabilities to run. It knows nothing about the implementation, creates and verifies test data only through the API and verifies asynchronous behaviour by polling. The browser interface and the technologies of a stage are checked by the unit, slice, page and integration tests inside the stage. Details are in `acceptance-tests/README.md`.

## Decision priorities

The application follows three sets of standards: the principles of object-oriented programming, SOLID, KISS and DRY for its code; The Twelve-Factor App for building, configuring and running it; and the OWASP Application Security Verification Standard (ASVS) 5.0.0 for its security. The principles of the code and level 1 of ASVS bind from 01, every function meeting level 1 in the stage that adds it; level 2 of ASVS binds the identity provider from 36; The Twelve-Factor App is the state that 21 reaches, every earlier deviation recorded as a known limitation of its stage, as ADR 0001 explains.

Technical decisions follow these priorities:

1. **Spring Boot auto-configuration.** Standard starters and properties are used. Custom bean configuration is allowed only when a task cannot be solved without it, and the reason is stated.
2. **KISS and DRY.** When the principles conflict, the option that keeps auto-configuration and still avoids duplication wins. When both options keep auto-configuration, the simpler one wins.
3. **Current Spring technologies only.** The project is limited to the current Spring portfolio and the features of Spring Boot — Spring Boot SQL initialization, Spring Boot Docker Compose support, Spring WebSocket, Spring Boot mail support, Spring Cache Abstraction, Spring Security multi-factor authentication, Spring Session, Spring REST Docs, Spring Authorization Server, Spring HTTP service clients, Spring Cloud Contract, Spring gRPC, Spring Batch, Spring AMQP, Spring AI, Spring Cloud Config encryption, Spring Cloud Circuit Breaker, Spring AOT, `bootBuildImage`, Spring Boot Kubernetes support. When two technologies are alternatives, the current one is chosen; an outdated or feature-complete technology appears only as an intermediate stage that the next stage replaces, such as Spring Cloud OpenFeign before Spring HTTP service clients. A technology outside the Spring portfolio is used only when matching job postings critically require it or a function of the application cannot work without it: PostgreSQL, MySQL, MongoDB, Testcontainers, Flyway, OpenAPI, REST Assured, Docker and Docker Compose, NGINX, GitHub Actions, Jenkins, Keycloak, Prometheus, Grafana, Grafana Loki and Grafana Tempo, Redis, Elasticsearch, Apache Kafka, RabbitMQ, Kubernetes, GraalVM, Amazon Web Services, React and React Native, a CommonMark library for Markdown, Mailpit as the mail server of development and tests, Yjs for collaborative editing, a Web Push library for desktop notifications and the Google Docs API for export. Such a technology is introduced after the Spring way of solving the same task, as a separate stage — Flyway after Spring Boot SQL initialization, OpenAPI after Spring REST Docs, Keycloak after Spring Authorization Server. The set aims to be the complete toolkit of a Spring developer with the widest current outlook.

The plan covers the technologies that Java/Spring job postings require almost always. The set of technologies is chosen pragmatically, but the project stays ready for an alternative choice: every technology is used through a standard abstraction or protocol where one exists — Spring Data, Spring Cache, Spring Modulith event externalization, Micrometer, OpenTelemetry, OAuth 2.0 / OpenID Connect — so replacing it with an alternative is a change of dependencies and settings rather than of code. Technologies that were considered and not included are listed with their reasons in ADR 0001.

The application has several interfaces of access over the same services — the pages with Thymeleaf, the REST API, GraphQL and others that later stages add — and is designed for all of them from the start. The rules of the application, including who may read or change a note, are kept in the services and the model, never in a controller, so every interface obeys them without repeating them. An interface only translates its protocol: it takes the request, finds out who the user is in its own way — a form session, HTTP Basic or a token — and passes the application's user to the service; the services know nothing about the protocol or the way of sign-in.

The application as a whole and every part of it — a technology, a layer, a class, a method, a test, a setting — works correctly on its own, as far as is reasonable for its step, whatever the order and the presence of the other parts. A part relies only on the dependencies it declares, never on another part having run before it or having checked its input, and a part added later adds to or extends what the others already guarantee rather than replacing it, so that it can be removed again without losing what was guaranteed before it; the application is therefore also weighed without each starter that it could do without, and what such a starter guards stays guarded or the loss is known. For example, `User.normalize` converts with `Locale.ROOT` whatever characters `@Username` allows, because the conversion must be right on its own: in a Turkish locale even a Latin `I` becomes a dotless `ı`. In the same way the mapping of JPA and the schema guard nullability, uniqueness and length by themselves, while Jakarta Validation adds the rules of the content, clear messages and a check at every entry on top of the mapping, never instead of it, and does not repeat what `@Column` already states; where a store has no schema, such as MongoDB, the use of Jakarta Validation in the model is reconsidered. The validation rules of one value are the exception: they are declared together and complement one another, so a rule need not repeat what another one checks, but none of them depends on the order, because Jakarta Validation defines none.

A message to the user contains the data it is about, such as `Username Bob is already taken` rather than `This username is already taken`. It never names a cause that the application only guesses: a false explanation is worse than a general error, because it misleads the user and hides the real problem.

The code stays ready for integrations and for its own evolution from the first stage on: for REST and GraphQL APIs, a reactive stack, MongoDB, Apache Kafka and RabbitMQ, Amazon Web Services, clients in React, on Android and iOS, in Flutter or Kotlin Multiplatform, and for technologies that are not named yet; naming a technology here does not add it to the plan. Every decision is therefore also weighed by whether it makes a later integration harder. The readiness lies in clear boundaries, such as services that do not depend on an interface, public identifiers that do not depend on the storage and errors that a client can tell apart without reading their text, while the code that serves one technology, such as events for a broker or reactive types, is written in the stage that needs it.

The database is designed so that three later moves stay easy: from one DBMS to another, from the application's own users to Keycloak or a similar identity provider, and from passwords to OAuth 2.0 / OpenID Connect. Tables and columns use types that every DBMS of the project accepts and no feature of a single DBMS; the tests against every DBMS prove that the schemas behave alike. Rules about the content of the data — such as the characters and the length of a username — belong to the domain and are never left to a setting of a DBMS such as its collation. They follow the standard practice of Jakarta Validation: each rule is atomic, a constraint of its own with its message, and is never merged with another one into a common expression, the rules of one value are composed into one constraint annotation of the domain, such as `@Username`, and that annotation is put on the field of the entity, on the field of every form and on the parameter of every service method that accepts the value, so each rule and its message are written once and every interface obeys them. A form is checked with `@Valid` when a request arrives, a service method by the method validation of Spring, switched on by `@Validated` on its class, when it is called, the entity by Hibernate before it is inserted or updated, and the constraints of the schema, such as `not null` and `unique`, protect the data against everything else, such as a row written past the application, and the mapping of an entity states the same constraints of its columns — `unique`, `nullable` and `length` in `@Column` — so the model shows what its data must be and a generated schema matches the written one; a constructor of an entity checks only that its required arguments are not `null`. A problem is first assigned to the model or to the user interface: the model rejects what may not be stored, while a decision about how to help the user — converting what was typed, suggesting a correction, showing the stored form — belongs to the interface, and the model does not take it. Names are in lowercase and are always quoted, so a reserved word such as `user` is a valid name: Hibernate quotes every name it generates (`hibernate.globally_quoted_identifiers`) and also has keyword quoting switched on (`hibernate.auto_quote_keyword`), which is redundant while every name is quoted but keeps reserved words safe if global quoting is ever switched off, and hand-written SQL quotes every name with the quotes of its DBMS — double quotes in PostgreSQL, backticks in MySQL. Identity — sign-in data such as the username and the password — is kept apart from the data of the application: other tables refer to a user only by the application's own key, never by a username or an email, so that moving sign-in to an identity provider replaces the sign-in columns of the user with the provider's subject identifier and leaves every reference unchanged. Roles on a note belong to the application; global roles move to the identity provider. The user schema that Spring Security ships for `JdbcUserDetailsManager` (`users.ddl` in `spring-security-core`) and the implementations of Spring Security are the reference for users and their roles, and every deviation from them is recorded with its reason. Where no standard defines a rule of the domain, such as the characters of a username, the rule follows widely known systems such as GitHub and Linux wherever possible, and where they differ it is the rule that all of them accept at once.

A project starts from what its generator produces — Spring Initializr for a stage, `gradle init` for a plain Gradle project — and keeps the default behaviour of its tools. Every technology goes the whole way from its defaults to the needs of the application: it is first used as Spring Boot or the technology itself provides it, and every adaptation then comes as a step of its own, motivated by a problem of the default that has been seen in work. Every known issue of a default is recorded in the documentation — a compromise in ADR 0001, a warning in the "Known warnings" section of the stage `README.md` — and is resolved when it starts to matter.

Copying code between stages is a deliberate exception to DRY: every directory is a snapshot of its stage. Inside a stage DRY applies fully.

Standards — RFCs, specifications, the documentation on docs.spring.io — outweigh tutorials and the user's own proposals; a deviation from a standard is allowed only with a stated reason. Architectural decisions are made by the user: the assistant describes the options and gives a recommendation. The code is changed only after the user has agreed to the concrete solution and given an explicit command; a general request, such as to improve the code, asks for proposals.

Facts about Spring — whether a starter exists, its name, its version, its status — are checked against Spring Initializr, docs.spring.io and GitHub spring-projects when a stage starts, never from memory and never through the Maven Central search, whose index lags behind.

## Documentation

All documentation, comments and project content are written in correct technical English. Conversation with the user is in Russian.

Every place of the project — code, configuration and documentation — uses the most precise term and keeps related concepts apart according to their context: for example, the DBMS (PostgreSQL, MySQL), selected by a profile; its server, a Docker or Testcontainers container; and the `notes` database on that server.

Documentation is written for its reader: coherent text organised in sections with an introduction, recording the outcome of a decision and its reason, without a chronicle of the discussion, quotations or notes such as "as requested by the user". A rejected option is recorded with its explanation, and with an example where the reason is not obvious, in the same place rather than by a reference.

Between commits existing records are only edited in place; new records are not added next to them, and a new record appears only after a commit. Until the first stage has working code, decisions are written into the existing records even after a commit, because the plan is still being shaped. For ADRs this means that a decision made after the last commit goes into an existing record, and a new ADR is created only for a decision made after a commit. ADRs live in `docs/adr/`, one decision per file `NNNN-title.md`. Reference notes on a technology or a concept that several stages rely on live in `docs/notes/`, one topic per file; they explain how a thing works and what the options are, and the decisions stay in the ADRs and the stage `README.md` files.

## Code style

The rules below apply to every file of the project, whatever its format or language — Java, Gradle, properties or any other — including the files that a generator such as Spring Initializr produces, which are brought in line with them after generation.

- A file is clear and complete for its reader and as concise as that allows: it says what the reader needs once, in the place where it belongs, and leaves the details to the file that describes them — a class does one thing without dead code, repeated logic or comments that repeat the code, and a stage `README.md` refers to a note rather than repeating it.
- Indentation is four spaces; tabs are not used.
- Two blank lines never stand in a row.
- A file ends with exactly one line break after its last line, with no blank lines at its end.
- Exactly one blank line follows the line that opens a class.
- No blank line precedes a closing brace, except in an empty class or method body, which holds exactly one blank line between its braces.
- A call is not nested in the arguments of another call: its result first goes into an explaining variable, whose name says what the result is, so that each line does one thing and every intermediate value has a name. A call that only returns a value that already exists, such as a getter or `Customizer.withDefaults()`, is passed directly, because a variable would add no meaning to a name that already says what the value is: `create(signUpForm.getUsername(), signUpForm.getPassword())`. The supplier of `orElseThrow` is the other exception: its lambda only creates the exception with its message and stays one expression, even when the line becomes long, because a block with a variable would only stretch a single throw: `orElseThrow(() -> new UsernameNotFoundException(ModelConstants.USER_NOT_FOUND_MESSAGE.formatted(username)))`.
- Abbreviations in identifiers are written in capitals, except `Id`.
- The attributes of an annotation are written in the order in which the annotation declares them, such as `name`, `unique`, `nullable`, `updatable` and `length` of `@Column`, except `message` of a constraint of Jakarta Validation, which always comes last, after what defines the constraint, so that every constraint reads alike: `@Size(max = ModelConstants.USERNAME_MAX_LENGTH, message = "{username.too-long}")` as `@Pattern(regexp = ModelConstants.USERNAME_CHARACTERS_PATTERN, message = "{username.characters}")`.
- Regular expressions are written to be read easily and cause no warnings in the editor: as POSIX extended regular expressions (ERE), with another feature of Java, such as a lookahead, only where it makes the expression clearer; similar rules have expressions of the same form.
- Magic numbers and strings are avoided always and everywhere: such a value is a constant with a clear name, in a dedicated constants file for its layer — `WebConstants` for the web layer, `ModelConstants` for the domain model — rather than a private field of its class.
- HTML attributes follow the conventions of Spring: when Spring's own templates use an attribute, the project's templates use it too; this includes `type="text"`, `type="submit"` and `required` on the inputs of a login form.
- Classes and packages never refer to each other in a circle: a dependency goes one way.
- A service is an interface and a repository-backed implementation named after its data source: `UserService` and `RepositoryUserService`, `NoteService` and `RepositoryNoteService`. Callers inject the interface. The name of an implementation states its source so that a second implementation — such as one backed by MongoDB — can be added without renaming; a name such as `CustomUserService` or `UserServiceImpl` says nothing about the source and cannot distinguish two implementations.
- An instance field is always accessed through `this.`, also where no parameter or local variable hides it.
- An enum is a flat list of names without fields; what its values allow or depend on is kept in a separate mapping, and a new value never needs a new flag column or field in every layer.
- Code is clear at first sight even to a beginner: a plain guard `if` is preferred to a clever construction that hides the branch.
- Tests use consistent data — the same value everywhere unless a test is built on a different one — stay on one level of abstraction, comparing objects rather than strings of JSON, and name their values after their role, such as `requestBody`, `responseBody` and `expected`.
- A getter is added together with the first code that needs it, never in advance; the getters of the entities are the exception, because without them the editor reports the fields as unused.

For now the rules are kept with the tools at hand — `.editorconfig` and the formatter of the editor — and with discipline. A later stage of its own, not yet placed in the sequence, chooses, adds and tries one flexible tool that both checks the formatting in the build and formats the code, and that integrates equally with every development environment, preferably highlighting violations while the code is edited rather than only in the build, so that no editor is the source of truth.

## Code and build

The repository is named `notes-spring`; the application is named `notes` in every stage — the Gradle project, `spring.application.name` and the package `com.example.notes`.

Builds and tests pass, and the code shows in the editor, without errors and warnings caused by the project's own code and configuration; a warning of the editor that only a hint in the code can resolve, such as the type of a variable that a Thymeleaf template receives from a flash attribute, is resolved with that hint. Reports of unused fields and methods are accepted: a framework such as Hibernate or Spring calls them through reflection, which the editor does not see, or a later step calls them. Warnings that a tool emits in its default behaviour are accepted and not suppressed by custom configuration.

When a step is finished — the build passes and the documentation is synchronised — the assistant proposes a commit and push with the planned commit messages before moving on. Commits and pushes are made only on an explicit request of the user; requests such as "do it", "apply" or "go" are not requests to commit, and a question such as "should we commit?" is answered, not carried out. The Russian command `Зафиксируй` ("commit it") means: synchronise the documentation, commit and push. Every request to commit and push starts with a review of the repository: the assistant first reports what needs attention, if anything, and only after the user has considered those points records in the documentation what the commit requires, commits and pushes. Dates in the documentation are taken from the `date` command.

## Working with the assistant

These rules keep the way of work independent of one device and of the private memory of the assistant: whatever the assistant remembers about the project and the way of work is recorded here or in the documentation, and the memory only repeats it.

- The state of the work is read from git and from the stage `README.md` — its "Order of work", with the done steps marked, and its "Open questions" — never from memory or from the name of a branch. At the start of a session the assistant reminds, without being asked, of what has to be done: the remaining steps of the current stage in order, the decisions that come before each of them, and the one decision needed now. The question "что нам нужно сейчас чтобы наше приложение заработало?" is answered with the same plan.
- The user writes the code by default and the assistant advises; the assistant writes code only on an explicit command for a concrete solution that the user has agreed to. A question, agreement with an idea, an emotional reaction to an omission or "do it" in general is not such a command, and a step does only what was named. Work goes one small step at a time, one function through as few layers as possible, each step discussed before it is made.
- Open decisions are taken one at a time: the problem and its causes are analysed first, then the options with their reasons and a recommendation, and the next question comes only after the user has closed the current one. Within a step only the current step is named. A topic that the user has deferred is not mentioned until the user raises it. The assistant does not repeat or introduce names of modules or classes that are not decided yet. When the user follows a clear line of thought, the assistant takes it to its conclusion rather than offering a menu of alternatives.
- Before proposing a solution the assistant looks for the standard pattern, another formulation and the alternatives, and for an earlier solution of a similar task in the project and under the tag `legacy-2026-11`, as a source of ideas rather than a template. An analysis names the mechanism, its source and a criterion that can be checked, never "this is how it is done". That something is already documented is not an argument of its correctness.
- Before any change the assistant reads every file that the change touches. It never reverts changes in the working copy that it did not make, and makes no change that no rule or request asks for. Custom build logic is proposed in words first. A link that the user sends is read at once, before anything else. "Check" means check and fix what is found, asking only where behaviour would change.
- Facts — versions, dates, prices, names and behaviour of libraries — are checked against their sources, and the behaviour of a library against the version that the project actually uses. A statement says where it comes from: the text of a page, the bytecode of a jar, or memory; "according to the documentation" is written only of a sentence that is on the page.
- The application runs against its real DBMS server and never through `bootTestRun`; before running the application or tests that need Docker, the assistant starts Docker and the server itself. After every step the build runs with `./gradlew clean check`, and before a commit with `./gradlew clean build`. The `.idea/` directory is never committed.
- The assistant answers in Russian, briefly — the recommendation first, without digressions — in literary Russian without anglicised slang, and writes the names of products as their vendors do, such as MySQL and PostgreSQL. Every decision is also weighed for a team that works in different development environments, and standards that every environment supports, such as `.editorconfig`, are preferred to the settings of one editor.
- On a request to update the documentation, "on the basis of the dialogue" or in other words, every outcome of the conversation that concerns the project is written into this file, an ADR, a stage `README.md` or `docs/notes/`, every existing record that the outcome touches, the notes in `docs/notes/` included, is corrected, and the memory of the assistant is brought in line with it.
