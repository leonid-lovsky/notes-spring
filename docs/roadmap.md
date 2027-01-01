# Roadmap

This file says what the project is going to be and how a stage is made. It is read when a stage, its order, its content or a technology is discussed. The stages themselves are in the table of [README.md](../README.md), each is described in its own `README.md`, and the reasoning behind the sequence is in [ADR 0001](adr/0001-evolution-in-stages.md).

## What the project shows

This repository shows the evolution of one application from a classic monolith to a distributed, configurable, resilient system. Its purpose is to master Spring technologies and to demonstrate them to employers, following the path from junior to senior and architect with standard tools and without exotic choices. Exotic is code that a developer does not understand without an explanation, and a tool that is rarely used.

The application is the same in every stage: notes written in Markdown, users with registration, pages in several languages, note sharing with roles and by a link, editing of a note by several users or by one user on several devices, the history of a note, notifications on the pages with a live feed over Server-Sent Events, by email, on the desktop and on a mobile device, and full-text search of notes. The first stage is a monolith with server-rendered pages and a REST API; every following stage adds one step — a technology, a pattern or a function — so the functionality grows stage by stage.

The REST API appears in 01, its contract is fixed by the acceptance tests in 03, and from then on it grows only by addition: behaviour defined in an earlier stage does not change. Only the authentication changes once, from HTTP Basic to OAuth 2.0 / OpenID Connect, in 39 or earlier, as [passwords-and-apis.md](notes/passwords-and-apis.md) explains. The REST API, JDBC next to JPA, the support of MongoDB, NullAway, ArchUnit, jMolecules, Spring Modulith, `ProblemDetail` and the description with OpenAPI belong to 01, so that their problems are met while there is little code. The nine stages that had been planned for them were removed on 1 January 2027 and the others renumbered: there are 76.

The code and the documentation of the previous attempt of the project are kept under the tag `legacy-2026-11` and serve as a reference only.

## The minimum viable product

