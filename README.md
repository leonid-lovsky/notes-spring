# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect. The technologies follow the path of large systems such as Facebook: each one appears when the previous solution is no longer enough, as [ADR 0001](docs/adr/0001-evolution-in-stages.md) describes.

The first stage is broad on purpose: it holds the whole [minimum viable product](docs/roadmap.md#the-minimum-viable-product), with the pages, the REST API, JPA, JDBC and MongoDB, NullAway, ArchUnit, jMolecules and Spring Modulith. The REST API is fixed by the acceptance tests in 03; from then on it grows only by addition, and only the authentication method changes once, in 39. Until then the API uses HTTP Basic, a temporary exception from the rule that the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 29 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The structure rests on five points, described in [ARCHITECTURE.md](ARCHITECTURE.md#the-foundation):

- hexagonal architecture: the core does not know the technologies around it;
- each function, such as users or notes, is whole and independent, so that it can become a microservice later;
- every adapter is a Gradle module, and a starting point chooses the modules of an application;
- jMolecules names the concepts of the domain, and ArchUnit checks the rules;
- Spring Modulith checks the boundaries between the functions.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 24.

Status: the minimum viable product is built in 01, which is being read and settled; the stages after it are planned.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes and accounts in the browser, each managed only by its owner, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Spring Security, a storage port with Spring Data JPA on Hibernate, Spring Data JDBC and Spring Data MongoDB, each in a Gradle module, on PostgreSQL, MySQL or MongoDB, with a starting point for each technology of storage and the DBMS chosen at the start, MySQL by default, the server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`; tests with every storage with Testcontainers | junior |
| 02 | [flyway](02-flyway) | versioned schema migrations for every DBMS | junior |
| 03 | [acceptance-tests](03-acceptance-tests) | black-box acceptance tests; the contract of the API is fixed | junior |
| 04 | [spring-rest-docs](04-spring-rest-docs) | API documentation from tests | junior |
| 05 | [markdown](05-markdown) | notes in Markdown | junior |
| 06 | [pagination](06-pagination) | paginated and sorted list of notes | junior |
| 07 | [command-query-separation](07-command-query-separation) | commands and queries separated in the services | junior |
| 08 | [method-security](08-method-security) | note sharing with roles | junior |
| 09 | [in-app-notifications](09-in-app-notifications) | notifications on the pages of the application from Spring application events between the modules, each module tested by itself | junior |
| 10 | [event-publication-registry](10-event-publication-registry) | a notification that failed is kept and delivered again, with Spring Modulith | junior |
| 11 | [access-delegation](11-access-delegation) | the owner lets a user give others reading, or reading and editing | junior |
| 12 | [link-sharing](12-link-sharing) | reading of a note by a link, without sign-in | junior |
| 13 | [optimistic-locking](13-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 14 | [note-history](14-note-history) | versions of a note, which can be viewed and restored | junior |
| 15 | [link-editing](15-link-editing) | a link that also allows editing, if the owner chooses so | junior |
| 16 | [ownership-transfer](16-ownership-transfer) | the owner hands a note over to another user | junior |
| 17 | [server-sent-events](17-server-sent-events) | live notification feed | junior |
| 18 | [websocket](18-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 19 | [email-notifications](19-email-notifications) | notifications by email | junior |
| 20 | [spring-boot-actuator](20-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 21 | [structured-logging](21-structured-logging) | structured JSON logs | junior |
| 22 | [docker](22-docker) | container image with `bootBuildImage` | junior |
| 23 | [docker-compose](23-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 24 | [twelve-factor-app](24-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 25 | [nginx](25-nginx) | TLS reverse proxy in front of the application | junior |
| 26 | [progressive-web-app](26-progressive-web-app) | installable application with a page of its own for a missing connection | junior |
| 27 | [github-actions](27-github-actions) | build and test pipeline | junior |
| 28 | [jenkins](28-jenkins) | second equal pipeline, Configuration as Code | junior |
| 29 | [amazon-web-services](29-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 30 | [spring-cache-abstraction](30-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 31 | [redis-cache](31-redis-cache) | the same cache in Redis | middle |
| 32 | [spring-session](32-spring-session) | session in Redis, two instances | middle |
| 33 | [redis-pub-sub](33-redis-pub-sub) | live feed and note presence across instances | middle |
| 34 | [prometheus](34-prometheus) | metrics collection and alerts | middle |
| 35 | [grafana](35-grafana) | dashboards | middle |
| 36 | [grafana-loki](36-grafana-loki) | logs collected in Grafana Loki | middle |
| 37 | [elasticsearch](37-elasticsearch) | full-text search in a separate read model | middle |
| 38 | [spring-batch](38-spring-batch) | rebuild of the search index by a batch job | middle |
| 39 | [spring-authorization-server](39-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 40 | [email-verification](40-email-verification) | email confirmation in `auth-server` | middle |
| 41 | [phone-verification](41-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 42 | [multi-factor-authentication](42-multi-factor-authentication) | second factor with Spring Security | middle |
| 43 | [keycloak](43-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 44 | [google-docs-export](44-google-docs-export) | export of a note to Google Docs | middle |
| 45 | [spring-cloud-gateway](45-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 46 | [token-relay](46-token-relay) | browser sign-in at the gateway, token relay | senior |
| 47 | [react](47-react) | single-page application behind the gateway | senior |
| 48 | [collaborative-editing](48-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 49 | [offline-editing](49-offline-editing) | notes read, created and edited without a connection | senior |
| 50 | [web-push](50-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 51 | [react-native](51-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 52 | [mobile-push-notifications](52-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 53 | [rabbitmq](53-rabbitmq) | notifications as the first separate service | senior |
| 54 | [apache-kafka](54-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 55 | [micrometer-tracing](55-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 56 | [grafana-tempo](56-grafana-tempo) | traces stored and shown in Grafana | senior |
| 57 | [spring-cloud-openfeign](57-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 58 | [http-service-clients](58-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 59 | [spring-cloud-contract](59-spring-cloud-contract) | consumer-driven contract tests | senior |
| 60 | [saga](60-saga) | sagas over broker events with compensation | senior |
| 61 | [spring-cloud-config](61-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 62 | [eureka](62-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 63 | [spring-framework-resilience-features](63-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 64 | [resilience4j](64-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 65 | [gateway-rate-limiting](65-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 66 | [graphql](66-graphql) | combined reads across services next to the unchanged REST API | senior |
| 67 | [grpc](67-grpc) | hot internal call over gRPC | senior |
| 68 | [kubernetes](68-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 69 | [kubernetes-service-discovery-and-configuration](69-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 70 | [horizontal-pod-autoscaling](70-horizontal-pod-autoscaling) | services scale with load | senior |
| 71 | [graalvm](71-graalvm) | native images with Spring AOT | senior |
| 72 | [domain-driven-design](72-domain-driven-design) | aggregates, value objects, domain events | architect |
| 73 | [command-query-responsibility-segregation](73-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 74 | [event-sourcing](74-event-sourcing) | notes stored as a sequence of events | architect |
| 75 | [spring-ai](75-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 76 | [spring-webflux](76-spring-webflux) | second web stack, choice by measurement | architect |

Compose HTML with Spring MVC in place of the templates of Thymeleaf, and server-side rendering of single-page applications in React, Vue and similar frameworks, are planned but not yet placed in the sequence.

## Documents

| Document | What it holds |
|---|---|
| [ARCHITECTURE.md](ARCHITECTURE.md) | how the application is built now |
| [docs/roadmap.md](docs/roadmap.md) | how a stage is made, the technologies, what is not placed yet |
| [docs/conventions.md](docs/conventions.md) | how the code, the tests and the documents are written |
| [docs/adr](docs/adr) | the decisions with their alternatives |
| [docs/notes](docs/notes) | notes on technologies and concepts |
| [acceptance-tests](acceptance-tests) | the black-box tests that run against every stage from 03 |
| [CLAUDE.md](CLAUDE.md) | the rules for the assistant, Claude Code |

The previous attempt of the project is kept under the tag `legacy-2026-11`.
