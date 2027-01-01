# The tests of Spring: the whole table

This note lists the kinds of tests that Spring offers and says for each of them where the project uses it, or why it does not. The author asked for it on 1 January 2027: the project uses as many kinds as it can, and a kind that is missing has its reason here. The table is kept up to date with every change of a test or of an adapter.

The lists were taken on that day from the documentation and the sources of the projects: [the slices of Spring Boot 4.2.0](https://docs.spring.io/spring-boot/appendix/test-auto-configuration/slices.html) and its `@AutoConfigure…` annotations, [the annotations of Spring Framework](https://docs.spring.io/spring-framework/reference/testing/annotations.html), and the test modules of Spring Security, Spring Modulith, Spring REST Docs, Spring Batch, Spring for Apache Kafka, Spring AMQP and Spring for GraphQL. The sources of Spring Cloud Contract could not be read, and the other projects of Spring, such as Spring Integration, were not looked through; their rows are written when their stage begins. The annotations for JUnit 4, such as `@Timed` and `@Repeat`, are left out, because the project uses JUnit 6.

A kind that serves a technology the project does not have yet names the stage that brings it. "Not planned" means that no stage has the technology.

## Adapters and their tests

Every combination of a storage and a DBMS that exists is tested through the whole application.

| Test | JPA, MySQL | JPA, PostgreSQL | JDBC, MySQL | JDBC, PostgreSQL | MongoDB |
|---|---|---|---|---|---|
| pages in a browser: `PageTests` | yes | yes | yes | yes | yes |
| API with `RestTestClient`: `APITests` | yes | yes | yes | yes | yes |
| API with REST Assured: `ContractTests` | yes | yes | yes | yes | yes |
| pages and API together: `AcrossInterfacesTests` | yes | yes | yes | yes | yes |
| storages through the services: `UserStorageTests`, `NoteStorageTests` | yes | yes | yes | yes | yes |
| slice of Spring Data, without services | yes | no, 1 | no, 1 | yes | yes |
| schema by itself: `UserSchemaTests`, `NoteSchemaTests` | yes, 2 | yes, 2 | yes, 2 | yes, 2 | no, 3 |
| one function by itself: `UserFunctionTests`, `NoteFunctionTests` | no, 4 | yes | no, 4 | no, 4 | no, 4 |
| mock environment, form sign-in and sign-out | no, 5 | no, 5 | no, 5 | no, 5 | yes |
| started by `main` | no, 5 | no, 5 | no, 5 | no, 5 | yes |
| boundaries and rules: `ModularityTests`, `ArchitectureTests` | once for JPA | – | once for JDBC | – | yes |

1. The slice shows that a storage works without the rest of the application, and one DBMS is enough for that; the other one is reached by `NoteStorageTests` and `UserStorageTests`.
2. The schema does not know which technology reads it, so it is tested once for each DBMS, in `user/database` and `note/database`.
3. MongoDB has no schema; the unique index on the username is checked by `UserStorageTests`.
4. The boundary of a function is the same with every storage.
5. What is tested there does not depend on the storage, and `PageTests` signs in with every one.

The adapters without a database:

| Adapter | Tests |
|---|---|
| `user/web/thymeleaf`, `note/web/thymeleaf`, `core/web/thymeleaf` | `@WebMvcTest` for each controller, a plain test for each `Validator`, the texts of both languages, `SignUpPageTests` in a browser without a server |
| `user/web/rest`, `note/web/rest` | `@WebMvcTest` for each controller, `NoteJSONTests` for the JSON |
| `core/web/rest` | `ProblemDetailAuthenticationEntryPointTests` with mock objects |
| `user/security/spring` | `StorageUserDetailsServiceTests` |
| `user/service/spring`, `note/service/spring` | `SpringDeleteUserServiceTests`, `SpringUpdateNoteServiceTests`; the other services through the storages |
| `note/listener/spring` | `NoteFunctionTests`, which publishes the event |
| `core/storage/jdbc` | `MySQLJDBCConfigurationTests` |

## Slices of Spring Boot

| Slice | State |
|---|---|
| `@SpringBootTest` | yes: with a real port in the starting points, with a mock environment in `MongoDBMockEnvironmentTests` |
| `@WebMvcTest` | yes: every controller |
| `@JsonTest` | yes: `NoteJSONTests` |
| `@DataJpaTest` | yes: `JPAUserStorageTests`, `JPANoteStorageTests` |
| `@DataJdbcTest` | yes: `JDBCUserStorageTests`, `JDBCNoteStorageTests` |
| `@DataMongoTest` | yes: `MongoDBUserStorageTests`, `MongoDBNoteStorageTests` |
| `@JdbcTest` | yes: `UserSchemaTests`, `NoteSchemaTests` |
| `@RestClientTest` | no: the application calls no other service; 44 or 58 |
| `@DataRedisTest` | no: Redis comes in 31 |
| `@DataElasticsearchTest` | no: Elasticsearch comes in 37 |
| `@GraphQlTest` | no: GraphQL comes in 66 |
| `@WebFluxTest`, `@WebClientTest`, `@DataR2dbcTest` | no: the reactive stack comes in 76 |
| `@JooqTest`, `@DataCassandraTest`, `@DataCouchbaseTest`, `@DataLdapTest`, `@DataNeo4jTest` | no: the technology is not planned |
| `@WebServiceClientTest`, `@WebServiceServerTest` | no: SOAP is not planned |

## Ways to start the application in a test

| Way | State |
|---|---|
| `webEnvironment = RANDOM_PORT` | yes: the starting points |
| `webEnvironment = MOCK` | yes: `MongoDBMockEnvironmentTests` |
| `webEnvironment = DEFINED_PORT` | no: a fixed port may be taken, and the tests run side by side |
| `webEnvironment = NONE` | no: the application always has its pages; a part without the web is started by a slice |
| `useMainMethod` | yes: `MongoDBMainMethodTests` |
| `args`, `properties` | no: the application has no arguments, and a test that changes a setting does not test what runs |
| `ApplicationContextRunner` | yes: `MySQLJDBCConfigurationTests` |
| `@SpringJUnitConfig` | yes: `SpringUpdateNoteServiceTests`, `SpringDeleteUserServiceTests`, `StorageUserDetailsServiceTests` |
| `@SpringJUnitWebConfig`, which includes `@WebAppConfiguration` | yes: `WebConfigurationTests` |
| `@ApplicationModuleTest` of Spring Modulith | yes: `NoteFunctionTests`, `UserFunctionTests` |
| without Spring | yes: the values and the entities of `user/domain` and `note/domain`, the validators |

## Clients of the web

| Client | State |
|---|---|
| `MockMvc` with Hamcrest, `@AutoConfigureMockMvc` | yes: the controllers, `MongoDBMockEnvironmentTests` |
| `MockMvcTester` with AssertJ | yes: `WelcomeControllerStandaloneTests`, `MongoDBMockEnvironmentTests` |
| `MockMvc` for one controller, without a context | yes: `WelcomeControllerStandaloneTests` |
| `MockMvc` over a context built by the test | yes: `WebConfigurationTests` |
| HtmlUnit over `MockMvc` | yes: `SignUpPageTests` |
| HtmlUnit over a real port | yes: `PageTests` |
| `RestTestClient` | yes: `APITests`, bound to the running server by hand, so `@AutoConfigureRestTestClient` is not used |
| `TestRestTemplate`, `@AutoConfigureTestRestTemplate` | yes: `MongoDBMainMethodTests` |
| REST Assured, which is not of Spring | yes: `ContractTests` |
| `MockHttpServletRequest` and the other mock objects | yes: `ProblemDetailAuthenticationEntryPointTests` |
| WebDriver, Geb | no: HtmlUnit does the same here without a second library |
| `WebTestClient`, `@AutoConfigureWebTestClient` | no: 76; for Spring MVC `RestTestClient` takes its place |
| `MockRestServiceServer`, `@AutoConfigureMockRestServiceServer` | no: with `@RestClientTest` |

## Data, transactions and containers

| Means | State |
|---|---|
| `@Sql`, `@SqlMergeMode` | yes: `UserSchemaTests` |
| `@SqlConfig`, `@SqlGroup` | no: the scripts need no settings, and `@Sql` may be repeated without a group |
| `@BeforeTransaction`, `@AfterTransaction` | yes: `UserSchemaTests`, which shows that nothing is left behind |
| rollback after each test | yes: the default of `@DataJpaTest`, `@DataJdbcTest` and `@JdbcTest` |
| `@Commit`, `@Rollback` | no: a test that leaves data behind disturbs the next one |
| `JdbcTestUtils` | yes: `UserSchemaTests` |
| `TestEntityManager` | yes: `JPANoteStorageTests` |
| `@AutoConfigureTestDatabase` | no: it replaces the DBMS with one in memory, and the tests use the real one |
| Testcontainers with `@ServiceConnection` on a bean | yes: `MySQLContainerConfiguration`, `PostgreSQLContainerConfiguration`, `MongoDBContainerConfiguration` |
| Testcontainers with `@Testcontainers`, `@Container` and `@DynamicPropertySource` | yes: `MongoDBMainMethodTests` |
| `@ImportTestcontainers` | no: a third way to the same container |

## Substitutes, settings and the context

| Means | State |
|---|---|
| `@MockitoBean` | yes: the controllers and the services |
| `@MockitoSpyBean` | yes: `SpringDeleteUserServiceTests` |
| `@TestBean` | yes: `SpringUpdateNoteServiceTests`, for the time and the identifiers |
| `@TestConfiguration` | yes: the containers, `WebMvcTestConfiguration` |
| `@ActiveProfiles` | yes: every test with a DBMS |
| `@TestConstructor` | yes: `SpringUpdateNoteServiceTests` |
| `@RecordApplicationEvents` | yes: `SpringDeleteUserServiceTests` |
| `Scenario`, `AssertablePublishedEvents` of Spring Modulith | yes: `NoteFunctionTests`, `UserFunctionTests` |
| `OutputCaptureExtension` | yes: `MongoDBMockEnvironmentTests`, which shows that a password is never logged |
| `@ContextConfiguration` | yes, as a part of `@SpringJUnitConfig` |
| `@TestPropertySource` | no: no test needs a setting of its own |
| `@ContextHierarchy` | no: the application has one context |
| `@DirtiesContext` | no: no test spoils its context, and a new one costs seconds |
| `@NestedTestConfiguration` | no: there are no nested classes |
| `@EnabledIf`, `@DisabledIf` | no: every test runs everywhere |
| `@TestExecutionListeners`, `@BootstrapWith`, `@ContextCustomizerFactories` | no: they extend the test framework itself, and the defaults are enough |
| `@DisabledInAotMode` | no: Spring AOT comes in 71 |

## Security

| Means | State |
|---|---|
| `@WithMockUser`, `@WithAnonymousUser` | yes: the controllers |
| `@WithUserDetails` | yes: `StorageUserDetailsServiceTests` |
| `@WithSecurityContext` | no: it makes an annotation for a user of one's own type, and the session holds only the identifier |
| `formLogin()`, `csrf()`, `httpBasic()`, `authenticated()`, `unauthenticated()` | yes: `MongoDBMockEnvironmentTests` |
| `logout()` | no: it takes no session, while the test signs out of the session it has signed in to |
| `jwt()`, `opaqueToken()`, `oauth2Login()`, `oidcLogin()`, `oauth2Client()` | no: tokens come in 39 |
| tests of the security of methods | no: 08 |

## Tests of other projects of Spring

| Means | State |
|---|---|
| Spring Modulith, `ApplicationModules.verify()` | yes: `ModularityTests` |
| Spring REST Docs, `@AutoConfigureRestDocs` | no: 04 |
| `@AutoConfigureMetrics`, `@AutoConfigureTracing` | no: 20 and 55 |
| `@AutoConfigureCache` | no: 30 |
| `@SpringBatchTest` | no: 38 |
| `@SpringRabbitTest` | no: 53 |
| `@EmbeddedKafka` | no: 54; a container of the real broker is to be preferred to an embedded one |
| Spring Cloud Contract | no: 59 |
| `GraphQlTester` and its auto-configuration | no: 66 |
| `@AutoConfigureTestGrpcTransport` | no: 67 |

The remaining `@AutoConfigure…` annotations of Spring Boot, such as `@AutoConfigureDataJpa`, are the parts from which the slices above are made, and are not used by themselves.

## What the variety has shown

The new kinds are not there for their number only. `@DataJpaTest` found a real mistake: a record deleted by a query stayed in the persistence context, so within the same transaction it could still be read. `JPANoteStorageTests` and `JPAUserStorageTests` now guard this. The price is the number of contexts: each kind starts one of its own, and every context with a DBMS starts a container.

Each kind has one place where it is at home, and the same is not tested twice in two ways only to fill a row. That is why some rows say no although the means would work.

The author prefers few substitutes. The tests of the services use them only where the situation is hard to cause for real, such as an edit over an older version at a fixed moment.
