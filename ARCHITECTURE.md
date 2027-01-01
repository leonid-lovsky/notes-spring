# Architecture

This file describes how the application is built now, in `01-monolith`, and the rules that every later stage keeps. The section of a subject is read before that subject is changed. The reasons, the rejected options and the history are in [docs/notes/architectural-approaches.md](docs/notes/architectural-approaches.md) and in the [decision records](docs/adr); how the code is written is in [docs/conventions.md](docs/conventions.md).

## The theme

The project is a search for the ideal architecture: an application of the author's own in which principles are tried out, in the code and in the tests, and not a product with a deadline. It is made as a piece of craft is made by hand, as the author said on 1 January 2027: the measure is the ideal and not "good enough", and the structure is meant to serve later projects of the author as well. The structure is therefore brought radically to its ideal form, one small step at a time, and "too much for an application of notes" is no argument against a step of the structure. Three things limit it:

- **Clarity.** An architecture that is more than the application needs, and yet entirely clear even to a beginner, is the success that the project looks for.
- **No speculation.** What is radical is the foundation below. Inside it the code is as simple as the present function allows, and nothing is written for a case that does not exist, as [ADR 0002](docs/adr/0002-radical-structure-without-speculative-code.md) decides.
- **The web.** The freedom of the search concerns the core and its boundaries; the web follows the Spring PetClinic, as [conventions.md](docs/conventions.md#the-web-as-in-the-spring-petclinic) says.

The structure holds by its own construction: a mistake is first made impossible by the types, the boundaries and the direction of the dependencies. A test confirms this and never stands in for it, and a rule that is common to several classes is never a call that each class has to remember.

## The foundation

The foundation is hexagonal architecture, readiness for microservices, every adapter a Gradle module, jMolecules with ArchUnit, and Spring Modulith. Every other decision about the structure is measured by it. The first three say how the application is built, the last two check that it stays so.

1. **Hexagonal architecture: the core does not know the world around it.** The core says what there is, what can be done and what is needed from outside. Everything outside, a page, an API, a storage or a library, is an adapter that depends on the core, never the other way round.
2. **Ready for microservices: each function is whole and independent.** `user` and `note` refer to each other only by an identifier. The application starts as one process, a modular monolith, and a function becomes a service in 53 and 57, when there is a reason. What is required from 01 on is that this needs a new starting point and no rewriting of the function.
3. **Every adapter is a Gradle module** of one function and one technology, such as `note/storage/jpa`, which Gradle calls `note-storage-jpa`. A starting point puts an application together by naming its modules, so an adapter is added, replaced or removed there and nowhere else, and a wrong dependency does not compile.
4. **jMolecules names, ArchUnit checks.** jMolecules gives the names of domain-driven design, aggregate, value and identifier, to the types of the model; ArchUnit checks the rules about them and the rules of the project that the compiler cannot see.
5. **Spring Modulith looks at the functions.** It checks that they meet only through `domain` and `service`, draws them, tests one at a time and carries the events between them.

Each point has a question that is answered by a trial and not by an opinion:

| Point | Question |
|---|---|
| hexagonal architecture | does a new technology leave every file of the core as it is? |
| microservices | does an application start with one function alone? |
| adapters | does replacing one change only the list of modules and the settings of a starting point? |
| jMolecules, ArchUnit | does a test fail when a rule is broken on purpose? |
| Spring Modulith | does the verification find no circle and no access to the inside of a function? |

The structure has to hold without the tools, so the checks may be removed and the application stays as it is. When two points pull apart, the independence of the core comes first and that of the functions second, and the price is written down. The trials behind this section are in [docs/notes/spring-modulith.md](docs/notes/spring-modulith.md).

## The tree

One rule serves all five points: the function first, then the layer, then the technology, and the path of a module is its package.

```
core/                       what every function shares
    exception/              how a model refuses
    service/spring/         the time and the identifiers
    storage/                what the adapters of a technology share
        jpa/  jdbc/  mongodb/
    database/               the connection
        mysql/  postgresql/  mongodb/
    web/
        messages/           the texts of both interfaces
        thymeleaf/          the frame of the site
        rest/               the frame of the API
    application/            what is started
        jpa/  jdbc/  mongodb/
    modulith/               the check of the boundaries
    archunit/               the rules of the architecture
user/
note/                       a function
    domain/                 what a note is
    service/                what can be done with it
        spring/             how it is done
    storage/                what is needed of a storage
        jpa/  jdbc/  mongodb/
    database/               its table
        mysql/  postgresql/
    security/               what is needed for a password, only in user
        spring/             how it is done
    listener/spring/        what it hears from other functions, only in note
    web/
        thymeleaf/          its pages
        rest/               its part of the API
```

There are no other directories. What each module holds and depends on is in the tables of [01-monolith/README.md](01-monolith/README.md#tools).

The word core has two meanings, told apart by the letters: the directory `core` is what the functions share, and the core of the application is every module that does not end with a technology: `core/exception` and `domain`, `service`, `storage` and `security` of the functions.

The modules in the directory `core` depend on no function. Only the starting points in `core/application` name the functions, because they put an application together.

## What may depend on what

| Part | May know |
|---|---|
| `domain` | the JDK, jMolecules, JSpecify, `core/exception` |
| `service`, `storage`, `security` | the same and the `domain` of its function |
| `service/spring` | the core of its function, `spring-context` |
| `storage/<technology>` | `domain` and `storage` of its function, its technology |
| `web/thymeleaf`, `web/rest` | `domain` and `service` of its function, the frame in `core/web`; never `storage` or `security` |
| `listener/spring` of `note` | `domain` and `service` of both functions |
| a starting point | everything, with `runtimeOnly` |

- The core describes and the shell carries out: the core says what there is, what holds, what can be done, which outcomes there are and what is needed from outside, and holds no list of steps.
- The core takes neither the time nor a new identifier by itself, and is understood without knowing a framework, a DBMS or a library.
- No field, action or operation of a storage in the core names a type of the JDK or of a library; such a type stands only inside a value, so that the core can be moved to another technology or language.
- A new function adds to the core, and a new technology only adds an adapter. "To be divided when the technology comes" is no answer for a place in the core.
- SOLID is applied radically on every level, from a rule and a class to a module and later a service; what it means on each is in [architectural-approaches.md](docs/notes/architectural-approaches.md).
- Inside its boundary an adapter uses the full power of its technology, nothing of which passes through the interface that it implements.
- A part becomes a module of its own if it is put in or replaced separately, or if it has a reason to change of its own, without needless nesting.

Who checks it:

| Check | What it finds |
|---|---|
| the compiler, through the dependencies of the modules | a page that reaches a storage, a service that uses JPA, a user that knows a note |
| `core/archunit`, [`ArchitectureRules`](01-monolith/core/archunit/src/main/java/com/example/notes/core/archunit/ArchitectureRules.java) | a library, the time or a random identifier in the core; a model that is no record; a public implementation; injection into a field; a private method or constructor; a circle of packages |
| `core/modulith`, `ModularityTests` | a function that reaches the inside of another one |
| NullAway with Error Prone | a `null` where no `@Nullable` stands |
| nothing | the test fixtures, comments, nested classes, the order of the members: these are read at every review |

## The model

- An entity is a record that implements `AggregateRoot`, such as `Note implements AggregateRoot<Note, NoteId>`, and holds all its fields, the identifier, the version and the dates included. It is equal to another by its identifier, and a change returns a new object, such as `Note.withContent`.
- Every field has a type of its own, a record that implements `ValueObject` or `Identifier`, such as `NoteContent`, `NoteCreatorId` or `NoteVersion`. Its representation and its rules change in one place.
- The package `domain` is not divided further: an entity and its values stand side by side, because the declaration says of which kind a class is. An interface checks nothing, so each record writes its checks, its `equals` and its `toString` itself.
- The model protects itself. The rules of a value stand in its constructor as plain conditions, each of which throws a `ValidationException` with the key of its message, so an invalid value cannot exist, and the services, the entities and the storages need no check of their own. There are no lists of rules and no package `validation`.
- A rule is atomic, has a name that is the key of its message, and is never merged with another one. A rule that no standard defines follows widely known systems such as GitHub and Linux, and where they differ it is the rule that all of them accept. The rules of one value are declared together and complement one another, so a rule need not repeat what another one checks, but none of them depends on the order.
- A limit of a technology is no rule of the model. A note has no limit of length, and an error of processing is handled where it arises.
- The model rejects what may not be stored. A decision about how to help the user, such as converting what was typed or suggesting a correction, belongs to the interface.
- A username, a password, its hash and the content of a note hide themselves in `toString`, and so do the records of the API that carry them.
- `getId()` stands beside `id()` only because jMolecules asks for it.

## Actions and what is needed from outside

- Each action is an interface with one method in `service` of its function, such as `CreateNoteService`; a caller injects only the action that it needs. The implementation stands in `service/spring`, such as `SpringCreateNoteService`, and is not public.
- What the application needs from outside is divided by operation as well: `CreateNoteStorage`, `ReadNoteStorage`. One class of a technology, such as `JPANoteStorage`, implements several of them. So a later technology can take over one operation, such as the search, without a change of the core.
- The words are those of CRUD, `Create`, `Read`, `Update` and `Delete`; only an operation that is none of them gets a word of the domain. `Create` never overwrites a record that exists.
- A parameter names the concrete identifier, such as `NoteId`, and never `Identifier`.
- The rules of the application, including who may read or change a note, stand in the services and the model, never in a controller, so that every interface obeys them without repeating them.
- The services know neither the protocol nor the way of sign-in: an interface finds out who the user is in its own way and passes the identifier.
- A function hears of another one through an event. `user` publishes `UserDeletionStarted`, and `UserDeletionListener` in `note/listener/spring` deletes the notes of that user. An event is added with the function that needs it.

## Starting points and the choice of a storage

- There is one starting point for each technology of storage, `core/application/jpa`, `jdbc` and `mongodb`, so auto-configuration sees only this one. The DBMS is a profile, MySQL by default; `SPRING_PROFILES_ACTIVE=database-postgresql` selects PostgreSQL for JPA and JDBC.
- A profile is named after the path of its module without `core`, such as `storage-jpa` and `database-mysql`, and its settings stand in the file of this profile in that module.
- The connections stand only in the modules of the DBMS, ready for Spring Cloud Config in 61. They serve local development only.

## Identical behaviour

The application works identically with every combination of its technologies: the pages and the REST API; JPA with Hibernate, JDBC and MongoDB; MySQL and PostgreSQL. The structure is to guarantee it, and tests confirm it in all five combinations of a technology and a DBMS.

- A storage has to give only three guarantees: a value is kept unchanged, a value is unique, and a write with a condition on the version is atomic. Everything else the application does itself.
- Rules about the content of the data are never left to a setting of a DBMS such as its collation.
- A convention of the structure that nothing enforces is weighed by what happens when it is broken.
- Every part, a class, a setting or a test, works correctly on its own, whatever the order and the presence of the others. It relies only on the dependencies that it declares, and a part added later extends what the others guarantee and never replaces it, so that it can be removed again without losing what was guaranteed before it. The application is therefore also weighed without each starter that it could do without, and what such a starter guards stays guarded or the loss is known.

The options and the table of the features of a store are in [docs/notes/one-application-several-stores.md](docs/notes/one-application-several-stores.md).

## The data

A user has a username in two forms, as typed and in lowercase, and the hash of a password; a note has a content and a creator.

| | Rule |
|---|---|
| Common fields | a UUID, a version, the date of creation and the date of the last change; a departure has a reason |
| Key | the UUID of version 4, created by the application through `IdGenerator`, is the only key in every store. To be checked again before the first real deployment, as [docs/notes/record-keys.md](docs/notes/record-keys.md) explains |
| Dates | moments in UTC; the time zone in which a date was written is stored nowhere |
| References | a table refers to a user only by the UUID, never by a username or an email, and no foreign key ties the tables of two functions |
| Names | in lowercase, singular and always quoted, by Hibernate through `globally_quoted_identifiers` and in SQL with the quotes of the DBMS, so that `user` is a valid name |
| Types | those that every DBMS of the project accepts; no feature of a single DBMS |
| Schema | `schema-mysql.sql` and `schema-postgresql.sql` in `user/database` and `note/database`; Hibernate only validates. Migrations come with Flyway in 02 |
| Mapped classes | each storage has its own, such as `JPANote`, and converts to the domain and back; `@Column` states `unique`, `nullable` and `length` as the schema does |
| Username | unique in lowercase, which the application computes with `Locale.ROOT`; the typed form is for display |

The data are checked on every layer, each for its own purpose: the form or the request shows the error at its field, the types protect the services and the storage, and the constraints of the schema protect against a row written past the application. Each rule is written once, in the constructor of its value.

Three later moves stay easy: to another DBMS, to an identity provider such as Keycloak, and to OAuth 2.0 / OpenID Connect. Sign-in data are therefore kept apart from the data of the application: `User` holds no hash, a session identifies the user by the UUID and never by the username, and the name to show comes from the database. The user schema of Spring Security is the reference for users and roles, and a deviation from it has a recorded reason. The plans for accounts are in [docs/notes/identity-providers.md](docs/notes/identity-providers.md) and [docs/notes/user-data.md](docs/notes/user-data.md).

## Access to a note and simultaneous changes

- A note keeps its creator, who never changes and is its owner as well until notes can be handed over in 16. Only the owner deletes a note, in every stage and through every interface.
- Later a role, for reading or for reading and editing, and a link give access to others; the wider one applies. Access for deleting is never given. The whole model is in [ADR 0001](docs/adr/0001-evolution-in-stages.md).
- A note of another user is answered like one that does not exist.
- Every change is weighed by what happens when the data have changed since the client saw them. A save from an outdated page leaves the newer text as it is, and the typed text becomes a note of its own.
- A text that the user typed is never lost silently, and the user is never asked to choose a version or to merge texts. The interface is quiet: no windows, no questions and no word about versions.
- Changes of any data are to be recorded later with the user and the client that made them, never with a secret: a history of a note, and a separate record for the other data. The rules are in ADR 0001.

## The interfaces

The pages and the REST API stand over the same services, and later ones, such as GraphQL, will too.

**Pages** are built on the server with Thymeleaf in the way of the Spring PetClinic; the details are in [docs/conventions.md](docs/conventions.md#the-web-as-in-the-spring-petclinic). A template takes no decision of the application, and every form is bound to its own form object, even if the object has no fields.

**The REST API** follows the Spring PetClinic REST: HTTP Basic without a session, errors as `ProblemDetail`, records of its own for the requests and the answers, a description with OpenAPI at `/api/docs`. Its addresses begin with `/api`, ready for Spring Cloud Gateway in 45. From 03 on it grows only by addition.

- A service returns data and nothing fitted to a screen, and an entity never goes into an answer.
- The paths divide after the service: a client with a need of its own gets a model of its own, in the stage that brings the client. An own client may get one fitted to its task, while clients of others share one public, general and stable model. A model says what is shown, never what is allowed.

The reasons are in [docs/notes/model-driven-ui.md](docs/notes/model-driven-ui.md).

## Errors and messages

The options are in [docs/notes/errors-and-exceptions.md](docs/notes/errors-and-exceptions.md).

- Each kind of refusal is an exception of its own, whose name says what has happened: `ValidationException` in `core/exception` when a value breaks a rule, `UsernameTakenException` beside the service when the state does not allow the action. It knows no status of HTTP and no text for the user, and never holds a secret.
- A service returns a value in place of an exception where the work goes on after the answer: an outdated edit becomes a separate note, and `UpdateNoteService` answers with this note; what is missing is an empty `Optional`. The question that decides: does the caller go on, or does it stop?
- Each interface translates the refusals at its own edge: `FieldValidator` a broken rule of a form, a controller a taken username, and for the API `RESTExceptionHandler` and `UserRESTExceptionHandler`. Nothing in between catches an exception only to pass it on.
- A mistake in the code stays an exception of the JDK, such as `NullPointerException`, and is never shown to the user as an error of the input.
- A common ancestor such as `DomainException`, further constructors and a list of errors are added with the first code that needs them.
- A message contains the data it is about, such as `Username Bob is already taken`, and never names a cause that the application only guesses: a false explanation is worse than a general error, because it misleads the user and hides the real problem.

## Passwords and security

- The goal is that the password of a user never passes through an API: it is typed only on the page of the one who keeps it, and an API accepts only tokens. The first version of the API departs from this on purpose, with HTTP Basic and with the password in the body of a sign-up and of a change of the password, only locally or over HTTPS, until 39 or earlier. The reasons are in [docs/notes/passwords-and-apis.md](docs/notes/passwords-and-apis.md).
- A client of the project is no exception: it opens the sign-in in the browser, as RFC 8252 requires.
- Level 1 of OWASP ASVS 5.0.0 binds every function from the stage that adds it; 01 closes its gaps after the minimum viable product and before the application is reachable from the internet. Level 2 binds the identity provider from 39.
- A secret is never written into a log, an exception or a record of changes.

## Ready for what comes later

Later stages add interfaces, clients on other platforms, storages, brokers and a reactive stack, and some are not named yet: GraphQL, Apache Kafka and RabbitMQ, Amazon Web Services, clients in React, on Android and iOS, in Flutter or Kotlin Multiplatform; naming a technology here does not add it to the plan. The readiness lies in the boundaries above and never in code written in advance: the code that serves one technology, such as events for a broker or reactive types, is written in the stage that needs it. Every decision is weighed by whether it makes a later integration harder.

## Not reached yet

| Place | What is missing |
|---|---|
| `core/web/thymeleaf` | the layout, the texts and the open addresses in `SecurityConfiguration` name pages of both functions |
| `note/listener/spring` | the only place of the code where a function knows another one |
| the test fixtures of `note/service/spring` | they depend on `user`, because `TestNoteCreators` signs up a user, although no foreign key asks for one; the rules of ArchUnit do not look at fixtures. The remedy is the first step of [the extreme form](docs/notes/architectural-approaches.md#every-approach-in-its-extreme-form-the-tests-included) |

These are the places where the structure departs from the foundation. Mistakes that were found and questions that wait for a decision are in the open questions of [01-monolith/README.md](01-monolith/README.md#open-questions).
