# The tests of Spring: the whole table

This note lists the kinds of tests that Spring offers and says for each of them where the project uses it, or why it does not. The author asked for it on 1 January 2027: the project uses as many kinds as it can, and a kind that is missing has its reason here. The table is kept up to date with every change of a test or of an adapter.

The annotations were read on that day from the sources: every `@interface` in the test modules of Spring Framework 7.1.0, Spring Boot 4.2.0, Spring Security 7.2.0 and Spring Modulith 2.2.0, and in the main branches of Spring Batch, Spring AMQP, Spring for Apache Kafka, Spring Integration, Spring Cloud Contract, Spring Cloud Stream, Spring for GraphQL, Spring gRPC, Spring REST Docs, Spring Data Commons, Spring LDAP, Spring Web Services, Spring for Apache Pulsar and Spring Cloud Task. The ways without an annotation come from [the documentation of Spring Framework](https://docs.spring.io/spring-framework/reference/testing.html) and [of Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html). The annotations with which Spring tests itself, such as `@ClassPathExclusions`, are left out. When the version of Spring Boot changes, the lists are read again.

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
| boundaries: `ModularityTests`; rules: `ArchitectureRules`, run by `JPAArchitectureTests`, `JDBCArchitectureTests`, `MongoDBArchitectureTests` | once for JPA | – | once for JDBC | – | yes |

1. The slice shows that a storage works without the rest of the application, and one DBMS is enough for that; the other one is reached by `NoteStorageTests` and `UserStorageTests`.
2. The schema does not know which technology reads it, so it is tested once for each DBMS, in `user/database` and `note/database`.
3. MongoDB has no schema; the unique index on the username is checked by `UserStorageTests`.
4. The boundary of a function is the same with every storage.
5. What is tested there does not depend on the storage, and `PageTests` signs in with every one.

Every module with its own tests. A module whose tests stand elsewhere names the place:

| Module | Tests in it | Tested as well by |
|---|---|---|
| `user/domain` | `UsernameTests`, `PasswordTests`, `NormalizedUsernameTests`, `UserTests` | everything |
| `note/domain` | `NoteContentTests`, `NoteTests` | everything |
| `user/service/spring` | `SpringDeleteUserServiceTests` | `UserStorageTests`, which calls the services |
| `note/service/spring` | `SpringUpdateNoteServiceTests`, `InMemoryNoteStorageTests` | `NoteStorageTests`, which calls the services |
| `user/security/spring` | `StorageUserDetailsServiceTests` | `PageTests`, `APITests` |
| `note/listener/spring` | none | `NoteFunctionTests`, which publishes the event |
| `user/storage/jpa`, `jdbc`, `mongodb` | `JPAUserStorageTests`, `JDBCUserStorageTests`, `MongoDBUserStorageTests` | `UserStorageTests` |
| `note/storage/jpa`, `jdbc`, `mongodb` | `JPANoteStorageTests`, `JDBCNoteStorageTests`, `MongoDBNoteStorageTests` | `NoteStorageTests` |
| `user/database/mysql`, `postgresql` | `UserSchemaTests` in each | `UserStorageTests` |
| `note/database/mysql`, `postgresql` | `NoteSchemaTests` in each | `NoteStorageTests` |
| `user/web/thymeleaf` | `SignUpControllerTests`, `LoginControllerTests`, `LogoutControllerTests`, `AccountControllerTests`, `UsernameControllerTests`, `PasswordControllerTests`, `DeleteAccountControllerTests`, `SignUpFormValidatorTests`, `UsernameFormValidatorTests`, `PasswordFormValidatorTests`, `DeleteAccountFormValidatorTests`, `SignUpPageTests`, `UserI18nPropertiesSyncTest` | `PageTests` |
| `note/web/thymeleaf` | `NoteControllerTests`, `DeleteNoteControllerTests`, `NoteFormValidatorTests`, `NoteI18nPropertiesSyncTest` | `PageTests` |
| `core/web/thymeleaf` | `WelcomeControllerTests`, `WelcomeControllerStandaloneTests`, `WebConfigurationTests`, `CoreI18nPropertiesSyncTest` | `PageTests` |
| `user/web/rest` | `UserRESTControllerTests`, `UserJSONTests` | `APITests`, `ContractTests` |
| `note/web/rest` | `NoteRESTControllerTests`, `NoteJSONTests` | `APITests`, `ContractTests` |
| `core/web/rest` | `ProblemDetailAuthenticationEntryPointTests` | `APITests`, `ContractTests` |
| `core/storage/jdbc` | `MySQLJDBCConfigurationTests` | `UserStorageTests`, `NoteStorageTests` with JDBC |
| `core/application/jpa`, `jdbc`, `mongodb` | the combinations of the table above | – |
| `core/service/spring`, `core/storage/jpa`, `core/storage/mongodb`, `core/database/*`, `core/web/messages` | none: only settings, containers and texts | every test of a combination that uses them |
| `core/exception`, `user/service`, `note/service`, `user/storage`, `note/storage`, `user/security` | none: interfaces, exceptions and the values that they pass | their implementations |
| `core/archunit`, `core/modulith` | none: they are checks themselves | the starting points, which run them |

## Slices of Spring Boot

| Slice | State |
|---|---|
| `@SpringBootTest` | yes: with a real port in the starting points, with a mock environment in `MongoDBMockEnvironmentTests` |
| `@WebMvcTest` | yes: every controller |
| `@JsonTest` | yes: `NoteJSONTests`, `UserJSONTests` |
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
| `@SpringJUnitConfig` | yes: `SpringUpdateNoteServiceTests`, `InMemoryNoteStorageTests`, `SpringDeleteUserServiceTests`, `StorageUserDetailsServiceTests` |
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
| `RestTestClient`, bound to the running server by hand | yes: `APITests` |
| `RestTestClient` with `@AutoConfigureRestTestClient` | yes: `MongoDBMainMethodTests` |
| `@LocalServerPort` | yes: the tests of the API and of the pages |
| `@LocalManagementPort` | no: 20 |
| `@LocalGrpcServerPort` | no: 67 |
| `@LocalRSocketServerPort` | no: RSocket is not planned |
| `@HtmlUnit` inside `@AutoConfigureMockMvc` | no: its defaults are enough |
| `TestRestTemplate`, `@AutoConfigureTestRestTemplate` | no: deprecated since Spring Boot 4.2.0 and removed in 4.4.0; `MongoDBMainMethodTests` used them for one day |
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
| `@Ssl`, `@PemKeyStore`, `@PemTrustStore`, `@JksKeyStore`, `@JksTrustStore` | no: the connections to the containers are not encrypted |

## Substitutes, settings and the context

| Means | State |
|---|---|
| `@MockitoBean` | yes: the controllers, `SpringDeleteUserServiceTests`, `StorageUserDetailsServiceTests` |
| `@MockitoBeans`, `@MockitoSpyBeans`, `@BeanOverride` | no: the first two only collect repeated annotations, the third makes an annotation of one's own |
| `@MockitoSpyBean` | yes: `SpringDeleteUserServiceTests` |
| `@TestBean` | yes: `SpringUpdateNoteServiceTests`, for the time and the identifiers; `InMemoryNoteStorageTests`, for the time |
| `@TestConfiguration` | yes: the containers, `WebMvcTestConfiguration` |
| `@TestComponent` | no: no test has a component of its own |
| `@TypeExcludeFilters`, `@OverrideAutoConfiguration`, `@PropertyMapping`, `@ConditionalOnJsonTesters` | no: they serve to build a slice of one's own |
| `@ActiveProfiles` | yes: every test with a DBMS |
| `@TestConstructor` | yes: `SpringUpdateNoteServiceTests` |
| `@RecordApplicationEvents` | yes: `SpringDeleteUserServiceTests` |
| `Scenario`, `AssertablePublishedEvents` of Spring Modulith | yes: `NoteFunctionTests`, `UserFunctionTests` |
| `OutputCaptureExtension` | yes: `MongoDBMockEnvironmentTests`, which shows that a password is never logged |
| `@ContextConfiguration` | yes, as a part of `@SpringJUnitConfig` |
| `@TestPropertySource`, `@TestPropertySources` | no: no test needs a setting of its own |
| `@ContextHierarchy` | no: the application has one context |
| `@DirtiesContext` | no: no test spoils its context, and a new one costs seconds |
| `@NestedTestConfiguration` | no: there are no nested classes |
| `@EnabledIf`, `@DisabledIf` | no: every test runs everywhere |
| `@TestExecutionListeners`, `@BootstrapWith`, `@ContextCustomizerFactories` | no: they extend the test framework itself, and the defaults are enough |
| `@DisabledInAotMode`, `@EnabledIfRuntimeHintsAgent` | no: Spring AOT comes in 71 |
| `@SpringExtensionConfig` | no: it concerns nested test classes |
| `@BeforeTestClass`, `@PrepareTestInstance`, `@BeforeTestMethod`, `@BeforeTestExecution`, `@AfterTestExecution`, `@AfterTestMethod`, `@AfterTestClass` | no: they let a bean hear the course of a test, and no bean needs it |
| `@CompileWithForkedClassLoader` | no: it tests generated code |
| `@IfProfileValue`, `@ProfileValueSourceConfiguration`, `@Repeat`, `@Timed` | no: deprecated, for JUnit 4 |

## Security

| Means | State |
|---|---|
| `@WithMockUser`, `@WithAnonymousUser` | yes: the controllers |
| `@WithUserDetails` | yes: `StorageUserDetailsServiceTests` |
| `@SecurityTestExecutionListeners` | no: the listeners of Spring Security are registered by themselves |
| `@WithSecurityContext` | no: it makes an annotation for a user of one's own type, and the session holds only the identifier |
| `formLogin()`, `csrf()`, `httpBasic()`, `authenticated()`, `unauthenticated()` | yes: `MongoDBMockEnvironmentTests` |
| `logout()` | no: it takes no session, while the test signs out of the session it has signed in to |
| `jwt()`, `opaqueToken()`, `oauth2Login()`, `oidcLogin()`, `oauth2Client()` | no: tokens come in 39 |
| tests of the security of methods | no: 08 |

## Tests of other projects of Spring

| Means | State |
|---|---|
| Spring Modulith, `ApplicationModules.verify()` | yes: `ModularityTests` |
| `@EnableScenarios` | no: `@ApplicationModuleTest` brings `Scenario` already |
| `@ModuleSlicing` | no: it joins a function with a slice of Spring Boot, and the slices stand in the modules of the adapters, which hold one function each |
| Spring REST Docs, `@AutoConfigureRestDocs` | no: 04 |
| `@AutoConfigureMetrics`, `@AutoConfigureTracing` | no: 20 and 55 |
| `@AutoConfigureCache` | no: 30 |
| `@SpringBatchTest` | no: 38 |
| `@SpringRabbitTest`, `@RabbitListenerTest` | no: 53 |
| `@EmbeddedKafka`, `@LogLevels` | no: 54; a container of the real broker is to be preferred to an embedded one |
| Spring Cloud Contract: `@AutoConfigureStubRunner`, `@StubRunnerPort`, `@EnableStubRunnerServer`, `@AutoConfigureMessageVerifier` | no: 59 |
| Spring Integration: `@SpringIntegrationTest`, `@LongRunningTest` | no: Spring Integration is not planned |
| Spring Cloud Stream: `@EnableTestBinder` | no: Spring Cloud Stream is not planned |
| `GraphQlTester`, `@AutoConfigureGraphQl`, `@AutoConfigureGraphQlTester`, `@AutoConfigureHttpGraphQlTester` | no: 66 |
| `@AutoConfigureTestGrpcTransport` | no: 67 |

The slices above are made of further annotations, which are not used by themselves, because the slice brings them:

| Part of | Annotations |
|---|---|
| the web | `@AutoConfigureWebMvc`, `@AutoConfigureWebFlux`, `@AutoConfigureWebServer` |
| the clients | `@AutoConfigureRestClient`, `@AutoConfigureWebClient` |
| the data | `@AutoConfigureDataJpa`, `@AutoConfigureDataJdbc`, `@AutoConfigureDataMongo`, `@AutoConfigureDataR2dbc`, `@AutoConfigureDataRedis`, `@AutoConfigureDataElasticsearch`, `@AutoConfigureDataCassandra`, `@AutoConfigureDataCouchbase`, `@AutoConfigureDataLdap`, `@AutoConfigureDataNeo4j`, `@AutoConfigureJdbc`, `@AutoConfigureJooq`, `@AutoConfigureTestEntityManager`, `@AutoConfigureDataSourceInitialization` |
| JSON | `@AutoConfigureJson`, `@AutoConfigureJsonTesters` |
| SOAP | `@AutoConfigureWebServiceClient`, `@AutoConfigureWebServiceServer`, `@AutoConfigureMockWebServiceClient`, `@AutoConfigureMockWebServiceServer` |

## What the variety has shown

The new kinds are not there for their number only. `@DataJpaTest` found a real mistake: a record deleted by a query stayed in the persistence context, so within the same transaction it could still be read. `JPANoteStorageTests` and `JPAUserStorageTests` now guard this. The price is the number of contexts: each kind starts one of its own, and every context with a DBMS starts a container.

Each kind has one place where it is at home, and the same is not tested twice in two ways only to fill a row. That is why some rows say no although the means would work.

The author prefers few substitutes. The services of the notes are therefore tested over `InMemoryNoteStorage`, a storage in the tests of `note/service/spring` that keeps the notes in a `Map`. It differs from a substitute of Mockito in one thing: it has to pass the same `NoteStorageTests` as the real storages, so a test of a service does not rest on an assumption about a storage that nobody has checked. It stands beside the five combinations and replaces none of them. What it does not prove is its own protection against two changes at once: without `synchronized` its tests still passed, on a copy on 1 January 2027, because the moment between reading and writing is too short. That an update is atomic is proved only by the real DBMS.