The author decided on 1 January 2027 that the minimum viable product is as broad as possible and is built whole in `01-monolith`. It is both the smallest whole application and the foundation of [ARCHITECTURE.md](../ARCHITECTURE.md#the-foundation), proved in code. It was finished on the same day, apart from what is put off below.

| Part | Included |
|---|---|
| Structure | ports and adapters, every adapter a Gradle module |
| Storage | Spring Data with JPA, JDBC and MongoDB; MySQL, PostgreSQL and MongoDB; tests with Testcontainers |
| Pages | Spring MVC with Thymeleaf, as in the Spring PetClinic; forms with their errors, English and Russian, Bootstrap |
| REST API | as in the Spring PetClinic REST: HTTP Basic, errors as `ProblemDetail`, models of its own for the answers, a description with OpenAPI |
| Security | Spring Security for both interfaces |
| `null` | JSpecify in every package, checked by NullAway with Error Prone |
| Rules | ArchUnit, jMolecules, Spring Modulith |
| Functions | notes: create, read, edit, delete; account: sign up, in and out, change the username and the password, delete |
| Tests | every combination of a technology and a DBMS through the pages, through the API, with `RestTestClient` and with REST Assured, and across the two; every kind of test of Spring that the stage can use, listed with the missing ones in [spring-tests.md](notes/spring-tests.md) |

The password can be changed through the API as well, and a user signs up through it, as in the Spring PetClinic REST, so that both interfaces do the same; decided by the author on 1 January 2027 for the minimum viable product, against the goal that a password never passes through an API. Further questions of security and validation, such as the check against common passwords, all the broken rules of a field at once and the way of the password out of the API, are taken up after the minimum viable product and before the application is reachable from the internet. What protects the application already is not taken away. The description with OpenAPI is made from the code by springdoc-openapi, while the Spring PetClinic REST makes code from a description written by hand, and the addresses carry no version, while `v1` and `v2` stand in those of the PetClinic REST; both were chosen by the assistant and may be reconsidered.

That the first stage is so broad goes against the rule that a stage adds one small step and that the first one holds only what a junior uses. Its gain is that every later stage is written under all the checks and with both interfaces from the start; its price is that the history of directories no longer shows these steps one by one. They stay visible as commits and as steps of "Order of work" in `01-monolith/README.md`, each of which still does one thing. Everything from Markdown on, sharing and notifications included, stays in the later stages.

## Stages

Every stage is a standalone application in its own directory. The first stage is always `01-monolith`; every following stage starts as a copy of the previous one and adds one key step, motivated by a problem of the previous stage. A directory is named after the full official name of the key technology of its stage, in lower case with hyphens and without abbreviations (`docker-compose`, `spring-boot-actuator`, `spring-cloud-gateway`); a stage whose step is a pattern or a function is named after the full name of that pattern or function (`command-query-separation`, `saga`, `in-app-notifications`, `email-verification`); only `monolith` names the baseline. Patterns and supporting practices — contract tests, failure tests, page tests — belong to the stage of the step that introduces them. The number of stages is not limited, and the levels may have different numbers of stages. The order of the stages that are not yet built is flexible: an argument about a stage is weighed on its merits, and a better order changes the plan rather than being rejected because of the current one.

The stages that concern a note are to be revised so that access to a note and its interaction with other entities are not mixed in one stage; the number and the order of the stages may change. The proposed sequence is in the open questions of ADR 0001, and the table of `README.md` keeps the previous one until it is decided.

Some topics are planned but not yet placed in the sequence: their stages, their place and the part of the application or a separate application that uses them are decided later.

- Compose HTML with Spring MVC: the pages of Thymeleaf replaced by an interface in code, written in Kotlin, while the rest of the application stays in Java. The stage starts only when Compose HTML and its integration with Spring are released; until then the pages are built with Thymeleaf, as [model-driven-ui.md](notes/model-driven-ui.md) explains.
- Server-side rendering of single-page applications in React, Vue and similar frameworks: search engine optimisation, a faster first display of a page and previews of links.

## How a stage is built

**Order.** The project grows iteratively, smoothly, linearly and atomically.

- Every stage is a working application, a separate project and a separate directory; a directory never holds two stages.
- Each stage adds the smallest step that still gives a working result, and a stage that does two things is split. Every requirement of the application is a visible stage of its own rather than a detail of another stage.
- Simple and elementary technologies and patterns come first, complex and advanced ones last. The first stage contains only what a junior uses in a first application, with two exceptions: the contents of the minimum viable product, and the structure with its identical behaviour for every combination of technologies, which has to be clear to a junior without being usual for one.
- A step comes after the step it builds on: Docker Compose needs the Docker images of 22 and comes after that stage. A step that needs several processes comes after the system is distributed.
- The Spring way comes before an external technology for the same task.
- Alternatives come next to each other, the first one, then the second one selected by configuration or replacing the first: Spring Cache Abstraction in memory and Redis, GitHub Actions and Jenkins, Spring Authorization Server and Keycloak, RabbitMQ and Apache Kafka, Spring Cloud OpenFeign and HTTP service clients.

The sequence of directories shows three lines at once: the development of the project, the mastering of technologies, and the roadmap of a developer, junior, middle, senior and architect, in the order in which a Spring developer usually learns the technologies. The technologies repeat the path of large systems such as Facebook: one appears when the previous solution is no longer enough, while the application stays an application for notes and the tools stay the standard ones. The chain of limits behind it and its gaps in the present plan, such as the work on the database itself, are in ADR 0001. The last stages call for an architectural decision based on trade-offs and measurements rather than for one more technology.

**Copy.** Stages are built strictly one after another. Work on a stage starts with a commit that copies the previous directory, so the history shows what the stage changed. Copying code between stages is a deliberate exception to DRY: every directory is a snapshot of its stage. Inside a stage DRY applies fully.

**Slices.** Inside a stage the work goes in vertical slices: each function is built through every layer at once, from the database to the user interface, so that something working can be tried in the browser as early as possible. The user interface of a function is written together with the backend that serves it, never after the whole backend. A slice is built in small atomic steps, each of which changes as few layers as it can, keeps the application working and adds one thing that can be tried in the browser — for example, the page with an empty form, then the creation of the record, then each answer to a rejected input. A change of behaviour comes with its tests. In 01 they waited until the structure had taken shape and were written on 1 January 2027.

**Finished.** Every stage is ready to be tested, operated and shown to an employer, and reflects one small step in skills and technology stack — no more than the step needs. At every stage the application is a whole, finished product: every part that it has works, is complete and structured, is styled and convenient to use, so a stage adds a function only together with everything that a user of a finished product expects of it, and a stage that adds only infrastructure leaves the product as whole as it was. The same holds for every level of maturity: a version with stubbed data is a working product whose data are not real yet, and a minimum viable product is complete, styled, structured and convenient, with fewer functions rather than rougher ones; neither is a draft with known defects. A stage is finished when the system starts with one command — in 01–21 the application through `bootRun` against the server of its DBMS started by hand in a Docker container with `docker run`, in 22 the application image with `docker run`, from 23 `bootRun` with the DBMS server started by Spring Boot Docker Compose support and the whole stage from the Compose file; the application always runs against a real DBMS server, and the tests against the server that Testcontainers starts — the acceptance tests (from 03) and the tests of the stage pass, the `README.md` is complete and the key decisions are recorded in ADRs. A finished stage is frozen: only bugs and vulnerabilities are fixed in it, and Dependabot keeps its dependencies up to date.

**Builds.** Every stage is a standalone Gradle build, as [conventions.md](conventions.md#dependencies-and-modules) says. CI follows the same layout: one pipeline per stage, triggered only by changes in the stage directory. The pipeline appears in 27 (GitHub Actions); Jenkins joins in 28 as an equal pipeline with the same steps. Both call the same Gradle tasks, so the build logic is not duplicated.

**Environment.** Stages 23–67 run with Docker Compose, stages from 68 on Kubernetes (k3s), both locally and in CI. From 29 every stage is ready for deployment on Amazon Web Services: the Compose files or Kubernetes manifests and the deployment step of the pipelines are in place, but the deployment step stays switched off. It is switched on when the job search starts, because a link to a running system is worth more than a link to code.

**Milestones of a stage.** A stage goes through four milestones, described for 01 in its [README.md](../01-monolith/README.md#road-to-publication): it grows, settles, is proved and is published. Complete tests, polished documentation and a server are not demanded while the code is still being rewritten: in the first milestone the tests guard the operations of the storage, the settled rules and the mistakes that were found, the documentation holds the state, the decisions and the open questions, and the application starts with one command. What is missing for a later milestone is not a defect of the present one; but a milestone is not skipped, and nothing is added in the second one. "Now" names the milestone.

## Technologies

The project is limited to the current Spring portfolio and the features of Spring Boot. The set aims to be the complete toolkit of a Spring developer with the widest current outlook.

- **The current one.** When two technologies are alternatives, the current one is chosen. An outdated or feature-complete one appears only as an intermediate stage that the next stage replaces, such as Spring Cloud OpenFeign before Spring HTTP service clients.
- **Outside Spring only with a reason.** A technology outside the Spring portfolio is used only when matching job postings critically require it or a function of the application cannot work without it.
- **After the Spring way.** It is introduced after the Spring way of solving the same task, as a separate stage: Flyway after Spring Boot SQL initialization, OpenAPI after Spring REST Docs, Keycloak after Spring Authorization Server.
- **The popular one.** Where several tools solve the same task, the choice is made only among the most popular ones: a little-known library is not taken even when it fits the task better, as j2html was not taken for the pages. Popularity is compared only among tools for the same task in the same environment: React serves a backend in any language, so its popularity says nothing about a choice between Java tools.

| Origin | Technologies |
|---|---|
| Spring | Spring Boot SQL initialization, Docker Compose support, mail support and Kubernetes support, `bootBuildImage`, Spring WebSocket, Spring Cache Abstraction, Spring Security multi-factor authentication, Spring Session, Spring REST Docs, Spring Authorization Server, Spring HTTP service clients, Spring Cloud Contract, Spring Cloud Config encryption, Spring Cloud Circuit Breaker, Spring gRPC, Spring Batch, Spring AMQP, Spring AI, Spring AOT |
| Data and messaging | PostgreSQL, MySQL, MongoDB, Flyway, Redis, Elasticsearch, Apache Kafka, RabbitMQ |
| Tests and checks | Testcontainers, REST Assured, jMolecules for the concepts of the architecture in the code, ArchUnit for its rules, Error Prone with NullAway for the check of `null` |
| Interfaces | OpenAPI, React and React Native, Bootstrap for the styling of the pages, Kotlin for the pages with Compose HTML, a CommonMark library for Markdown, Yjs for collaborative editing, a Web Push library for desktop notifications, the Google Docs API for export |
| Operation | Docker and Docker Compose, NGINX, GitHub Actions, Jenkins, Keycloak, Prometheus, Grafana, Grafana Loki, Grafana Tempo, Kubernetes, GraalVM, Amazon Web Services, Mailpit as the mail server of development and tests |

The plan covers the technologies that Java/Spring job postings require almost always. The set of technologies follows these postings, and the project stays ready for an alternative choice: every technology is used through a standard abstraction or protocol where one exists — Spring Data, Spring Cache, Spring Modulith event externalization, Micrometer, OpenTelemetry, OAuth 2.0 / OpenID Connect — so replacing it with an alternative is a change of dependencies and settings rather than of code. Technologies that were considered and not included are listed with their reasons in ADR 0001.

## Acceptance tests

One black-box test suite in `acceptance-tests/`, which holds only its description until 03, runs against every stage from 03 over HTTP only and proves that behaviour defined in an earlier stage does not change, apart from the one change of the authentication in 39. The technologies of a stage are checked by the unit, slice, page and integration tests inside the stage. The boundary of the suite, its parameters and its rules are in [acceptance-tests/README.md](../acceptance-tests/README.md).

## Repository history

The public repository is a portfolio, so its history is clean, tidy and linear. The work happens on the `auth` branch until `01-monolith` is implemented and has been tried on a server. At that point `main` starts a new history from the state of that moment, and the repository gets a `LICENSE`; the previous history, the `auth` branch and the `legacy-2026-11` tag move to a private archive repository and are removed from the public one. This rewrite of public history happens once, only on an explicit request of the author and after the archive has been checked.

From then on the history stays linear: no merge commits, every change is rebased onto `main`, and the repository is configured to require a linear history. Every commit builds and passes the tests, and its message follows Conventional Commits in English (`feat:`, `fix:`, `docs:`, `build:`, `ci:`, `test:`, `refactor:`).
