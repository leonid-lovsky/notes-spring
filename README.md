# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect.

The REST API appears in 15 and is fixed by the acceptance tests in 17; from then on it grows only by addition, and only the authentication method changes once, in 39. From 28 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes owned by users in the browser, the user model with its invariants and sign-in through a form: Gradle, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA on Hibernate, PostgreSQL or MySQL selected by profile, its server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`, `@Transactional`; tests against every DBMS with Testcontainers | junior |
| 02 | [jakarta-validation](02-jakarta-validation) | form validation | junior |
| 03 | [markdown](03-markdown) | notes in Markdown | junior |
| 04 | [pagination](04-pagination) | paginated and sorted list of notes | junior |
| 05 | [command-query-separation](05-command-query-separation) | commands and queries separated in the services | junior |
| 06 | [spring-security](06-spring-security) | form login, session, users in the database with one role | junior |
| 07 | [user-registration](07-user-registration) | sign-up | junior |
| 08 | [flyway](08-flyway) | versioned schema migrations for every DBMS | junior |
| 09 | [method-security](09-method-security) | note sharing with roles | junior |
| 10 | [optimistic-locking](10-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 11 | [in-app-notifications](11-in-app-notifications) | notifications on the pages of the application from Spring application events | junior |
| 12 | [server-sent-events](12-server-sent-events) | live notification feed | junior |
| 13 | [websocket](13-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 14 | [email-notifications](14-email-notifications) | notifications by email | junior |
| 15 | [rest-api](15-rest-api) | JSON REST API with HTTP Basic next to the pages | junior |
| 16 | [problem-details](16-problem-details) | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 17 | [rest-assured](17-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 18 | [spring-rest-docs](18-spring-rest-docs) | API documentation from tests | junior |
| 19 | [openapi](19-openapi) | springdoc-openapi, Swagger UI | junior |
| 20 | [spring-boot-actuator](20-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 21 | [structured-logging](21-structured-logging) | structured JSON logs | junior |
| 22 | [docker](22-docker) | container image with `bootBuildImage` | junior |
| 23 | [docker-compose](23-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 24 | [twelve-factor-app](24-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 25 | [nginx](25-nginx) | TLS reverse proxy in front of the application | junior |
| 26 | [github-actions](26-github-actions) | build and test pipeline | junior |
| 27 | [jenkins](27-jenkins) | second equal pipeline, Configuration as Code | junior |
| 28 | [amazon-web-services](28-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 29 | [spring-cache-abstraction](29-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 30 | [redis-cache](30-redis-cache) | the same cache in Redis | middle |
| 31 | [spring-session](31-spring-session) | session in Redis, two instances | middle |
| 32 | [redis-pub-sub](32-redis-pub-sub) | live feed and note presence across instances | middle |
| 33 | [prometheus](33-prometheus) | metrics collection and alerts | middle |
| 34 | [grafana](34-grafana) | dashboards | middle |
| 35 | [grafana-loki](35-grafana-loki) | logs collected in Grafana Loki | middle |
| 36 | [spring-modulith](36-spring-modulith) | module boundaries, event publication registry | middle |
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
| 49 | [progressive-web-app](49-progressive-web-app) | installable application that works offline | senior |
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
| 73 | [hexagonal-architecture](73-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 74 | [mongodb](74-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 75 | [command-query-responsibility-segregation](75-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 76 | [event-sourcing](76-event-sourcing) | notes stored as a sequence of events | architect |
| 77 | [spring-ai](77-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 78 | [spring-webflux](78-spring-webflux) | second web stack, choice by measurement | architect |

The black-box [acceptance tests](acceptance-tests) run against every stage from 17. Architecture decisions are recorded in [docs/adr](docs/adr); the previous attempt of the project is kept under the tag `legacy-2026-11`.
