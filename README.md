# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect.

The REST API appears in 12 and is fixed by the acceptance tests in 14; from then on it grows only by addition, and only the authentication method changes once, in 36. This part of the plan is to be revised, because the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 25 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 21.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes owned by users in the browser, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Jakarta Validation, Spring Security, Spring Data JPA on Hibernate, PostgreSQL or MySQL selected by profile, its server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`, `@Transactional`; tests against every DBMS with Testcontainers | junior |
| 02 | [markdown](02-markdown) | notes in Markdown | junior |
| 03 | [pagination](03-pagination) | paginated and sorted list of notes | junior |
| 04 | [command-query-separation](04-command-query-separation) | commands and queries separated in the services | junior |
| 05 | [flyway](05-flyway) | versioned schema migrations for every DBMS | junior |
| 06 | [method-security](06-method-security) | note sharing with roles | junior |
| 07 | [optimistic-locking](07-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 08 | [in-app-notifications](08-in-app-notifications) | notifications on the pages of the application from Spring application events | junior |
| 09 | [server-sent-events](09-server-sent-events) | live notification feed | junior |
| 10 | [websocket](10-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 11 | [email-notifications](11-email-notifications) | notifications by email | junior |
| 12 | [rest-api](12-rest-api) | JSON REST API next to the pages; HTTP Basic is to be replaced by tokens | junior |
| 13 | [problem-details](13-problem-details) | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 14 | [rest-assured](14-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 15 | [spring-rest-docs](15-spring-rest-docs) | API documentation from tests | junior |
| 16 | [openapi](16-openapi) | springdoc-openapi, Swagger UI | junior |
| 17 | [spring-boot-actuator](17-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 18 | [structured-logging](18-structured-logging) | structured JSON logs | junior |
| 19 | [docker](19-docker) | container image with `bootBuildImage` | junior |
| 20 | [docker-compose](20-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 21 | [twelve-factor-app](21-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 22 | [nginx](22-nginx) | TLS reverse proxy in front of the application | junior |
| 23 | [github-actions](23-github-actions) | build and test pipeline | junior |
| 24 | [jenkins](24-jenkins) | second equal pipeline, Configuration as Code | junior |
| 25 | [amazon-web-services](25-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 26 | [spring-cache-abstraction](26-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 27 | [redis-cache](27-redis-cache) | the same cache in Redis | middle |
| 28 | [spring-session](28-spring-session) | session in Redis, two instances | middle |
| 29 | [redis-pub-sub](29-redis-pub-sub) | live feed and note presence across instances | middle |
| 30 | [prometheus](30-prometheus) | metrics collection and alerts | middle |
| 31 | [grafana](31-grafana) | dashboards | middle |
| 32 | [grafana-loki](32-grafana-loki) | logs collected in Grafana Loki | middle |
| 33 | [spring-modulith](33-spring-modulith) | module boundaries, event publication registry | middle |
| 34 | [elasticsearch](34-elasticsearch) | full-text search in a separate read model | middle |
| 35 | [spring-batch](35-spring-batch) | rebuild of the search index by a batch job | middle |
| 36 | [spring-authorization-server](36-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 37 | [email-verification](37-email-verification) | email confirmation in `auth-server` | middle |
| 38 | [phone-verification](38-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 39 | [multi-factor-authentication](39-multi-factor-authentication) | second factor with Spring Security | middle |
| 40 | [keycloak](40-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 41 | [google-docs-export](41-google-docs-export) | export of a note to Google Docs | middle |
| 42 | [spring-cloud-gateway](42-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 43 | [token-relay](43-token-relay) | browser sign-in at the gateway, token relay | senior |
| 44 | [react](44-react) | single-page application behind the gateway | senior |
| 45 | [collaborative-editing](45-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 46 | [progressive-web-app](46-progressive-web-app) | installable application that works offline | senior |
| 47 | [web-push](47-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 48 | [react-native](48-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 49 | [mobile-push-notifications](49-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 50 | [rabbitmq](50-rabbitmq) | notifications as the first separate service | senior |
| 51 | [apache-kafka](51-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 52 | [micrometer-tracing](52-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 53 | [grafana-tempo](53-grafana-tempo) | traces stored and shown in Grafana | senior |
| 54 | [spring-cloud-openfeign](54-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 55 | [http-service-clients](55-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 56 | [spring-cloud-contract](56-spring-cloud-contract) | consumer-driven contract tests | senior |
| 57 | [saga](57-saga) | sagas over broker events with compensation | senior |
| 58 | [spring-cloud-config](58-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 59 | [eureka](59-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 60 | [spring-framework-resilience-features](60-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 61 | [resilience4j](61-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 62 | [gateway-rate-limiting](62-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 63 | [graphql](63-graphql) | combined reads across services next to the unchanged REST API | senior |
| 64 | [grpc](64-grpc) | hot internal call over gRPC | senior |
| 65 | [kubernetes](65-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 66 | [kubernetes-service-discovery-and-configuration](66-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 67 | [horizontal-pod-autoscaling](67-horizontal-pod-autoscaling) | services scale with load | senior |
| 68 | [graalvm](68-graalvm) | native images with Spring AOT | senior |
| 69 | [domain-driven-design](69-domain-driven-design) | aggregates, value objects, domain events | architect |
| 70 | [hexagonal-architecture](70-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 71 | [mongodb](71-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 72 | [command-query-responsibility-segregation](72-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 73 | [event-sourcing](73-event-sourcing) | notes stored as a sequence of events | architect |
| 74 | [spring-ai](74-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 75 | [spring-webflux](75-spring-webflux) | second web stack, choice by measurement | architect |

Server-side rendering of single-page applications in React, Vue and similar frameworks is planned but not yet placed in the sequence.

The black-box [acceptance tests](acceptance-tests) run against every stage from 14. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
