# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect. The technologies follow the path of large systems such as Facebook: each one appears when the previous solution is no longer enough, as [ADR 0001](docs/adr/0001-evolution-in-stages.md) describes.

The first stage is broad on purpose: it holds the whole minimum viable product, [described in CLAUDE.md](CLAUDE.md#the-minimum-viable-product), with the REST API, JPA, JDBC and MongoDB, NullAway, ArchUnit, jMolecules and Spring Modulith. The stages that were planned for them keep their numbers in the table until ADR 0001 decides what becomes of them. The REST API is fixed by the acceptance tests in 24; from then on it grows only by addition, and only the authentication method changes once, in 46. Until then the API uses HTTP Basic, a temporary exception from the rule that the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 36 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The structure rests on five points, described in [CLAUDE.md](CLAUDE.md#the-foundation):

- hexagonal architecture: the core does not know the technologies around it;
- each function, such as users or notes, is whole and independent, so that it can become a microservice later;
- every adapter is a Gradle module, and a starting point chooses the modules of an application;
- jMolecules names the concepts of the domain, and ArchUnit checks the rules;
- Spring Modulith checks the boundaries between the functions.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 31.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes and accounts in the browser, each managed only by its owner, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Spring Security, a storage port with Spring Data JPA on Hibernate, Spring Data JDBC and Spring Data MongoDB, each in a Gradle module, on PostgreSQL, MySQL or MongoDB, with a starting point for each technology of storage and the DBMS chosen at the start, MySQL by default, the server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`; tests with every storage with Testcontainers | junior |
| 02 | [nullaway](02-nullaway) | built in 01: `null` checked by the compiler in every package, with Error Prone and NullAway | junior |
| 03 | [archunit](03-archunit) | built in 01: the rules of the architecture of the project checked by tests | junior |
| 04 | [jmolecules](04-jmolecules) | built in 01: the concepts of domain-driven design named in the code, their rules checked by ArchUnit | junior |
| 05 | [spring-modulith](05-spring-modulith) | built in 01: boundaries of the modules verified by a test, their diagrams drawn from the code | junior |
| 06 | [markdown](06-markdown) | notes in Markdown | junior |
| 07 | [pagination](07-pagination) | paginated and sorted list of notes | junior |
| 08 | [command-query-separation](08-command-query-separation) | commands and queries separated in the services | junior |
| 09 | [flyway](09-flyway) | versioned schema migrations for every DBMS | junior |
| 10 | [method-security](10-method-security) | note sharing with roles | junior |
| 11 | [in-app-notifications](11-in-app-notifications) | notifications on the pages of the application from Spring application events between the modules, each module tested by itself | junior |
| 12 | [event-publication-registry](12-event-publication-registry) | a notification that failed is kept and delivered again, with Spring Modulith | junior |
| 13 | [access-delegation](13-access-delegation) | the owner lets a user give others reading, or reading and editing | junior |
| 14 | [link-sharing](14-link-sharing) | reading of a note by a link, without sign-in | junior |
| 15 | [optimistic-locking](15-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 16 | [note-history](16-note-history) | versions of a note, which can be viewed and restored | junior |
| 17 | [link-editing](17-link-editing) | a link that also allows editing, if the owner chooses so | junior |
| 18 | [ownership-transfer](18-ownership-transfer) | the owner hands a note over to another user | junior |
| 19 | [server-sent-events](19-server-sent-events) | live notification feed | junior |
| 20 | [websocket](20-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 21 | [email-notifications](21-email-notifications) | notifications by email | junior |
| 22 | [rest-api](22-rest-api) | built in 01: JSON REST API next to the pages; HTTP Basic for now | junior |
| 23 | [problem-details](23-problem-details) | built in 01: errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 24 | [rest-assured](24-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 25 | [spring-rest-docs](25-spring-rest-docs) | API documentation from tests | junior |
| 26 | [openapi](26-openapi) | built in 01: springdoc-openapi, Swagger UI | junior |
| 27 | [spring-boot-actuator](27-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 28 | [structured-logging](28-structured-logging) | structured JSON logs | junior |
| 29 | [docker](29-docker) | container image with `bootBuildImage` | junior |
| 30 | [docker-compose](30-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 31 | [twelve-factor-app](31-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 32 | [nginx](32-nginx) | TLS reverse proxy in front of the application | junior |
| 33 | [progressive-web-app](33-progressive-web-app) | installable application with a page of its own for a missing connection | junior |
| 34 | [github-actions](34-github-actions) | build and test pipeline | junior |
| 35 | [jenkins](35-jenkins) | second equal pipeline, Configuration as Code | junior |
| 36 | [amazon-web-services](36-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 37 | [spring-cache-abstraction](37-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 38 | [redis-cache](38-redis-cache) | the same cache in Redis | middle |
| 39 | [spring-session](39-spring-session) | session in Redis, two instances | middle |
| 40 | [redis-pub-sub](40-redis-pub-sub) | live feed and note presence across instances | middle |
| 41 | [prometheus](41-prometheus) | metrics collection and alerts | middle |
| 42 | [grafana](42-grafana) | dashboards | middle |
| 43 | [grafana-loki](43-grafana-loki) | logs collected in Grafana Loki | middle |
| 44 | [elasticsearch](44-elasticsearch) | full-text search in a separate read model | middle |
| 45 | [spring-batch](45-spring-batch) | rebuild of the search index by a batch job | middle |
| 46 | [spring-authorization-server](46-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 47 | [email-verification](47-email-verification) | email confirmation in `auth-server` | middle |
| 48 | [phone-verification](48-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 49 | [multi-factor-authentication](49-multi-factor-authentication) | second factor with Spring Security | middle |
| 50 | [keycloak](50-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 51 | [google-docs-export](51-google-docs-export) | export of a note to Google Docs | middle |
| 52 | [spring-cloud-gateway](52-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 53 | [token-relay](53-token-relay) | browser sign-in at the gateway, token relay | senior |
| 54 | [react](54-react) | single-page application behind the gateway | senior |
| 55 | [collaborative-editing](55-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 56 | [offline-editing](56-offline-editing) | notes read, created and edited without a connection | senior |
| 57 | [web-push](57-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 58 | [react-native](58-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 59 | [mobile-push-notifications](59-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 60 | [rabbitmq](60-rabbitmq) | notifications as the first separate service | senior |
| 61 | [apache-kafka](61-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 62 | [micrometer-tracing](62-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 63 | [grafana-tempo](63-grafana-tempo) | traces stored and shown in Grafana | senior |
| 64 | [spring-cloud-openfeign](64-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 65 | [http-service-clients](65-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 66 | [spring-cloud-contract](66-spring-cloud-contract) | consumer-driven contract tests | senior |
| 67 | [saga](67-saga) | sagas over broker events with compensation | senior |
| 68 | [spring-cloud-config](68-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 69 | [eureka](69-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 70 | [spring-framework-resilience-features](70-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 71 | [resilience4j](71-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 72 | [gateway-rate-limiting](72-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 73 | [graphql](73-graphql) | combined reads across services next to the unchanged REST API | senior |
| 74 | [grpc](74-grpc) | hot internal call over gRPC | senior |
| 75 | [kubernetes](75-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 76 | [kubernetes-service-discovery-and-configuration](76-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 77 | [horizontal-pod-autoscaling](77-horizontal-pod-autoscaling) | services scale with load | senior |
| 78 | [graalvm](78-graalvm) | native images with Spring AOT | senior |
| 79 | [domain-driven-design](79-domain-driven-design) | aggregates, value objects, domain events | architect |
| 80 | [hexagonal-architecture](80-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 81 | [mongodb](81-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 82 | [command-query-responsibility-segregation](82-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 83 | [event-sourcing](83-event-sourcing) | notes stored as a sequence of events | architect |
| 84 | [spring-ai](84-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 85 | [spring-webflux](85-spring-webflux) | second web stack, choice by measurement | architect |

Compose HTML with Spring MVC in place of the templates of Thymeleaf, and server-side rendering of single-page applications in React, Vue and similar frameworks, are planned but not yet placed in the sequence.

The black-box [acceptance tests](acceptance-tests) run against every stage from 24. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
