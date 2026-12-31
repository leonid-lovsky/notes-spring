# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect. The technologies follow the path of large systems such as Facebook: each one appears when the previous solution is no longer enough, as [ADR 0001](docs/adr/0001-evolution-in-stages.md) describes.

The REST API belongs to 01 as well, which the table below does not show yet, next to JPA, JDBC and MongoDB: what remains of 19, 77 and 78 is an open question of ADR 0001. The REST API is fixed by the acceptance tests in 21; from then on it grows only by addition, and only the authentication method changes once, in 43. Until then the API uses HTTP Basic, a temporary exception from the rule that the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 33 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 28.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes and accounts in the browser, each managed only by its owner, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Jakarta Validation, Spring Security, a storage port with Spring Data JPA on Hibernate, Spring Data JDBC and Spring Data MongoDB, each in a Gradle module, on PostgreSQL, MySQL or MongoDB, with a starting point for each technology of storage and the DBMS chosen at the start, MySQL by default, the server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`; tests with every storage with Testcontainers | junior |
| 02 | [spring-modulith](02-spring-modulith) | boundaries of the modules verified by a test, their diagrams drawn from the code | junior |
| 03 | [markdown](03-markdown) | notes in Markdown | junior |
| 04 | [pagination](04-pagination) | paginated and sorted list of notes | junior |
| 05 | [command-query-separation](05-command-query-separation) | commands and queries separated in the services | junior |
| 06 | [flyway](06-flyway) | versioned schema migrations for every DBMS | junior |
| 07 | [method-security](07-method-security) | note sharing with roles | junior |
| 08 | [in-app-notifications](08-in-app-notifications) | notifications on the pages of the application from Spring application events between the modules, each module tested by itself | junior |
| 09 | [event-publication-registry](09-event-publication-registry) | a notification that failed is kept and delivered again, with Spring Modulith | junior |
| 10 | [access-delegation](10-access-delegation) | the owner lets a user give others reading, or reading and editing | junior |
| 11 | [link-sharing](11-link-sharing) | reading of a note by a link, without sign-in | junior |
| 12 | [optimistic-locking](12-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 13 | [note-history](13-note-history) | versions of a note, which can be viewed and restored | junior |
| 14 | [link-editing](14-link-editing) | a link that also allows editing, if the owner chooses so | junior |
| 15 | [ownership-transfer](15-ownership-transfer) | the owner hands a note over to another user | junior |
| 16 | [server-sent-events](16-server-sent-events) | live notification feed | junior |
| 17 | [websocket](17-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 18 | [email-notifications](18-email-notifications) | notifications by email | junior |
| 19 | [rest-api](19-rest-api) | JSON REST API next to the pages; HTTP Basic for now | junior |
| 20 | [problem-details](20-problem-details) | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 21 | [rest-assured](21-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 22 | [spring-rest-docs](22-spring-rest-docs) | API documentation from tests | junior |
| 23 | [openapi](23-openapi) | springdoc-openapi, Swagger UI | junior |
| 24 | [spring-boot-actuator](24-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 25 | [structured-logging](25-structured-logging) | structured JSON logs | junior |
| 26 | [docker](26-docker) | container image with `bootBuildImage` | junior |
| 27 | [docker-compose](27-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 28 | [twelve-factor-app](28-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 29 | [nginx](29-nginx) | TLS reverse proxy in front of the application | junior |
| 30 | [progressive-web-app](30-progressive-web-app) | installable application with a page of its own for a missing connection | junior |
| 31 | [github-actions](31-github-actions) | build and test pipeline | junior |
| 32 | [jenkins](32-jenkins) | second equal pipeline, Configuration as Code | junior |
| 33 | [amazon-web-services](33-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 34 | [spring-cache-abstraction](34-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 35 | [redis-cache](35-redis-cache) | the same cache in Redis | middle |
| 36 | [spring-session](36-spring-session) | session in Redis, two instances | middle |
| 37 | [redis-pub-sub](37-redis-pub-sub) | live feed and note presence across instances | middle |
| 38 | [prometheus](38-prometheus) | metrics collection and alerts | middle |
| 39 | [grafana](39-grafana) | dashboards | middle |
| 40 | [grafana-loki](40-grafana-loki) | logs collected in Grafana Loki | middle |
| 41 | [elasticsearch](41-elasticsearch) | full-text search in a separate read model | middle |
| 42 | [spring-batch](42-spring-batch) | rebuild of the search index by a batch job | middle |
| 43 | [spring-authorization-server](43-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 44 | [email-verification](44-email-verification) | email confirmation in `auth-server` | middle |
| 45 | [phone-verification](45-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 46 | [multi-factor-authentication](46-multi-factor-authentication) | second factor with Spring Security | middle |
| 47 | [keycloak](47-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 48 | [google-docs-export](48-google-docs-export) | export of a note to Google Docs | middle |
| 49 | [spring-cloud-gateway](49-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 50 | [token-relay](50-token-relay) | browser sign-in at the gateway, token relay | senior |
| 51 | [react](51-react) | single-page application behind the gateway | senior |
| 52 | [collaborative-editing](52-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 53 | [offline-editing](53-offline-editing) | notes read, created and edited without a connection | senior |
| 54 | [web-push](54-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 55 | [react-native](55-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 56 | [mobile-push-notifications](56-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 57 | [rabbitmq](57-rabbitmq) | notifications as the first separate service | senior |
| 58 | [apache-kafka](58-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 59 | [micrometer-tracing](59-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 60 | [grafana-tempo](60-grafana-tempo) | traces stored and shown in Grafana | senior |
| 61 | [spring-cloud-openfeign](61-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 62 | [http-service-clients](62-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 63 | [spring-cloud-contract](63-spring-cloud-contract) | consumer-driven contract tests | senior |
| 64 | [saga](64-saga) | sagas over broker events with compensation | senior |
| 65 | [spring-cloud-config](65-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 66 | [eureka](66-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 67 | [spring-framework-resilience-features](67-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 68 | [resilience4j](68-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 69 | [gateway-rate-limiting](69-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 70 | [graphql](70-graphql) | combined reads across services next to the unchanged REST API | senior |
| 71 | [grpc](71-grpc) | hot internal call over gRPC | senior |
| 72 | [kubernetes](72-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 73 | [kubernetes-service-discovery-and-configuration](73-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 74 | [horizontal-pod-autoscaling](74-horizontal-pod-autoscaling) | services scale with load | senior |
| 75 | [graalvm](75-graalvm) | native images with Spring AOT | senior |
| 76 | [domain-driven-design](76-domain-driven-design) | aggregates, value objects, domain events | architect |
| 77 | [hexagonal-architecture](77-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 78 | [mongodb](78-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 79 | [command-query-responsibility-segregation](79-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 80 | [event-sourcing](80-event-sourcing) | notes stored as a sequence of events | architect |
| 81 | [spring-ai](81-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 82 | [spring-webflux](82-spring-webflux) | second web stack, choice by measurement | architect |

Compose HTML with Spring MVC in place of the templates of Thymeleaf, and server-side rendering of single-page applications in React, Vue and similar frameworks, are planned but not yet placed in the sequence, and so are jMolecules, which names the concepts of the architecture in the code, and ArchUnit, which checks its rules in tests.

The black-box [acceptance tests](acceptance-tests) run against every stage from 21. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
