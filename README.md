# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect.

The REST API appears in 17 and is fixed by the acceptance tests in 19; from then on it grows only by addition, and only the authentication method changes once, in 41. This part of the plan is to be revised, because the password of a user never passes through an API ([docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md)). From 30 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

The code follows the principles of object-oriented programming, SOLID, KISS and DRY, the security follows OWASP ASVS 5.0.0, and the way the system is built and run reaches The Twelve-Factor App in 26.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes and accounts in the browser, each managed only by its owner, the user model with its rules, sign-up and sign-in through a form, form validation, pages in English and Russian: Gradle, Spring MVC, Thymeleaf, Jakarta Validation, Spring Security, Spring Data JPA on Hibernate, PostgreSQL or MySQL selected by profile, its server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`, `@Transactional`; tests against every DBMS with Testcontainers | junior |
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
| 17 | [rest-api](17-rest-api) | JSON REST API next to the pages; HTTP Basic is to be replaced by tokens | junior |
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
| 28 | [github-actions](28-github-actions) | build and test pipeline | junior |
| 29 | [jenkins](29-jenkins) | second equal pipeline, Configuration as Code | junior |
| 30 | [amazon-web-services](30-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 31 | [spring-cache-abstraction](31-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 32 | [redis-cache](32-redis-cache) | the same cache in Redis | middle |
| 33 | [spring-session](33-spring-session) | session in Redis, two instances | middle |
| 34 | [redis-pub-sub](34-redis-pub-sub) | live feed and note presence across instances | middle |
| 35 | [prometheus](35-prometheus) | metrics collection and alerts | middle |
| 36 | [grafana](36-grafana) | dashboards | middle |
| 37 | [grafana-loki](37-grafana-loki) | logs collected in Grafana Loki | middle |
| 38 | [spring-modulith](38-spring-modulith) | module boundaries, event publication registry | middle |
| 39 | [elasticsearch](39-elasticsearch) | full-text search in a separate read model | middle |
| 40 | [spring-batch](40-spring-batch) | rebuild of the search index by a batch job | middle |
| 41 | [spring-authorization-server](41-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 42 | [email-verification](42-email-verification) | email confirmation in `auth-server` | middle |
| 43 | [phone-verification](43-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 44 | [multi-factor-authentication](44-multi-factor-authentication) | second factor with Spring Security | middle |
| 45 | [keycloak](45-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 46 | [google-docs-export](46-google-docs-export) | export of a note to Google Docs | middle |
| 47 | [spring-cloud-gateway](47-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 48 | [token-relay](48-token-relay) | browser sign-in at the gateway, token relay | senior |
| 49 | [react](49-react) | single-page application behind the gateway | senior |
| 50 | [collaborative-editing](50-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 51 | [progressive-web-app](51-progressive-web-app) | installable application that works offline | senior |
| 52 | [web-push](52-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 53 | [react-native](53-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 54 | [mobile-push-notifications](54-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 55 | [rabbitmq](55-rabbitmq) | notifications as the first separate service | senior |
| 56 | [apache-kafka](56-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 57 | [micrometer-tracing](57-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 58 | [grafana-tempo](58-grafana-tempo) | traces stored and shown in Grafana | senior |
| 59 | [spring-cloud-openfeign](59-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 60 | [http-service-clients](60-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 61 | [spring-cloud-contract](61-spring-cloud-contract) | consumer-driven contract tests | senior |
| 62 | [saga](62-saga) | sagas over broker events with compensation | senior |
| 63 | [spring-cloud-config](63-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 64 | [eureka](64-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 65 | [spring-framework-resilience-features](65-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 66 | [resilience4j](66-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 67 | [gateway-rate-limiting](67-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 68 | [graphql](68-graphql) | combined reads across services next to the unchanged REST API | senior |
| 69 | [grpc](69-grpc) | hot internal call over gRPC | senior |
| 70 | [kubernetes](70-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 71 | [kubernetes-service-discovery-and-configuration](71-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 72 | [horizontal-pod-autoscaling](72-horizontal-pod-autoscaling) | services scale with load | senior |
| 73 | [graalvm](73-graalvm) | native images with Spring AOT | senior |
| 74 | [domain-driven-design](74-domain-driven-design) | aggregates, value objects, domain events | architect |
| 75 | [hexagonal-architecture](75-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 76 | [mongodb](76-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 77 | [command-query-responsibility-segregation](77-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 78 | [event-sourcing](78-event-sourcing) | notes stored as a sequence of events | architect |
| 79 | [spring-ai](79-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 80 | [spring-webflux](80-spring-webflux) | second web stack, choice by measurement | architect |

Server-side rendering of single-page applications in React, Vue and similar frameworks is planned but not yet placed in the sequence.

The black-box [acceptance tests](acceptance-tests) run against every stage from 19. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
