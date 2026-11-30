# notes-spring

One application — notes in Markdown with users, sharing, collaborative editing, notifications and search — evolves from a classic monolith into a distributed, configurable, resilient system. Each stage is a finished, tested application in its own directory that adds one step to the previous stage, so the sequence shows the development of the application, the mastering of Spring technologies and the path from junior to architect.

The REST API appears in 13 and is fixed by the acceptance tests in 15; from then on it grows only by addition, and only the authentication method changes once, in 37. From 26 every stage is ready to be deployed on Amazon Web Services, with the deployment switched off until it is needed.

Status: the plan is complete; work on 01 is in progress.

| # | Project | Change | Level |
|---|---|---|---|
| 01 | [monolith](01-monolith) | notes owned by users in the browser, the user model with its invariants, sign-up and sign-in through a form: Gradle, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA on Hibernate, PostgreSQL or MySQL selected by profile, its server in a Docker container, the schema from `schema-postgresql.sql` or `schema-mysql.sql`, `@Transactional`; tests against every DBMS with Testcontainers | junior |
| 02 | [jakarta-validation](02-jakarta-validation) | form validation | junior |
| 03 | [markdown](03-markdown) | notes in Markdown | junior |
| 04 | [pagination](04-pagination) | paginated and sorted list of notes | junior |
| 05 | [command-query-separation](05-command-query-separation) | commands and queries separated in the services | junior |
| 06 | [flyway](06-flyway) | versioned schema migrations for every DBMS | junior |
| 07 | [method-security](07-method-security) | note sharing with roles | junior |
| 08 | [optimistic-locking](08-optimistic-locking) | a save over a newer change of a note is refused | junior |
| 09 | [in-app-notifications](09-in-app-notifications) | notifications on the pages of the application from Spring application events | junior |
| 10 | [server-sent-events](10-server-sent-events) | live notification feed | junior |
| 11 | [websocket](11-websocket) | who has a note open and who edits it, saved changes at once on every open page | junior |
| 12 | [email-notifications](12-email-notifications) | notifications by email | junior |
| 13 | [rest-api](13-rest-api) | JSON REST API with HTTP Basic next to the pages | junior |
| 14 | [problem-details](14-problem-details) | errors of the API as `ProblemDetail` (RFC 9457) | junior |
| 15 | [rest-assured](15-rest-assured) | black-box acceptance tests; the contract of the API is fixed | junior |
| 16 | [spring-rest-docs](16-spring-rest-docs) | API documentation from tests | junior |
| 17 | [openapi](17-openapi) | springdoc-openapi, Swagger UI | junior |
| 18 | [spring-boot-actuator](18-spring-boot-actuator) | health, info and metrics endpoints | junior |
| 19 | [structured-logging](19-structured-logging) | structured JSON logs | junior |
| 20 | [docker](20-docker) | container image with `bootBuildImage` | junior |
| 21 | [docker-compose](21-docker-compose) | one Compose file: the DBMS servers for `bootRun`, the whole stage for `docker compose up` | junior |
| 22 | [twelve-factor-app](22-twelve-factor-app) | configuration from the environment, stateless processes, one image for every environment | junior |
| 23 | [nginx](23-nginx) | TLS reverse proxy in front of the application | junior |
| 24 | [github-actions](24-github-actions) | build and test pipeline | junior |
| 25 | [jenkins](25-jenkins) | second equal pipeline, Configuration as Code | junior |
| 26 | [amazon-web-services](26-amazon-web-services) | deployment step to Amazon Web Services (OIDC, ECR, EC2), switched off | junior |
| 27 | [spring-cache-abstraction](27-spring-cache-abstraction) | cache of frequent reads in memory | middle |
| 28 | [redis-cache](28-redis-cache) | the same cache in Redis | middle |
| 29 | [spring-session](29-spring-session) | session in Redis, two instances | middle |
| 30 | [redis-pub-sub](30-redis-pub-sub) | live feed and note presence across instances | middle |
| 31 | [prometheus](31-prometheus) | metrics collection and alerts | middle |
| 32 | [grafana](32-grafana) | dashboards | middle |
| 33 | [grafana-loki](33-grafana-loki) | logs collected in Grafana Loki | middle |
| 34 | [spring-modulith](34-spring-modulith) | module boundaries, event publication registry | middle |
| 35 | [elasticsearch](35-elasticsearch) | full-text search in a separate read model | middle |
| 36 | [spring-batch](36-spring-batch) | rebuild of the search index by a batch job | middle |
| 37 | [spring-authorization-server](37-spring-authorization-server) | OAuth2 instead of passwords: `auth-server`, Resource Server and Client | middle |
| 38 | [email-verification](38-email-verification) | email confirmation in `auth-server` | middle |
| 39 | [phone-verification](39-phone-verification) | phone confirmation in `auth-server` through Amazon SNS | middle |
| 40 | [multi-factor-authentication](40-multi-factor-authentication) | second factor with Spring Security | middle |
| 41 | [keycloak](41-keycloak) | Keycloak instead of `auth-server`, realm as code | middle |
| 42 | [google-docs-export](42-google-docs-export) | export of a note to Google Docs | middle |
| 43 | [spring-cloud-gateway](43-spring-cloud-gateway) | single entry point that hides how the system is split | senior |
| 44 | [token-relay](44-token-relay) | browser sign-in at the gateway, token relay | senior |
| 45 | [react](45-react) | single-page application behind the gateway | senior |
| 46 | [collaborative-editing](46-collaborative-editing) | several editors type in one note at the same time, merged by a CRDT | senior |
| 47 | [progressive-web-app](47-progressive-web-app) | installable application that works offline | senior |
| 48 | [web-push](48-web-push) | desktop notifications by Web Push, also with the application closed | senior |
| 49 | [react-native](49-react-native) | mobile client, public OAuth2 client with PKCE | senior |
| 50 | [mobile-push-notifications](50-mobile-push-notifications) | push notifications to the mobile client through Amazon SNS | senior |
| 51 | [rabbitmq](51-rabbitmq) | notifications as the first separate service | senior |
| 52 | [apache-kafka](52-apache-kafka) | Apache Kafka as the alternative broker selected by configuration | senior |
| 53 | [micrometer-tracing](53-micrometer-tracing) | trace context across processes, trace identifiers in the logs | senior |
| 54 | [grafana-tempo](54-grafana-tempo) | traces stored and shown in Grafana | senior |
| 55 | [spring-cloud-openfeign](55-spring-cloud-openfeign) | every module a service, calls through OpenFeign as an intermediate step | senior |
| 56 | [http-service-clients](56-http-service-clients) | Spring HTTP service clients instead of OpenFeign | senior |
| 57 | [spring-cloud-contract](57-spring-cloud-contract) | consumer-driven contract tests | senior |
| 58 | [saga](58-saga) | sagas over broker events with compensation | senior |
| 59 | [spring-cloud-config](59-spring-cloud-config) | central configuration and encrypted secrets | senior |
| 60 | [eureka](60-eureka) | service discovery, Spring Cloud LoadBalancer | senior |
| 61 | [spring-framework-resilience-features](61-spring-framework-resilience-features) | timeouts and retries with Spring Framework | senior |
| 62 | [resilience4j](62-resilience4j) | circuit breakers and bulkheads through Spring Cloud Circuit Breaker | senior |
| 63 | [gateway-rate-limiting](63-gateway-rate-limiting) | request rate limiter of the gateway | senior |
| 64 | [graphql](64-graphql) | combined reads across services next to the unchanged REST API | senior |
| 65 | [grpc](65-grpc) | hot internal call over gRPC | senior |
| 66 | [kubernetes](66-kubernetes) | the same services on k3s (local, ready for EC2), manifests, probes | senior |
| 67 | [kubernetes-service-discovery-and-configuration](67-kubernetes-service-discovery-and-configuration) | Kubernetes Services, ConfigMaps and Secrets instead of Eureka and Spring Cloud Config | senior |
| 68 | [horizontal-pod-autoscaling](68-horizontal-pod-autoscaling) | services scale with load | senior |
| 69 | [graalvm](69-graalvm) | native images with Spring AOT | senior |
| 70 | [domain-driven-design](70-domain-driven-design) | aggregates, value objects, domain events | architect |
| 71 | [hexagonal-architecture](71-hexagonal-architecture) | storage port and contract test; PostgreSQL and MySQL | architect |
| 72 | [mongodb](72-mongodb) | second storage adapter on Spring Data MongoDB | architect |
| 73 | [command-query-responsibility-segregation](73-command-query-responsibility-segregation) | separate read and write models of the notes service | architect |
| 74 | [event-sourcing](74-event-sourcing) | notes stored as a sequence of events | architect |
| 75 | [spring-ai](75-spring-ai) | semantic search with Spring AI, Ollama, Elasticsearch vector store | architect |
| 76 | [spring-webflux](76-spring-webflux) | second web stack, choice by measurement | architect |

The black-box [acceptance tests](acceptance-tests) run against every stage from 15. Architecture decisions are recorded in [docs/adr](docs/adr), and reference notes on the technologies are in [docs/notes](docs/notes); the previous attempt of the project is kept under the tag `legacy-2026-11`.
