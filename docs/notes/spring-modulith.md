# Spring Modulith along the stages

Spring Modulith treats the functions of one application as modules: it verifies their boundaries, draws them, tests them one at a time and carries events between them. This note says what it offers, how it sees the code of 01, which options there were for its place in the sequence and why the packages of the adapters change their names. It rests on the [reference documentation](https://docs.spring.io/spring-modulith/reference/) of version 2.2.0 and on trials of 31 December 2026 on copies of the commit `09ad4768` with Spring Boot 4.2.0; the modules were verified in the starting point for JPA.

## What it offers and what each part needs

| Ability | What it needs | Stage |
|---|---|---|
| verification: no circles between modules, no access to the inside of another one | packages by function | 02 |
| diagrams and tables of the modules, drawn from the code | the same | 02 |
| `@ApplicationModuleTest`, which starts one module, and `Scenario`, which follows an event | events between two modules | 08 |
| the event publication registry, which keeps an event until its listener succeeds | a listener after the commit, a transaction | 09 |
| an endpoint that shows the modules | Spring Boot Actuator | 24 |
| externalization, which sends chosen events to a broker | RabbitMQ, Apache Kafka | 57, 58 |
| observability of the calls between modules | tracing | 59 |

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

The third option was withdrawn when the author asked to try as much of Spring Modulith as early as possible. The notifications moved from 12 to 08 for the same reason, right after the sharing of notes in 07, which is the first event that another user has to hear of.

In 02 the verification finds hardly anything, because Gradle keeps the boundaries. Its use there is the diagrams and the guard over every later stage. jMolecules and ArchUnit have no place yet, but the neighbourhood of 02 suits them, because Spring Modulith is built on ArchUnit and runs the rules of jMolecules if they are present.

## How it sees the code of 01

By default every package directly under `com.example.notes` is a module, and every package inside it is closed to the others. Three trials:

| Trial | Violations |
|---|---|
| the code as it is | 595: every use of `note.model`, `common.model` and the like from another module |
| the packages `model`, `service`, `storage` and `security` are open | 10, all about injection into the fields of the common tests of the storages |
| the same, and the packages of the adapters begin with the function | 1, of the same kind |

There is no circle and no real breach of a boundary. The open packages were named by one class in the tests, an `ApplicationModuleDetectionStrategy` with `NamedInterfaces.builder(...).recursive().matching(...)`, registered in `META-INF/spring.factories`, so `core` needs no annotation of Spring Modulith. The abilities that work in the running application, such as the endpoint of 24, need this class in the application itself, as the documentation says.

Not tried: the start of the application with the new packages, the starting points for JDBC and MongoDB, and a test of one module.

## The names of the packages

In 01 the carrying out of a note stood in `service.note` and its storage in `storage.jpa.note`. Spring Modulith therefore took `service` and `storage` for modules, and the module `note` held only interfaces, so a test of this module would start neither its services nor its storage.

| Option | Gain | Price |
|---|---|---|
| the names stay, `service` and `storage` are modules | no change | the modules are layers, and testing one function by itself is impossible |
| the packages begin with the function: `note.service.spring`, `note.storage.jpa`; chosen | the module `note` holds all of its classes, and a later service takes one package whole | the classes move, and the rule that a module of Spring begins with its subject is given up |

The modules of Gradle do not change: a module of Gradle is a technology, which can be replaced, and a package is a function. What several functions share keeps a package of its own: `storage.jpa` with the names of the columns, `service.configuration`, `security` and `web.thymeleaf`. To be considered in 02: whether the pages of a note belong to its module as well, and whether these shared packages are modules.

The full name of a mapped class stands in every document of MongoDB, in the field `_class`; an earlier trial showed that a document with a former name is still read.

## What to watch

- A listener with `@TransactionalEventListener` is [not invoked at all](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html) without a transaction, unless `fallbackExecution` is set. The code of 01 declares no transaction, so 08 brings the first one.
- MongoDB has transactions only as a replica set, and the registry says the same of its setting `spring.modulith.events.mongodb.transaction-management.enabled`. The server of MongoDB is started as one from 08 on, also in the tests.
- An event can be delivered twice, so a listener has to give the same result the second time.
- The documentation calls the externalization of Spring Modulith a simple solution that lacks features of a real outbox; this is to be weighed in 57.
