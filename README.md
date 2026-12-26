# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect. The technologies follow the path of large systems such as Facebook: each one appears when the previous solution is no longer enough, as [ADR 0001](docs/adr/0001-evolution-in-stages.md) describes.

The REST API belongs to 01 as well, which the table below does not show yet, next to JPA, JDBC and MongoDB: what remains of 17, 76 and 77 is an open question of ADR 0001. The REST API is fixed by the acceptance tests in 19; from then on it grows only by addition, and only the authentication method changes once, in 42. Until then the API uses HTTP Basic, a temporary exception from the rule that the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 31 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 26.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes and accounts in the browser, each managed only by its owner, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Jakarta Validation, Spring Security, a storage port with Spring Data JPA on Hibernate, Spring Data JDBC and Spring Data MongoDB, each in a Gradle module, on PostgreSQL, MySQL or MongoDB, with a starting point for each technology of storage and the DBMS chosen at the start, MySQL by default, the server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`; tests with every storage with Testcontainers | junior |
| 02 | [markdown](02-markdown) | notes in Markdown | junior |
| 03 | [pagination](03-pagination) | paginated and sorted list of notes | junior |
| 04 | [command-query-separation](04-command-query-separation) | commands and queries separated in the services | junior |
| 05 | [flyway](05-flyway) | versioned schema migrations for every DBMS | junior |
| 06 | [method-security](06-method-security) | note sharing with roles | junior |
| 07 | [access-delegation](07-access-delegation) | the owner lets a user give others reading, or reading and editing | junior |
| 08 | [link-sharing](08-link-sharing) | reading of a note by a link, without sign-in | junior |
| 09 | [optimistic-locking](09-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 10 | [note-history](10-note-history) | versions of a note, which can be viewed and restored | junior |
| 11 | [link-editing](11-link-editing) | a link that also allows editing, if the owner chooses so | junior |
| 12 | [in-app-notifications](12-in-app-notifications) | notifications on the pages of the application from Spring application events | junior |
| 13 | [ownership-transfer](13-ownership-transfer) | the owner hands a note over to another user | junior |
| 14 | [server-sent-events](14-server-sent-events) | live notification feed | junior |
| 15 | [websocket](15-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 16 | [email-notifications](16-email-notifications) | notifications by email | junior |
| 17 | [rest-api](17-rest-api) | JSON REST API next to the pages; HTTP Basic for now | junior |
| 18 | [problem-details](18-problem-details) | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 19 | [rest-assured](19-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 20 | [spring-rest-docs](20-spring-rest-docs) | API documentation from tests | junior |
| 21 | [openapi](21-openapi) | springdoc-openapi, Swagger UI | junior |
| 22 | [spring-boot-actuator](22-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 23 | [structured-logging](23-structured-logging) | structured JSON logs | junior |
| 24 | [docker](24-docker) | container image with `bootBuildImage` | junior |
| 25 | [docker-compose](25-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 26 | [twelve-factor-app](26-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 27 | [nginx](27-nginx) | TLS reverse proxy in front of the application | junior |
| 28 | [progressive-web-app](28-progressive-web-app) | installable application with a page of its own for a missing connection | junior |
| 29 | [github-actions](29-github-actions) | build and test pipeline | junior |
| 30 | [jenkins](30-jenkins) | second equal pipeline, Configuration as Code | junior |
| 31 | [amazon-web-services](31-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 32 | [spring-cache-abstraction](32-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 33 | [redis-cache](33-redis-cache) | the same cache in Redis | middle |
| 34 | [spring-session](34-spring-session) | session in Redis, two instances | middle |
| 35 | [redis-pub-sub](35-redis-pub-sub) | live feed and note presence across instances | middle |
| 36 | [prometheus](36-prometheus) | metrics collection and alerts | middle |
| 37 | [grafana](37-grafana) | dashboards | middle |
| 38 | [grafana-loki](38-grafana-loki) | logs collected in Grafana Loki | middle |
| 39 | [spring-modulith](39-spring-modulith) | module boundaries, event publication registry | middle |
| 40 | [elasticsearch](40-elasticsearch) | full-text search in a separate read model | middle |
| 41 | [spring-batch](41-spring-batch) | rebuild of the search index by a batch job | middle |
| 42 | [spring-authorization-server](42-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 43 | [email-verification](43-email-verification) | email confirmation in `auth-server` | middle |
| 44 | [phone-verification](44-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 45 | [multi-factor-authentication](45-multi-factor-authentication) | second factor with Spring Security | middle |
| 46 | [keycloak](46-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 47 | [google-docs-export](47-google-docs-export) | export of a note to Google Docs | middle |
| 48 | [spring-cloud-gateway](48-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 49 | [token-relay](49-token-relay) | browser sign-in at the gateway, token relay | senior |
| 50 | [react](50-react) | single-page application behind the gateway | senior |
| 51 | [collaborative-editing](51-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 52 | [offline-editing](52-offline-editing) | notes read, created and edited without a connection | senior |
| 53 | [web-push](53-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 54 | [react-native](54-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 55 | [mobile-push-notifications](55-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 56 | [rabbitmq](56-rabbitmq) | notifications as the first separate service | senior |
| 57 | [apache-kafka](57-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 58 | [micrometer-tracing](58-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 59 | [grafana-tempo](59-grafana-tempo) | traces stored and shown in Grafana | senior |
| 60 | [spring-cloud-openfeign](60-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 61 | [http-service-clients](61-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 62 | [spring-cloud-contract](62-spring-cloud-contract) | consumer-driven contract tests | senior |
| 63 | [saga](63-saga) | sagas over broker events with compensation | senior |
| 64 | [spring-cloud-config](64-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 65 | [eureka](65-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 66 | [spring-framework-resilience-features](66-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 67 | [resilience4j](67-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 68 | [gateway-rate-limiting](68-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 69 | [graphql](69-graphql) | combined reads across services next to the unchanged REST API | senior |
| 70 | [grpc](70-grpc) | hot internal call over gRPC | senior |
| 71 | [kubernetes](71-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 72 | [kubernetes-service-discovery-and-configuration](72-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 73 | [horizontal-pod-autoscaling](73-horizontal-pod-autoscaling) | services scale with load | senior |
| 74 | [graalvm](74-graalvm) | native images with Spring AOT | senior |
| 75 | [domain-driven-design](75-domain-driven-design) | aggregates, value objects, domain events | architect |
| 76 | [hexagonal-architecture](76-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 77 | [mongodb](77-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 78 | [command-query-responsibility-segregation](78-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 79 | [event-sourcing](79-event-sourcing) | notes stored as a sequence of events | architect |
| 80 | [spring-ai](80-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 81 | [spring-webflux](81-spring-webflux) | second web stack, choice by measurement | architect |

Compose HTML with Spring MVC in place of the templates of Thymeleaf, and server-side rendering of single-page applications in React, Vue and similar frameworks, are planned but not yet placed in the sequence, and so are jMolecules, which names the concepts of the architecture in the code, and ArchUnit, which checks its rules in tests.

The black-box [acceptance tests](acceptance-tests) run against every stage from 19. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
