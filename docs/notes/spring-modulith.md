# Spring Modulith along the stages

Spring Modulith treats the functions of one application as modules: it verifies their boundaries, draws them, tests them one at a time and carries events between them. This note says what it offers, how it sees the code of 01, which options there were for its place in the sequence and why the packages of the adapters change their names. It rests on the [reference documentation](https://docs.spring.io/spring-modulith/reference/) of version 2.2.0 and on trials of 31 December 2026 on copies of the commit `09ad4768` with Spring Boot 4.2.0; the modules were verified in the starting point for JPA.

## What it offers and what each part needs

| Ability | What it needs | Stage |
|---|---|---|
| verification: no circles between modules, no access to the inside of another one | packages by function | 01 |
| diagrams and tables of the modules, drawn from the code | the same | 01 |
| `@ApplicationModuleTest`, which starts one module, and `Scenario`, which follows an event | events between two modules | 09 |
| the event publication registry, which keeps an event until its listener succeeds | a listener after the commit, a transaction | 10 |
| an endpoint that shows the modules | Spring Boot Actuator | 20 |
| externalization, which sends chosen events to a broker | RabbitMQ, Apache Kafka | 53, 54 |
| observability of the calls between modules | tracing | 55 |

Two abilities have no place yet, because no function asks for them: `Moments`, events for the passing of an hour or a day, and `ApplicationModuleInitializer`, code that a module runs at the start.

## The place in the sequence

Until 31 December 2026 Spring Modulith was one stage, 39, as the last step before the separate services. The author asked why it came so late, and the reason turned out to be weaker than it had been:

- the boundaries, the first half of the stage, are kept by the modules of Gradle in 01 already, and more strictly, because a wrong dependency does not compile;
- the registry, the second half, was needed long before: the first event came in 12 and the emails in 16, so a notification could be lost through more than twenty stages;
- the stage did two things, and such a stage is split.

| Option | Gain | Price |
|---|---|---|
| one stage in 39, as it was | no change of the plan | notifications are lost until then, two things in one stage |
| one stage right after the emails | the loss ends where it begins to matter | still two things in one stage |
| the registry after the emails, the verification in 39; recommended first | each stage answers one problem | the verification is tried late |
| every ability where it has something to work on; chosen | all of Spring Modulith is tried, and as early as possible | a technology that is usually learnt later stands among the junior stages |

The third option was withdrawn when the author asked to try as much of Spring Modulith as early as possible. For the same reason the notifications moved forward to 11, right after the sharing of notes in 10, which is the first event that another user has to hear of.

In 05 the verification finds hardly anything, because Gradle keeps the boundaries. Its use there is the diagrams and the guard over every later stage.

## The tools before it

On 1 January 2027 the author asked to try the other tools of this family as well, together with Spring Modulith or before it. Each got a stage of its own before it, in the order in which they build on each other:

| Stage | Tool | What it finds that the stage before it does not |
|---|---|---|
| 02 | Error Prone with NullAway | a `null` where none is allowed, when the code is compiled; the packages are `@NullMarked` already, and only the editor reads it |
| 03 | ArchUnit | a breach of a rule of the project, such as a nested class or `Instant.now()` in `core` |
| 04 | jMolecules with its rules for ArchUnit | a mistake in the model, such as a value that refers to an entity |
| 05 | Spring Modulith | a circle between the functions and an access to the inside of one; it is built on ArchUnit and runs the rules of jMolecules by itself |

On 1 January 2027 the author decided later in the day that all four are added in 01, each as a step of its own in this order; the numbers of the stages in this and the former section are those of the plan before. One stage for all four had been rejected, because a stage that does several things is split. The places after Spring Modulith, recommended by the assistant first, were rejected by the author.

Tried on a copy of `09ad4768` whose base classes implement the interfaces of jMolecules 2.1.0, with its rules for ArchUnit in the version of the BOM 2026.0.0 and the starting point for JPA: the rules of jMolecules, five rules of our own and the verification of Spring Modulith find nothing in the code. A field of the type `Entity<Note, NoteId>` was then put into `NoteContent`: it compiled, the rules of jMolecules reported it, and so did Spring Modulith without being told of them. `Documenter` drew a diagram and a table for each module.

The preparation for 04 goes on in 01 already: the author gives `core/domain` interfaces with the names and the form of those of jMolecules.

jMolecules itself has no logic. It is a vocabulary, and only what reads it is of use; its tools look for the types of `org.jmolecules`, so interfaces of the project with the same names are not seen by them. Two of its integrations are left out: the plugin for Byte Buddy, which turns the classes of the model into classes of JPA, against the separation of the model from the storage, and the module for Jackson, because the answers of the API get models of their own. Byte Buddy and Jackson themselves are in the application already, brought by Hibernate and by the starters of Spring Boot, and need no stage.

Other tools of the family, looked at on the same day:

| Task | Tools | Recommended |
|---|---|---|
| quality of the tests | JaCoCo, PIT | both, once the tests are complete; PIT changes the code and sees whether a test notices it |
| quality of the code | SonarQube, PMD, SpotBugs | SonarQube alone, with the pipelines |
| form of the code | Checkstyle, Spotless | one of them, in a stage of its own that has no place yet, as [conventions.md](../conventions.md#tools) says |
| change of the code for a new version | OpenRewrite | when a stage moves to a new version of Spring Boot |
| diagrams | PlantUML, Structurizr | PlantUML, whose format Spring Modulith writes |
| generated code | Lombok, MapStruct | neither: records and plain conversions are enough |
| the architecture as a graph | jQAssistant | not taken: it is little known, and ArchUnit does the same here |

## How it sees the code of 01

By default every package directly under `com.example.notes` is a module, and every package inside it is closed to the others. Three trials:

| Trial | Violations |
|---|---|
| the code as it is | 595: every use of `note.model`, `common.model` and the like from another module |
| the packages `model`, `service`, `storage` and `security` are open | 10, all about injection into the fields of the common tests of the storages |
| the same, and the packages of the adapters begin with the function | 1, of the same kind |

There is no circle and no real breach of a boundary. The open packages were named by one class in the tests, an `ApplicationModuleDetectionStrategy` with `NamedInterfaces.builder(...).recursive().matching(...)`, registered in `META-INF/spring.factories`, so `core` needs no annotation of Spring Modulith. The abilities that work in the running application, such as the endpoint of 20, need this class in the application itself, as the documentation says.

The start of the application with the new packages and the starting points for JDBC and MongoDB were tried on 1 January 2027, as the section about the adapters says. A test of one module was tried on the same day, as "One application, not one module of Gradle" says.

## The names of the packages

In 01 the carrying out of a note stood in `service.note` and its storage in `storage.jpa.note`. Spring Modulith therefore took `service` and `storage` for modules, and the module `note` held only interfaces, so a test of this module would start neither its services nor its storage.

| Option | Gain | Price |
|---|---|---|
| the names stay, `service` and `storage` are modules | no change | the modules are layers, and testing one function by itself is impossible |
| the packages begin with the function: `note.service.spring`, `note.storage.jpa`; chosen | the module `note` holds all of its classes, and a later service takes one package whole | the classes move, and the rule that a module of Spring begins with its subject is given up |

The services got these names on 1 January 2027, in `user/service/spring` and `note/service/spring`, and the storages as well, in `user/storage/jpa` and its like. The modules of Gradle did not have to change for it: a module of Gradle is a technology, which can be replaced, and a package is a function. What several functions share keeps a package of its own: since 1 January 2027 it is `core`, such as `core.storage.jpa` and `core.web.thymeleaf`; before it there were `storage.jpa`, `service.configuration`, `web.thymeleaf` and `security`. To be considered in 05: whether the pages of a note belong to its module as well, and whether these shared packages are modules.

The full name of a mapped class stands in every document of MongoDB, in the field `_class`; an earlier trial showed that a document with a former name is still read.

## One application, not one module of Gradle

On 1 January 2027 the author doubted whether Spring Modulith works where every adapter is a module of Gradle, because it is usually shown in an application that lives in one module and is divided into packages. The usual picture is right, but it is no condition. What Spring Modulith needs is one application: the [documentation](https://docs.spring.io/spring-modulith/reference/fundamentals.html) starts from the class with `@SpringBootApplication` and says that "by default, each direct sub-package of the main package is considered an application module package". It reads the compiled classes on the classpath, and a jar of another module of Gradle stands there like the classes of the application itself. The word module has two meanings here: one of Gradle is a unit of the build, one of Spring Modulith is a package.

Tried on a copy of the code after the move of the security, in the starting point for JPA:

| Trial | Outcome |
|---|---|
| from which jars the classes of a module come | `note` from five jars, `note/domain`, `/service`, `/service/spring`, `/storage` and `/storage/jpa`; `user` from seven; each is one module for Spring Modulith |
| the verification | a breach is found across the jars: `NoteStorageTests` of a note reaches for `CreateUserStorage` of the user, as before |
| `@ApplicationModuleTest` in the package `note` | only the services and the storage of a note start, no bean of the user and no page |
| the same without the shared modules | fails: a note needs `service.configuration` for its identifiers and the time, and `database` for the container of the test, so both are named in `extraIncludes` |

The limits that follow:

- it sees only what the starting point brings, so the verification runs in each of them, or the adapters for JDBC and MongoDB are not checked;
- its tests stand in a starting point, because a module such as `note/domain` has no class with `@SpringBootApplication`;
- a part of its work is done by Gradle already, as the section about the sequence says; what it adds is the view of whole functions, the diagrams, the start of one function and the events;
- between services it sees nothing: after 57 it looks inside each service only.

## The adapters as modules of Gradle

On 1 January 2027 the author asked whether an adapter can still be put in as a module of Gradle with the proposed structure, Spring Modulith and the later microservices. It can, because the three answer different questions:

| Level | Question | Unit |
|---|---|---|
| Gradle | what is put into this application | a directory with a `build.gradle`, such as `note/storage/jpa` |
| Spring Modulith | which function does a class belong to | a package, `note` with everything under it |
| a microservice | what is started by itself | a starting point with its list of modules |

Spring Modulith reads the packages of the classes that the starting point brings, from whatever module of Gradle they come, so `note` is one module for it and several for Gradle.

Tried on a copy with the whole proposed structure: `note/service/spring`, `note/storage/{jpa,jdbc,mongodb}` and the same for a user, the packages `note.service.spring` and `note.storage.jpa`, and one starting point for each storage as now.

- All tests passed with the three storages. Each starting point names its own adapters and no others.
- The verification of Spring Modulith gave the same result in each: the modules `user` and `note`, no circle, no breach of a boundary, and one remark about a field injected in the common tests of the storages.
- A fourth starting point with the modules of a note alone, on JPA and MySQL, started, and no class of a user was in it. It is the first form of a service of notes: a list of modules, without a change of a class.

What does not divide by itself and has to be decided before 53 and 57:

| Place | Why |
|---|---|
| `core/storage/jpa`, `/jdbc`, `/mongodb`, what both functions share: the names of the columns, the converters for MySQL, the settings | a service takes them as a library or gets a copy |
| the schema, until 1 January 2027 one file with both tables and a foreign key | done: each function brings its table, and the key is gone |
| the common tests of a note, which create a user first | because of the same key |
| the pages and the security, which know both functions | they go to the gateway or to a client |

Two technologies in one application were tried afterwards, the users with JPA in MySQL and the notes in MongoDB: the 35 tests of the storages and the pages passed, and only the list of modules and the profiles of the starting point were different.

## One structure for the four aims

On 1 January 2027 the author asked how the blueprint that they had brought, compared in [How an entity holds its own fields](entity-attributes.md#a-blueprint-compared-with-the-project), can prepare the project for Spring Modulith, for jMolecules with ArchUnit, for microservices and for adapters as modules of Gradle. The author made these aims, with hexagonal architecture, the foundation of the project on the same day, described in [ARCHITECTURE.md](../../ARCHITECTURE.md#the-foundation). One rule serves all four: the function comes first, then the layer, then the technology, and the path of a module is its package. The blueprint has the same order; its `application/port/in` is `service` here, its `adapter/out/persistence/jpa` is `storage/jpa`, and its directory to be deleted is a line in a starting point.

| Aim | What it asks for | State on 1 January 2027 |
|---|---|---|
| Spring Modulith | every class of a function under one package; only `domain` and `service` open to the others | done on the same day |
| jMolecules, ArchUnit | the models implement the types of the library; the packages say the layer, so that a rule can name it | ready but for the imports, in 01 |
| microservices | no function knows another one, a starting point with one function starts | the code is ready, the schema is not |
| adapters in Gradle | a module for each function and technology, chosen by the starting point | done: the storages are divided since the same day |

All four were tried together on a copy: the structure above, `user/security/spring` in place of `spring-security`, and jMolecules 2.1.0 in place of the six interfaces of `core/domain`. All tests passed.

- The rules of jMolecules and six rules of our own found nothing in the code: the core uses no library, `domain` knows no layer, `user` and `note` do not know each other, the pages reach for no storage, there is no circle. A value of a note with a field of the type `User` was then added; the rules of jMolecules and the rule about the functions reported it. The other rules were not seen failing, which 01 has to do for each.
- With only `domain` and `service` open, Spring Modulith found one breach, in the tests: `NoteStorageTests` creates a user through `CreateUserStorage`. It needs the user because of the foreign key, the same obstacle as for a separate service. The storages can therefore be closed once this test gets its user in another way. Since 1 January 2027 it needs no user.
- jMolecules has annotations for the layers of a hexagonal architecture as well. They are not recommended here: the packages and the modules of Gradle say the same, and the rules can name the packages.

Recommended order: the storages by function, done on the same day at the word of the author; then `user/security/spring`, done as well; the rest is not decided: the user of `NoteStorageTests`; then the schema, a file for each function, and the foreign key, which are decided before 53. The place of the pages was open, and the assistant had recommended to keep them together; the author decided on the same day for three directories, `core`, `user` and `note`, so they are divided by function, and only the frame of the site is shared. Verified again on the same day: Spring Modulith sees `core`, `user` and `note` and nothing else. `core` has to be opened to the functions, its `domain`, `exception`, `form` and the shared parts of the storages; the only breach is the known one of `NoteStorageTests`.

## In the project

Spring Modulith is a part of 01 since 1 January 2027, earlier than planned, so that a check of the boundaries no longer needs a copy of the project. The module `core/modulith` holds two classes:

- `FunctionDetectionStrategy` says what is open: of a function its `domain` and `service`, of `core` everything, because it is made for all functions. It is registered in `META-INF/spring.factories`, so neither the functions nor the settings of the application know of it. The documentation names the property `spring.modulith.detection-strategy` for this; in the tests it would need an `application.properties`, which would hide the one of the starting point.
- `ModularityTests` verifies the boundaries and draws the functions. Each starting point has an heir, such as `JPAModularityTests`, because only it knows its adapters.

The verification reads the common tests as well, because the one breach that there was stood in them. The drawing leaves them out: with them a note depended on a user, which is true of the data of the tests only. In the drawing of the application `user` depends on `core` alone, and `note` on `core` and, since a deleted user takes the notes along, on `user` through its event.

Seen failing on a copy: a class of `note/service/spring` that takes `ReadUserStorage` is reported after five seconds. One thing the verification does not report is a note that uses `user/domain`, because it is open; this does not compile, as the module of Gradle does not name it.

## What to watch

- A listener with `@TransactionalEventListener` is [not invoked at all](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html) without a transaction, unless `fallbackExecution` is set. The code of 01 declares no transaction, so 09 brings the first one.
- MongoDB has transactions only as a replica set, and the registry says the same of its setting `spring.modulith.events.mongodb.transaction-management.enabled`. The server of MongoDB is started as one from 09 on, also in the tests.
- An event can be delivered twice, so a listener has to give the same result the second time.
- The documentation calls the externalization of Spring Modulith a simple solution that lacks features of a real outbox; this is to be weighed in 53.
