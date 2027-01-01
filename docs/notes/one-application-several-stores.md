# One application over several stores

The application should run on PostgreSQL, MySQL or MongoDB, with the store chosen by configuration, and behave identically on each. This note states the requirements, explains what can be shared between Spring Data JPA and Spring Data MongoDB and what cannot, describes a possible architecture, and says at which moment the store can be chosen. The annotations themselves are compared in [data-annotations.md](data-annotations.md).

The results marked "tried" were observed on 15 December 2026 in a separate application with Spring Boot 4.2.0, on PostgreSQL 18 and MongoDB 8.0: two classes, a note and its owner, with the annotations of both technologies, and a repository for each that extends `ListCrudRepository`. The results of the trial of the architecture, made on 16 and 17 December 2026 on a copy of 01 with PostgreSQL 18 and MySQL 9.7, are in [What the trial showed](#what-the-trial-showed).

## Requirements

- The technologies are Spring Boot, Spring MVC, Spring Data and Spring Security; Thymeleaf and a REST API; JPA with Hibernate, and JDBC; PostgreSQL, MySQL and MongoDB; validation and null safety.
- The application works identically with every combination of them, and its architecture guarantees this, not its tests.
- A user has a UUID, a username and a password; a note has a UUID and a content.
- There are a date of creation and a date of the last change, in universal time that depends on neither a device nor a location.
- A note keeps its creator. An owner is added later, so that the note can be handed over, and the creator stays recorded after that.

All of these requirements are met in `01-monolith`. Decided are the separation of the domain from JPA, the UUID as the only key in every store, which [record-keys.md](record-keys.md) describes, the fields of the model, the creator as the owner for now, the dates in UTC, the values of the fields given by the shared code, and the check of the data on every layer. The storage port with its adapters for JPA, JDBC and MongoDB is built in 01; the technology is chosen when the application is built, by its starting point, and PostgreSQL or MySQL at the start, MySQL by default; the rest is to be decided after the options have been considered.

## One class with both sets of annotations

The documentation of Spring Data allows it: "Using multiple persistence technology-specific annotations on the same domain type is possible and enables reuse of domain types across multiple persistence technologies." With one store switched on, the same class and the same repository worked on either (tried). The limits appear as soon as the model is more than a set of fields:

| What | PostgreSQL through JPA | MongoDB |
|---|---|---|
| both `@Version` on one field | the application does not start: the field "needs to use jakarta.persistence.Version" (tried) | works (tried) |
| only `@Version` of Jakarta | works (tried) | no protection: an outdated save replaced the newer text (tried) |
| the owner as `@ManyToOne` | a reference to the row of the user | the whole user is copied into the note, the hash of the password included (tried) |
| a renamed owner, seen through a note | the new name (tried) | the old name, and a search by the new one finds nothing (tried) |
| a key that the DBMS generates as a number | yes | no, an identifier is generated as an `ObjectId` or assigned by the application |

The first two rows decide: no single annotated class protects a note from a lost change in both stores. The third one would be a leak of secrets into every note. `@DBRef` of Spring Data MongoDB keeps a reference instead of a copy, but it is one more annotation on the shared class and loads the owner by a separate query.

A shared class also ties the domain to both technologies at once: a change for one store touches the other.

## One repository

A repository that extends a common interface, such as `ListCrudRepository`, is implemented by Spring Data for the store that is switched on, and methods with derived names, such as `findByOwnerId`, worked in both (tried). It stops working when:

- both stores are switched on: both modules claim the interface, and the application does not start, because two beans have one name (tried). The documentation calls such a case "undefined behavior" and separates the repositories by packages;
- a method needs `@Query`, because JPQL and the query language of MongoDB differ;
- the interface extends `JpaRepository`, which MongoDB does not have.

## What can be shared

The part above the storage: the domain, the services and the interface through which they reach the storage. Everything that a technology reads belongs to its adapter.

```
controller ──> service ──> storage port <── adapter for JPA      ──> PostgreSQL, MySQL
                              │         <── adapter for MongoDB  ──> MongoDB
                              └── domain: a note and a user without annotations of a store
```

| Part | Number |
|---|---|
| domain, services, controllers, pages, API | one |
| the storage port | one, with one contract test |
| mapped classes, repositories, schema or indexes | one set for each technology |

Two DBMS of one technology need no second model: PostgreSQL and MySQL share the mapped classes and differ by the schema and the driver, as in 01. Spring Data JDBC needs one more difference, converters for MySQL, which [What the trial showed](#what-the-trial-showed) describes.

A contract test runs the same cases against every adapter, such as an outdated save, two saves with one version at the same moment, of which exactly one is written, a save to a deleted record, a taken identifier, a save without a change and the notes of one owner. A decision of the shared code, such as the copy of a note saved from an outdated page, is tested once at the service. It shows a difference but does not prevent one, so by itself it does not meet the requirement; the next section describes an architecture that leaves less to differ.

## Identical behaviour by architecture

It is decided that the domain is separated from every store. The options were:

| | One class for every store | The JPA entity is the domain | A separate domain |
|---|---|---|---|
| Annotations of a store | all of them in `User` and `Note` | those of JPA in `User` and `Note`; JDBC and MongoDB convert to classes of their own | none in the domain; each technology has mapped classes |
| A change without an explicit save | depends on the store | written with JPA, lost with JDBC and MongoDB | lost in every store alike |
| An object read from the store | made without the constructor by Hibernate | the same | made through the constructor |
| A lazy association | possible | avoided if the note holds only a UUID | impossible, because the note holds only a UUID |
| Identity is guaranteed by | nothing: the application does not start with both `@Version` (tried) | the care of the developer | the architecture |
| Code | least | more | most |

An example of the lazy association: `note.getOwner()` returns a proxy that knows only the key of the user. `note.getOwner().getUsername()` then runs one more query inside a transaction and throws `LazyInitializationException` in a controller or a template, because `spring.jpa.open-in-view` is `false`, while an adapter for JDBC would have read the user at once and the same line would work.

The rest of this section is a proposal, of which the trial has tried what concerns JPA and JDBC. Its idea is that a store is left no decision in which it could behave in its own way: shared code decides, and an adapter only writes and reads finished data.

| Means | What it ensures |
|---|---|
| shared code creates the UUID, takes one moment for the dates and truncates it to milliseconds, normalizes the username, checks the rights, compares the version that the client has seen and does not save a text that has not changed | nothing that can be computed before the store depends on it, and the version grows alike, although Spring Data JDBC and MongoDB increase it at every save and Hibernate only at a change |
| the creation in the port calls an explicit insert of its library — `persist` in JPA, `insert` in Spring Data JDBC and MongoDB — rather than `save`; to be considered: the names of these methods are given from memory and are to be checked | no store guesses whether a record is new by its own rule, the version need not be empty until the insert, and a taken key never overwrites a record |
| a method of the domain that changes data takes the moment as a parameter, the version in the domain has no setter, and the change in the port takes the expected version as a parameter | the date of the last change cannot be forgotten, and only the store increases the version |
| the port checks an object before it is written, as the next section describes | an invalid value reaches no store |
| a narrow port, whose operations are listed below | queries, lazy loading and the automatic saving of Hibernate stay inside the adapter |
| the outcomes of an operation are an `enum`, handled by a `switch` expression without `default`; a `sealed` type is needed only when an outcome carries data | the compiler makes the pages and the API handle every outcome |
| the domain and the services are a Gradle module without JPA, JDBC and MongoDB among its dependencies | code that goes past the port does not compile |
| JSpecify with a checker in the build, such as NullAway | `null` is checked by the build and not only by the editor |

The present code of 01 differs from this in several places: the list of notes has no stated order, and the content has no rule of its own, although PostgreSQL cannot store the character with the code zero.

An outdated save can be refused in the same way in every store, by one update with a condition instead of reading the record and saving it:

```sql
update "note" set "content" = ?, "version" = "version" + 1 where "uuid" = ? and "version" = ?
```

One changed row means that the note was saved, none that it has been changed or deleted in the meantime. The statement suits JPA and JDBC, and MongoDB has an update with a condition as well. It also avoids a mistake of JPA that causes no error: a version set on an entity that was just read is ignored, and the newer text is overwritten (tried).

The objects of the domain do not change after they are created: a changed note is a new object that has to be saved explicitly, as `Entity.with` and `Note.withContent` do.

The port needs these operations for what 01 does:

| User | Note |
|---|---|
| create | create |
| find by the UUID | find by the UUID |
| find by the lowercase form of the username | find all notes of a creator by the date of creation |
| tell whether a username is taken | change, if the version matches |

Creating never overwrites a stored record, and changing is refused when the record has changed in the meantime. Changing a user and deleting come with the functions that need them.

Three of the fields described below serve this directly:

- the UUID of the creator, and later of the owner, in the note instead of a reference to the user, so that no store copies the hash of the password into it;
- a version, because two changes can fall into the same millisecond and the clocks of several servers differ, so a date cannot protect against a lost change;
- the lowercase form of the username, as in 01, so that uniqueness does not depend on the collation.

The application relies on the features of a store and of the library of an adapter as little as possible, and the architecture rather than the adapters reduces the differences between the implementations. Three guarantees remain with the store, the last two because they concern requests that overlap, which only the store sees:

1. a value is kept and returned unchanged;
2. the uniqueness of a value, such as the key and the lowercase form of the username, through a unique index;
3. the replacement only of the expected version, through an atomic write of one record with a condition. This is what a store must offer, rather than an annotation of a version, as [versions-and-timestamps.md](versions-and-timestamps.md#a-store-without-a-version) explains; the adapter uses the `@Version` of its library where there is one, because the library is tested itself, and writes the condition only where there is none.

Every other feature of a store is taken over by the application:

| Feature of a store | Taken over by | State |
|---|---|---|
| generating the key | the UUID given by the application | done |
| the time of the DBMS, default values and triggers | the values given by the service | decided |
| the precision of dates | the moment truncated to milliseconds by the service | decided |
| comparing strings and case, the collation | the lowercase form of the username computed by the application | done |
| characters that a store rejects and the limits of the length of a text | rules of the domain, checked by the port before the write | open in 01 |
| `not null`, lengths and foreign keys, which MongoDB does not have | the check of the port before the write; the schema stays a safety net rather than a part of the behaviour | decided |
| cascading deletes | explicit deletion by the application, without `on delete cascade` | recommended in 01 |
| the order of rows | an explicit order by the date of creation | proposed |
| transactions and their isolation: the default levels differ between PostgreSQL and MySQL, PostgreSQL accepts no further statement in a transaction that has failed, and MongoDB needs a replica set for a transaction over several documents | one write of one record in every operation of the port, so no decision of the application depends on a transaction over several records; a check before the write only prepares a clear answer, while guarantees 2 and 3 do not depend on the level of isolation; to be considered: the deletion of a user together with their notes in one transaction, recommended in 01, and the transaction around two records described in [What the trial showed](#what-the-trial-showed) contradict this, so a transaction over several records may have to be an exception that is checked in every store rather than excluded | proposed |

All of this is still to be checked, each guarantee and each row in every store of the project, before the port is decided: whether PostgreSQL, MySQL and MongoDB offer the three guarantees alike, whether the application indeed takes over every row, and whether a row is missing. The statement about the levels of isolation comes from memory and is to be checked against the documentation of the versions in use; that MongoDB needs a replica set for transactions was checked in its documentation on 18 December 2026. The compiler also cannot see that an adapter confuses two fields or omits a condition, so a small test of each adapter is still needed as a check of its few lines: whether the condition works and whether the values are kept unchanged, as the converters of Spring Data JDBC on MySQL showed. The cost is a set of mapped classes for each technology and their conversion to the domain and back.

## What the structure guarantees and what it does not

The modules of 01 were reviewed on 18 December 2026 for the direction of their dependencies and for how far reliability rests on the structure rather than on tests. Every dependency points to `core`, at the build and at the start, there is no circle between modules or packages, and no critical mistake was found. Only sign-up, sign-in, the creation and the list of notes have been tried, the creation of a note by tests alone.

| Guarantee | Held by |
|---|---|
| a service cannot use JPA, JDBC or MongoDB | the compiler: the libraries are not among the dependencies of `core` |
| a note holds only a text that every store keeps unchanged | the compiler and the constructor of `NoteContent` |
| the identifiers of a note and of a user are not swapped, nor is a password stored in place of its hash | the compiler: each has a type of its own |
| nobody uses the classes of an adapter directly | the compiler: they are visible only in their package |
| a taken username cannot be left without an answer | the compiler: a `switch` over an `enum` without `default` |
| a changed object is not saved by itself | the fields of `User` and `Note` do not change |
| an invalid username reaches no service and no store | the compiler and the constructor: they take a `Username`, which cannot be created with an invalid value |
| the UUID and the lowercase form of the username are equal in every store | `core` computes them |

The following still rests on tests or on care:

| Weak point | What can happen | What would move it into the structure |
|---|---|---|
| the list of notes has no order | the stores may return it differently | an order by the date of creation, possible since the dates exist |
| `null` is checked only by the editor | a mistake gets into the build | a check in the build, such as NullAway |
| no `@Transactional` may surround the creation of a user | PostgreSQL would answer a taken username with an error | an adapter that refuses to work inside a foreign transaction |
| a page could call `CreateUserStorage` past the service | the rules of the service would be passed by | impossible since 25 December 2026: the interface stands in `user/storage`, on which the pages do not depend, so the call does not compile |
| a service returned a `User` together with the hash of the password | the REST API could have exposed the hash by mistake | corrected on 25 December 2026: `User` holds no hash |
| the names of columns in JDBC | a wrong one fails only at the query, while JPA checks the names at the start | stays with the tests |
| the unique index of MongoDB | without its setting equal usernames are stored silently | stays with the tests |

Two parts of the architecture are untried, and a serious mistake is possible only there:

- **The change of a note with the expected version.** Done on 25 December 2026 with the `@Version` of each library, without a query of the project. In JPA the adapter saves a detached object that carries the version, which Hibernate compares with the stored one when it merges. The same tests pass in all five combinations: an outdated note, a missing one, and two changes at the same moment, of which one is stored in each of 20 attempts. Two differences are left that no caller can meet: Hibernate does not write a note in which nothing has changed, not even its date, and MongoDB replaces the whole document, while JPA and JDBC never write the creator and the date of creation again; `Note` offers no way to change either.
- **An action on several records**, such as deleting a user with their notes. One operation of the storage changes one record, and nothing joins several of them, so a failure in the middle would leave a part of the data. MongoDB has no foreign keys either, and its documentation says that "standalone deployments do not support transactions", while the server of 01 is a standalone one, in the local container as well as in the command of the `README.md`. A common transaction would therefore need a replica set. To be decided before step 9.4 of 01.

Accepted compromises: a new field changes `core`, three adapters and two schemas, as the dates have shown. `core` depends on no framework since 25 December 2026. The `UserDetailsService`, an adapter of sign-in, left `core` on 25 December 2026 for the module `spring-security`, now `user/security/spring`, which the pages and the REST API share until sign-in moves to `auth-server` in 46. The structure is reviewed again with the REST API, the second interface over the same services. Its comparison with the main architectural approaches and its evaluation are in [architectural-approaches.md](architectural-approaches.md).

### Proposed improvements

The structure needs no larger change: more modules or layers would only add code. The proposals move into the structure what now rests on care, in the order of their use. None of them is decided. A fourth one, a class for each service in place of an interface with a single implementation, was tried and rejected on 23 December 2026: it saves code, but classes are to depend on interfaces, and every service is to be built alike.

| | Proposal | What it gives | Price |
|---|---|---|---|
| 1 | a rule for the content of a note in `core`, a value object like `Username`: no character with the code zero and a maximum length that every store accepts | removes the only known difference between the stores | small; the length has to be chosen |
| 2 | a check of `null` in the build, such as NullAway; planned for 02 | the compiler finds a whole class of mistakes; the packages are `@NullMarked` already | a dependency of the build and perhaps corrections of the code |
| 3 | an adapter that refuses to work inside a foreign transaction | a `@Transactional` added to a service by mistake fails at once and in every store, not only in PostgreSQL with a taken username | small, but an action on several records will need an exception |

Recommended first is the rule of the content, before notes are created on a page. The tightest limit of its length is set by MongoDB, whose document may take [16 mebibytes](https://www.mongodb.com/docs/manual/reference/limits/) with all its fields, counted in bytes rather than characters.

Types of their own for the username and the hash, put off to 79 at that time, and modules by function, put off to the stage of Spring Modulith, were both made in 01 since. Not recommended now is a common transaction prepared in advance, whose form only the deletion of an account will show.

## Checks on every layer

It is decided that every layer checks the data for its own purpose and does not rely on the one before it. Each rule is written once, in the constructor of a value object, such as `Username`, and the layers only use the object, because copies of a rule would diverge in time.

| Layer | What it checks | Purpose |
|---|---|---|
| form and REST API | the data of the request | every error at once, with a clear message |
| service | the parameters of the method | the rules hold for every interface |
| domain | required values are not `null` | no note exists without a creator |
| storage port | the whole object before it is written | the last check of the rules, the same for every store |
| store | `not null`, uniqueness and length | protection against writing past the application and against requests that overlap |

The port takes the place of Hibernate, which checks the entity before it is written in the present code and no longer sees the domain once it is separated. The options for this last check were:

| Option | Weakness |
|---|---|
| the form and the service are enough | a check forgotten in a new service lets wrong data through |
| the port checks, taken until 24 December 2026 | a wrong object can exist in memory until it is written |
| **the constructor of a value object checks**, taken | a form needs all errors at once with their messages, so the rules would be written twice; the shared annotation removes this |
| each adapter checks | a new adapter can lack the check |

- The adapters have no checks of the content of their own, because they receive objects that are already valid.
- Only the store finally guarantees a unique username, because two requests at the same moment can both pass the check of the service.
- The rules of a password concern the form and the service. Only its hash goes further, and they do not apply to it.
- MongoDB has no such schema in this application, so its store guards only the uniqueness through an index, and the value objects guard the rest.
- A username is checked twice at sign-up, by the form and by its constructor, which costs little next to the hashing of the password and the access to the store.

The check was declared on the interface of the port, with `@Validated` on the interface and `@Valid` on the parameter, until 24 December 2026. It worked for every adapter that is a bean, but neither for an adapter created by hand nor where `@Validated` was forgotten. The value objects replaced it: an entity made of them holds nothing invalid that the port could stop.

## A contract for the types of the fields

Every DBMS knows types of its own, so one value stands in different columns:

| Value | PostgreSQL | MySQL | MongoDB |
|---|---|---|---|
| identifier | `uuid` | `binary(16)` | a UUID |
| date | `timestamp(3) with time zone` | `datetime(3)` | a date with milliseconds |
| content of a note | `text` | `longtext` | a text |

The author asked on 24 December 2026 whether value objects can settle this in one place. The types of the columns cannot be gathered in `core`, which would then know the stores again. What can be common is a contract, recommended and not decided: every field of the model gives itself in one of three plain forms, and each storage turns each form into its columns in one place.

| Form | Fields |
|---|---|
| text | the identifiers, the username, the hash of the password, the content of a note |
| moment, an `Instant` | the dates |
| number, a `long` | the version |

A new field then needs no thought about types, and a new DBMS needs one set of conversions rather than a change of every mapped class. The four converters of `MySQLJDBCConfiguration`, for a UUID and a date, are the beginning of it. Not known yet, and to be tried: how short this becomes in JPA, where the converters of the standard are not expected to apply to a key and a version, and how an identifier, which is a text by its form, is told from other texts when its column is a `uuid`.

## The fields of the model

Most tables have a common set of fields by default: a unique identifier, the date of creation, the date of the last change and a version. A departure has a reason, such as a record that is created once and never changes, like an event of a history, which needs neither a version nor a date of the last change.

| Field | User | Note | Changes |
|---|---|---|---|
| unique identifier, at present a UUID | yes | yes | never |
| date of creation | yes | yes | never |
| date of the last change | yes | yes | with every real change |
| version | yes | yes | with every change |
| username and its lowercase form | yes | – | when the user changes the username |
| hash of the password | yes | – | when the user changes the password |
| content | – | yes | when the note is edited |
| creator, the UUID of a user | – | yes | never |

- The date of the last change equals the date of creation at first, so it is never empty. A sign-in or a view of a note is not a change, nor is a save of an unchanged text.
- The UUID, the creator and the dates are given by the shared code, as decided in ADR 0001, and the adapter only stores them; the version is a value of the domain over a number, which only the store increases, as [versions-and-timestamps.md](versions-and-timestamps.md#without-a-version) explains.
- The version of a user prevents a loss that nobody would notice: a change of the username that has read the record before a change of the password would otherwise write the old hash back.
- All fields are added in 01, while the databases hold only test data, because a date of creation cannot be found out later for records that already exist. Without the number `id` an empty version also tells a new record from a stored one, so that Spring Data JPA inserts it without reading it first (tried).

The code has all of this.

## The creator and the owner

A note has one field, the creator, who is its owner as well: only the creator reads, edits and deletes the note. The creator is set when the note is created and never changes. A separate owner comes with the handover of a note:

| | Creator | Owner |
|---|---|---|
| Meaning | who created the note | to whom it belongs now |
| Changes | never | when the note is handed over |
| Appears | from the start | later, with the handover |
| Gives the rights to the note | until there is an owner | from then on |

Both fields from the start were rejected, because they would be equal until the first handover. The owner is then filled with the creator in every existing note, which is exact because no note has been handed over yet. The question who controls a note is best answered in one place of the shared code, so that the owner changes this rule and the query for the notes of a user, but neither the pages nor the API. For this the actions have to take the one who asks and not a `NoteCreatorId`, as they do now; the options are in [architectural-approaches.md](architectural-approaches.md#the-structure-checked-by-lists).

That the creator never changes is best ensured by the structure: the domain offers no way to change it, the adapter does not write it when a note is changed, and the column of JPA is mapped with `updatable = false`, as it is now.

The domain holds the UUID of the creator, and since 25 December 2026 each storage keeps the same plain UUID. Before, each technology kept the reference in the way natural to it, as [spring-data-storages.md](spring-data-storages.md#the-reference-from-a-note-to-its-creator) describes.

Open is what a note keeps when its creator deletes the account after the note was handed over: no creator, or the UUID of a user who no longer exists.

## Dates in universal time

Every date is a moment in UTC. The time zone in which a record was written is stored nowhere and cannot be found out; a time zone appears only when a page shows a date in the local time of its reader.

| Where | Type |
|---|---|
| Java | `Instant`, truncated to milliseconds, the precision of MongoDB |
| PostgreSQL | `timestamp(3) with time zone`, which despite its name converts to UTC and stores no time zone |
| MySQL | `datetime(3)`, holding UTC; without the number the type keeps whole seconds and rounds |
| MongoDB | `Date`, the number of milliseconds since 1970-01-01T00:00:00Z |
| REST API | ISO 8601 with `Z`, such as `2026-12-16T10:15:30.123Z` |

The rule of the whole application is one line: **UTC everywhere inside, local time only on the page that shows a date to its reader.**

Only one of the five combinations needs code for it, MySQL with Spring Data JDBC. `datetime` of MySQL keeps the reading of a clock and not a moment, so whoever writes and reads it has to know that it holds UTC:

- **Hibernate** knows it by itself: it passes the driver a calendar in UTC with every date (`TimestampUtcAsJdbcTimestampJdbcType` of Hibernate 7.4.15).
- **Spring Data JDBC** does not: its documentation says that its default converters "rely on system-default timezone settings" and that a converter of the application replaces them. The adapter therefore declares two, of an `Instant` to a `LocalDateTime` in UTC and back, in a bean `JdbcCustomConversions`. The documentation of the driver asks for the same, not to pass a moment to a type that is none.

What each way does was tried on 19 December 2026 with MySQL 9.7 and Connector/J 26.10.0: five dates were written in the time zone of Jerusalem and read in those of Jerusalem and New York, with the setting `connectionTimeZone=UTC` of the driver and without it.

| | Setting | Stored | Read |
|---|---|---|---|
| JPA | with or without | UTC | right |
| JDBC with the converters | with or without | UTC | right |
| JDBC without them | without | local time | right in the same time zone, shifted by 6 to 7 hours in the other |
| JDBC without them | with | UTC | shifted in both |

The converters are therefore needed, and the setting, which was planned before, is left out, because it changes nothing while they are there. It would matter only to a query that passes a `java.sql.Timestamp` to the driver past Hibernate and Spring Data; there is none.

The third row is the dangerous one: a test that writes and reads in one time zone passes although the stored date is wrong. `datesDoNotDependOnTheTimeZone` therefore reads one date in two time zones. Without the converters it fails whether the JVM runs in UTC, Jerusalem, Tokyo or New York, and no other test does (tried).

The types were chosen in an earlier trial, on 16 December 2026. A local date and time without a zone failed in both DBMS: JPA shifted by an hour a date that fell into the hour skipped when summer time begins in Jerusalem. The `bigint` was not taken, because the usual types are exact as well, and they can be read in the console and in reports. `timestamp` of MySQL, its only type for a moment, was not taken, because it ends on 19 January 2038 and is converted by the time zone of the session.

The time comes from the clock of the server and never from the client. The zones of several servers do not matter, but their clocks differ, usually by milliseconds while they are synchronised. Two notes created at almost the same moment on different servers may therefore stand in the list in the other order, and a date of the last change is never set earlier than the one before it, which `Entity` guarantees since 27 December 2026: it keeps the earlier date if the clock is behind. No text is lost, because the version and not the date decides which save is outdated.

A browser does not send its time zone with a request, so a page gives the time in UTC in a `<time>` element, and a few lines of JavaScript can show it in the local time of the reader.

## What can be built when

No technical obstacle is known, but the parts depend on different decisions, a part of which has been made:

| Part | Depends on the architecture | What has to be decided first |
|---|---|---|
| the creator of a note, the dates and the version | no | nothing: they are built |
| the UUID as the only key instead of the number `id` that the DBMS generates | no | nothing: it is built, as [record-keys.md](record-keys.md) describes |
| the REST API | no, it stands over the same services | nothing new: it starts with HTTP Basic, and each function comes to it together with the page |
| the storage port, the domain without JPA, the adapters for JDBC and MongoDB | yes | nothing for creating, reading and changing, which are built; an action on several records is open |

The first two concern the fields of the model. They were built before the creation of a note, step 5.2 of 01, because the creation is built on them.

All of them belong to 01. Bringing the architecture in stages right after 01 was rejected: 01 would have stayed what a junior writes first, but a part of its services would have been rewritten.

The application would then start in five combinations, with the pages and the API in each of them: JPA or JDBC with PostgreSQL or MySQL, and MongoDB. The proposed order of work is:

1. a trial on a copy outside the repository: the domain with the decided fields, the port with its check and three adapters, tried with the same actions in all five combinations — sign-up, a taken username, the creation, the list and the change of a note, and a save with an outdated version;
2. the domain with its new fields, the port and the adapter for JPA, for what already works: sign-up, sign-in and the list of notes;
3. the adapter for JDBC;
4. the adapter for MongoDB;
5. the REST API for the list of notes;
6. the creation, the viewing and the editing of a note, each at once on the pages, in the API and in every adapter.

The adapters come before the new functions, because they have few operations now, and a difference between the stores shows itself on little code.

The trial is divided into parts, each of which ends with something that works. Parts 1 and 2 were done on the copy. Part 3 was made at once in 01, where the same tests and the application itself passed in all five combinations on 18 December 2026; the check of the table of features in part 4 is still to be done:

| Part | What is built | What it shows |
|---|---|---|
| 1 | `User` and `Note` without annotations of a store, the port with its check, the adapter for JPA on PostgreSQL and MySQL | whether the arrangement works and how much code the conversion takes |
| 2 | the adapter for JDBC | whether it behaves alike on PostgreSQL and MySQL |
| 3 | the adapter for MongoDB | the same without a schema and foreign keys |
| 4 | the same actions in all five combinations, and a check of every row of the table of the features of a store in [Identical behaviour by architecture](#identical-behaviour-by-architecture) | where the behaviour differs, whether every store gives the three guarantees alike, and whether the application indeed takes over every other feature |

The names of the classes in the trial are temporary, and the databases run in containers of their own.

### What the trial showed

Part 1 was made on 16 December 2026 on a copy of 01, part 2 on 17 December 2026 on the same copy. The technology is selected by a profile, `jpa` or `jdbc`, next to the profile of the DBMS, and the repositories of the other technology are switched off by a setting in the file of its profile. The same tests passed in the four combinations of PostgreSQL or MySQL with JPA or Spring Data JDBC, in the time zone of Tokyo, and the application itself was started in each of them: sign-up, a taken and a wrong username, sign-in and the list of notes worked alike. The domain, the port, the services and the pages did not change for JDBC.

| Question | Result |
|---|---|
| does the port stop a wrong username written past the service | yes, as described in [Checks on every layer](#checks-on-every-layer) |
| two users with one username at the same moment | one is created, the other is reported as taken, in each of 20 attempts |
| two changes of one note at the same moment | one is written, the other is reported as outdated, in each of 20 attempts |
| a second note with a UUID that is taken | reported as existing, and the stored note stays as it was |
| dates | in UTC in the tables of both DBMS while the application ran in the time zone of Tokyo |
| the cost of the separation | about 270 lines in seven files for the adapter for JPA, about 350 lines in nine files for the adapter for JDBC |

Three further results matter for the decision:

- **The DBMS differed in one case.** PostgreSQL rejected a text with the character with the code zero and MySQL stored it. A rule on the content in the domain, which the port checks, made both reject it in the same way. Whether the rule is taken is an open question of 01.
- **A transaction belongs to an operation of the port and not to a method of the service.** When the unique index refuses a username, the adapter asks whether the username is taken before it names this as the cause, and PostgreSQL accepts no further query in a transaction that has failed. An action that has to write two records together will need a transaction around both, and how the port offers it is open.
- **An `enum` is enough for the outcomes**, because the compiler requires a `switch` expression to handle every value of it as well.

Part 2 added three more:

- **Spring Data JDBC does not work on MySQL by itself.** It writes a UUID as text, which does not fit into `binary(16)`, and reads a `datetime` in the time zone of the JVM: the dates were written right and read shifted by nine hours. Hibernate handles both by itself, and Spring Data JDBC on PostgreSQL needs nothing. The adapter for JDBC therefore declares its own `JdbcCustomConversions` for MySQL, in 01 in `MySQLJDBCConfiguration` of the module `spring-storage/jdbc`, switched on by the profile of MySQL, with converters of a UUID to 16 bytes and of an `Instant` to a `LocalDateTime` in UTC, and back. This is custom bean configuration, needed because no setting solves it; Spring Boot backs off from its own bean, which carries `@ConditionalOnMissingBean` in version 4.2.0, and `JdbcCustomConversions.of` keeps the converters of the dialect.
- **A change with an expected version needs no query of its own in Spring Data JDBC.** Saving a mapped class whose version is the expected one updates the row only where the version matches, writes the version increased by one and otherwise throws `OptimisticLockingFailureException`, which the adapter reports as outdated. So the adapter has no SQL with the quotes of one DBMS. That the creator does not change is ensured by `@InsertOnlyProperty`, the counterpart of `updatable = false` in JPA.
- **The setting of the time zone of MySQL is not needed**, as the section on [dates](#dates-in-universal-time) describes.

The Gradle module that keeps JPA out of the domain and the services, and the check of `null` in the build, have not been tried, on the copy; 01 has the module now, and NullAway was tried later, as [Architectural approaches](architectural-approaches.md) says, and comes in 02.

## When the store is chosen

| Moment | Possible | How |
|---|---|---|
| building | yes, taken for the technology | a starting point for each technology puts in one adapter, so Spring Boot configures only that one |
| deployment or start | yes, taken for PostgreSQL or MySQL, with MySQL by default | both drivers are in the build, and a profile selects the connection; a choice of the technology at the start was tried and needs the auto-configuration of every other one to be switched off |
| while the application runs | not recommended | see below |

If every technology were in one build, Spring would create only the beans of the chosen profile at the start, so the other store would need no server. The auto-configuration of the other technology would have to be switched off as well, because an application with JPA on the classpath and without a database does not start. Spring Boot has `spring.data.jpa.repositories.enabled=false` and `spring.data.mongodb.repositories.type=none` for the repositories.

A change while the application runs is technically possible in parts. `AbstractRoutingDataSource` routes each connection to one of several databases by a key, which serves replicas or tenants of one technology and knows nothing of MongoDB. Spring Cloud can rebuild beans with `@RefreshScope`, but its documentation says that the default `HikariDataSource` "can not be refreshed". Both adapters could be created and a switch put before them. None of this solves the main difficulty: **the data stay in the old store**. Users would see no notes until the data are moved, and a change saved during the move would be lost without additional measures.

Moving to another store is therefore an operation and not a setting:

1. the data are copied into the new store, for example by a batch job;
2. the changes made in the meantime are transferred, or saving is closed for a short time;
3. the numbers and samples of both stores are compared;
4. new instances are started with the new setting and replace the old ones.

With several instances step 4 needs no interruption for reading.

### The three properties of the profiles

| Property in `application.properties` | Active | When `SPRING_PROFILES_ACTIVE` is given at the start |
|---|---|---|
| `spring.profiles.include` | always | stays, and the given profiles are added to it |
| `spring.profiles.active` | until it is replaced | is replaced as a whole |
| `spring.profiles.default` | only while no other profile is active | has no effect |

Each of them accepts several names. The profiles of `active` come after the included ones, so their settings win. What never changes therefore stands in `include` and the DBMS in `active`. Tried on 20 December 2026: with MySQL in `include` both DBMS were active after PostgreSQL had been chosen; `SPRING_PROFILES_INCLUDE=database-postgresql` left MySQL in force; and `default` never applied, because an included profile is already active. `default` is needed without Spring Boot, where a value of `active` in `web.xml` comes before the environment and cannot be replaced from outside.

### Mistakes in the choice of profiles

Spring Boot does not report a profile without a file, so a mistake shows itself only through what is missing afterwards. The second column describes the applications without the import, which 01 uses since 20 December 2026. "Tried" means a start on 20 December 2026; the other rows follow from the documentation of Spring Boot and the code and are still to be tried.

| Given at the start | What happens without a guard | Basis |
|---|---|---|
| `active` misspelt or of a DBMS that the application does not have, JPA and JDBC | the start fails, `Failed to configure a DataSource` | tried |
| the same, MongoDB | the address of Spring Boot applies: our server refuses without a password, a server without one is used silently with the database `test` | tried |
| `active` names another existing profile, such as `storage-mongodb` | as with a misspelt one, because no DBMS is chosen | reasoned |
| `active=database-mysql,database-postgresql` | the settings of the last one win, but with JDBC the converters for MySQL are active as well, so PostgreSQL may be given values of a wrong type | reasoned |
| `active=database-postgresql` with `include=database-mysql` | the same: PostgreSQL with the converters for MySQL | reasoned |
| `include=database-postgresql` alone | MySQL stays in force, although the user expects PostgreSQL | tried |
| `include` misspelt | nothing is added and nothing is reported | reasoned |
| `include` misspelt together with a correct `active` | the chosen DBMS works, the added part is silently missing | reasoned |
| `default`, right or wrong | nothing, because other profiles are always active | reasoned from a trial of `default` |

Two kinds of mistakes follow: a profile that does not exist, and existing profiles that do not belong together. Only the values are considered here; a misspelt name of the variable itself is out of scope.

| Guard | Covers | Against it |
|---|---|---|
| `spring.config.import=classpath:application-${spring.profiles.active}.properties` in every application | a missing file of `active`, with an error that names the file; every start and the tests passed (tried) | only one profile in `active`, so it breaks when the set grows; nothing for `include` and `default`; IntelliJ IDEA reports the path as a missing file, falsely, because it does not replace the placeholder, and a comment above the line suppresses the report. The import rejected on 19 December was another case: it was to replace the profiles of the fixed parts and named their files directly |
| the name of the database taken from a property that only the file of the DBMS sets, `${mongodb.database}` | a missing DBMS of MongoDB (tried) | the error speaks of the name of the database; a solution for one application only |
| the profile of MongoDB in `include` | MongoDB | the three files are no longer alike; declined |
| a list of the allowed profiles in the code | every name that is not in the list | the list changes with every new profile |
| one check at the start that every chosen profile has its file `application-<profile>.properties` | profiles that do not exist, in any property and in any number | code of the project's own; every profile needs a file, as `storage-jdbc` has one already; a profile whose settings come from outside the class path, as with Spring Cloud Config, needs another rule |
| one more rule of that check: exactly one profile `database-*` | two DBMS at once and none at all | it knows the meaning of a name; it does not hold for an application with two stores |

The import was taken into 01 on 20 December 2026 as the first step. It guards `active` only, while `SPRING_PROFILES_INCLUDE` and `SPRING_PROFILES_DEFAULT` can be given as well, and a sentence in the documentation stops nobody. Spring Boot has no setting that refuses a profile without a file: `spring.profiles.validate` checks only the characters of a name, and `spring.config.on-not-found` concerns imported files.

To be considered next, neither decided nor tried: one check in an `EnvironmentPostProcessor`, the extension point of Spring Boot that runs before the beans are created, with three rules:

1. every active profile has its file of settings;
2. exactly one profile `database-*` is active;
3. `spring.profiles.default` is not given, because it would have no effect while the user expects one.

**Profile groups, for a larger set of profiles.** The import allows one name in `active`, and a group gives one name to several profiles: with `spring.profiles.group.production=database-postgresql,database-extra` the application is started with `production`. Tried on a copy on 20 December 2026:

- the group needs a file of its own, `application-production.properties`, which may hold only a comment; without it the start stops;
- all the profiles of the group become active, and PostgreSQL was used;
- the import checks only the name of the group: `database-extra`, which has no file, was not reported.

### A storage without its tests

`UserStorageTests` and `NoteStorageTests` are abstract and run only through a subclass in a starting point, one for each DBMS. A subclass that was forgotten is not noticed: the build passes and the application starts with a storage that was never tested. This happens in two cases, a new DBMS in an existing starting point and a new starting point without any tests, for which Gradle reports only `NO-SOURCE`. The cause is that the starting points repeat one another by hand, and nothing guarantees that the repetition is complete. All five present combinations have their tests.

The identity of the combinations is guaranteed by the structure, as the [conventions of the structure](#conventions-of-the-structure) describe, and the tests only confirm it, so a forgotten subclass loses a confirmation and leaves the behaviour as it is. The options below were compared on 21 December 2026, and on 22 December the author declined all of them, because each one needs rules of the build of the project's own, while the project relies on the architecture and the structure rather than on tests and rules of the build. Recommended by the assistant and not decided: the gap is kept as a known limitation of the stage. The completeness rests on discipline, which is no protection.

| Option, declined | Covers | Against it |
|---|---|---|
| no classes to forget: the suites become ordinary classes, and Gradle runs it in every starting point once for each `spring-database:*` module among its dependencies, with the profile of that module, which also switches on its container; a starting point without such a module stops the build | both cases, because to add a DBMS is to test it | some build logic of the project's own; in the editor the test takes the default DBMS unless a profile is given; a DBMS without a container must fail rather than reach a local server |
| a test of completeness next to the suites, which Gradle runs in every starting point with the list of its `spring-database:*` modules and which demands a subclass of each suite for each | both cases | it finds the mistake of copying but leaves the copying; it does not see whether the class imports the right container |
| the same test with the list taken from the files `application-database-*.properties` | not a DBMS that works with the defaults and has no file | a file of settings is no reliable sign of a DBMS |
| a sentence in the documentation | nothing | a text stops nobody |

No option sees a driver that is added to a starting point past the modules `spring-database/*`, and all of them guard the build and not the start: `bootRun` runs no tests, so only what has passed `./gradlew build` may be released.

Other projects, whose sources were read on 21 December 2026:

- [Micrometer](https://github.com/micrometer-metrics/micrometer/blob/main/micrometer-test/src/main/java/io/micrometer/core/tck/MeterRegistryCompatibilityKit.java) has the same arrangement as 01, an abstract class of tests with a subclass in each implementation. No check of completeness was found, and one of its 22 registries, `micrometer-registry-health`, has no such subclass; whether on purpose is not known.
- [Apache Airflow](https://github.com/apache/airflow/blob/main/airflow-core/tests/unit/always/test_project_structure.py) has a test of completeness, which demands a file of tests for every module of its providers. A mistake in it once let modules without tests pass, so such a check has to be tried against the mistake that it is to find.
- [Elasticsearch](https://github.com/elastic/elasticsearch/blob/main/build-tools-internal/src/main/java/org/elasticsearch/gradle/internal/precommit/TestingConventionsCheckTask.java) checks the names and the base classes of the tests that exist, and skips a module without tests.

### Conventions of the structure

The parts of 01 are put together by conventions: names of files and profiles, the location of a class, the presence of a file in a module. Nothing guarantees that a convention is kept, neither the structure, nor a review, which is discipline as well, nor the documentation. Recommended by the assistant on 22 December 2026 and not decided: every convention is of one of two kinds. Either the behaviour depends on it, and then it is load-bearing, so that a mistake stops the start or the first request by the ordinary means of Spring, as the import of the file of the DBMS does; or the behaviour does not depend on it, and a mistake costs only order. A convention that breaks silently and changes the behaviour is not to exist.

| Convention | When it is broken | Basis |
|---|---|---|
| the file `application-database-*.properties` of the chosen profile | the start stops, by `spring.config.import` | tried |
| an adapter inside `com.example.notes` | it is not scanned, a bean of the storage is missing, and the start fails | reasoned |
| a module of storage in a starting point | no bean `CreateNoteStorage`, and the start fails | reasoned |
| the name `schema-{platform}.sql` | an error, at the start or only at the first query | to be tried |
| the name of a class of tests | nothing: Gradle runs the tests whatever their names | reasoned |
| a subclass of `UserStorageTests` and `NoteStorageTests` for each DBMS | silent, a confirmation is lost | tried, [A storage without its tests](#a-storage-without-its-tests) |
| `package-info.java` with `@NullMarked` | silent, the editor stops checking `null` | reasoned |
| the profile of MySQL named in `MySQLJDBCConfiguration` | **silent, and the behaviour changes** | reasoned |
| a part named in `spring.profiles.include` | **silent, and the behaviour changes** | reasoned |

Two conventions break the rule. The options for them are not tried and not decided.

**The converters of Spring Data JDBC for MySQL.** They cannot be removed: the setting `connectionTimeZone=UTC` of the driver does not keep the dates right without them, as [Dates in universal time](#dates-in-universal-time) shows, and Spring Data JDBC writes a UUID as text, which does not fit into `binary(16)`. They are switched on by `@Profile(JDBCConstants.MYSQL_PROFILE)`, a copy of the name of the profile of `spring-database/mysql` in `spring-storage/jdbc`, which the compiler does not see. A renamed profile switches them off, so the UUID is written as text and the dates are read in the time zone of the JVM; two profiles of a DBMS at once switch them on for PostgreSQL as well. The choice depends on a name rather than on the DBMS of the connection.

- Recommended: the bean `JdbcCustomConversions`, which already receives the `JdbcDialect`, adds the converters only for the dialect of MySQL; `JdbcMySqlDialect` is in `spring-data-jdbc` 4.2.0, as its jar shows. The converters then follow the DBMS of the connection, the profile and its constant leave `spring-storage/jdbc`, and the module knows MySQL only as a dialect of its library. To be tried: how Spring Boot 4 chooses the dialect, whether `JdbcMariaDbDialect` extends `JdbcMySqlDialect`, and that `datesDoNotDependOnTheTimeZone` passes and PostgreSQL works without the converters.
- Rejected: a module of its own for the pair, because `spring-application/jdbc` holds both DBMS, so the switch would still be needed and the modules would grow in number.

**The settings of the parts.** A starting point names its parts in `spring.profiles.include=web-thymeleaf,storage-jpa`. A missing or misspelt name is not reported, and the file of the part is not read: without the file of JPA `ddl-auto` falls back to `none`, the schema is not validated and the names are not quoted, so some combinations fail and others run unchecked. The option: the interchangeable parts give their file one common name, and every starting point imports it with `spring.config.import`, without `optional:`, so a starting point without a part of storage does not start, and the line is the same in all three. Against it: loading the files of the parts by an import was given up before because IntelliJ IDEA reports a file of another module as missing, although the same false report has since been accepted for the file of the DBMS and is suppressed by a comment; the line of the import itself can still be forgotten, but it is now alike in every starting point; the names must not meet on the class path, as they did with MongoDB.

### Comparison with the Spring PetClinic

The files of the [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) and of the [Spring PetClinic REST](https://github.com/spring-petclinic/spring-petclinic-rest) were read on 20 December 2026.

| | PetClinic | PetClinic REST | `01-monolith` |
|---|---|---|---|
| Profiles in `application.properties` | none | `active=h2,spring-data-jpa` | `include=web-thymeleaf,storage-jpa` and `active=database-mysql` |
| DBMS without a choice | H2 | H2 | MySQL |
| Choice of MySQL or PostgreSQL | `SPRING_PROFILES_ACTIVE=mysql` | `SPRING_PROFILES_ACTIVE=mysql,spring-data-jpa` | `SPRING_PROFILES_ACTIVE=database-postgresql` |
| Choice of JPA or JDBC | JPA only | a profile, with `@Profile` on the repositories | an application for each |
| A chosen profile without a file | not noticed by the settings | not noticed by the settings | stops the start, by `spring.config.import` |
| Names of the profiles | the technology, `mysql` | the technology, `mysql`, `jdbc` | the path of the module, `database-mysql`, `storage-jdbc` |
| File of a DBMS | URL, username, password, initialization of the schema | the same, with the platform of the schema and Docker Compose | URL, username, password, initialization and platform of the schema |
| Address and password | `${MYSQL_URL:jdbc:mysql://localhost/petclinic}`, a variable with a default | the same | written directly, replaced by the variables of Spring Boot such as `SPRING_DATASOURCE_URL` |

The DBMS is chosen in the same way in all three, by `spring.profiles.active`, and the files of a DBMS hold nearly the same settings. The differences follow from the modules:

- Only the DBMS has to be named at the start, while the PetClinic REST needs the way of storage repeated, because `active` is replaced as a whole.
- An application contains the libraries of its own technology only, so nothing has to be switched off; the PetClinic REST holds all three ways of storage and is simpler in return, with one application and one line of profiles.
- The long names are needed by MongoDB, which is a technology of storage and a DBMS at once: with short names the files of `spring-storage/mongodb` and `spring-database/mongodb` would both be `application-mongodb.properties`, and Spring Boot would read only one of them.
- H2 starts without Docker but is not the DBMS of a server, so 01 does without it.

Which practices of the two projects are worth taking over is open; the candidates are in the open questions of [01-monolith](../../01-monolith/README.md#open-questions).

### Addresses as in the Spring PetClinic

The author decided on 25 December 2026 to follow the Spring PetClinic for the pages and the Spring PetClinic REST for the REST API. Their controllers were read on that day.

| Action | Page, as in the PetClinic | REST API, as in the PetClinic REST |
|---|---|---|
| list | `GET /notes` | `GET /api/notes`, `200` |
| one note | `GET /notes/{noteId}` | `GET /api/notes/{noteId}`, `200` or `404` |
| create | `GET` and `POST /notes/new` | `POST /api/notes`, `201` with the address in `Location` |
| change | `GET` and `POST /notes/{noteId}/edit` | `PUT /api/notes/{noteId}`, `204` or `404` |
| delete | `POST /notes/{noteId}/delete` | `DELETE /api/notes/{noteId}`, `204` or `404` |

The PetClinic has no page that deletes, so the address for it continues the pattern of `/edit`. After a creation and after a change it opens the page of the record, and so does 01.

What is not taken over, with the reason:

- the change without a check of the version: `save` overwrites what somebody else has changed since the form was opened, while here no text is lost;
- `404` for an empty list in the first version of the REST API: a user without notes has an empty list, which is a right answer and no missing address;
- `404` for a `DataIntegrityViolationException`, because the cause of such an error is not known, and `204` together with a body, which HTTP does not allow;
- `@CrossOrigin` without a limit, which lets a page of any origin call the API;
- the entity as the object of a form, because a request could then set a field that the form does not show.

### Implementation and interfaces as in the Spring PetClinic

The author asked on 25 December 2026 to keep to the approach of both projects in the implementation and in the interfaces as well. The code of 01 was compared with their files on that day.

| | PetClinic and PetClinic REST | `01-monolith` |
|---|---|---|
| Path of a request | the PetClinic: controller, repository; the REST project: controller, `ClinicService`, repository | controller, service, storage, as in the REST project |
| Ways of storage | one interface of a repository with implementations for JDBC, JPA and Spring Data JPA | the same, with implementations for JPA, JDBC and MongoDB |
| Form | one template for a new and for an existing record; the errors under the fields | the same, `notes/createOrUpdateNoteForm.html`; the errors under the fields |
| Check of a form | the PetClinic: a `Validator` for a pet, set in `@InitBinder`, and annotations of Jakarta Validation on an owner; the REST project: annotations on the classes of its data; both ask for the check with `@Valid` | a `Validator` for each form, set in `@InitBinder`, with the rules of `core` and asked for with `@Valid` |
| After a rejected form | the same page with the typed values, through `BindingResult` | the same |
| After a saved form | a redirect to the page of the record | the same |
| Button for a change | a link on the page of the record | the same |
| Data of the REST API | classes of their own, `OwnerDto` to answer and `OwnerFieldsDto` to receive, converted by a mapper | the same is meant for the REST API; an entity never goes into an answer |
| Errors of the REST API | one `@ControllerAdvice` with `ProblemDetail` | `ProblemDetail` is planned for 23 |
| A missing record | the PetClinic throws `IllegalArgumentException`, which it does not turn into `404` | `404` |
| Interfaces in Java | `ClinicService` for all the entities, a repository for each entity | an interface for each action and each operation |
| Saving | `save` creates or changes, by whether there is a number `id` | `Create` and `Update` apart, because the application gives the UUID, so its presence does not say whether the record is stored |

The author extended this on 25 December 2026 to the whole of `spring-web` and its content, so every file of the module was compared with the PetClinic. Taken over on that day: a `Validator` for each form, the templates in directories by function with the names of the PetClinic, the texts in `th:text` with an example in the element, controllers that only their package sees, the names of their methods, such as `showNote`, `initCreationForm` and `processCreationForm`, the addresses and names as strings in place, the package `system`, the directory `messages`, `redirect:/notes/{noteId}`, the language in the session with `WebConfiguration`, the fragment `inputField`, the messages about a success, one title for all pages, the icons and the hints of the menu, `@Valid` with `spring-boot-starter-validation`, `setAllowedFields`, `ModelAndView` for the page of a record, the time that a browser keeps the static files, the search for untranslated texts in `I18nPropertiesSyncTest`, and `@Configuration(proxyBeanMethods = false)`. What still differs in the pages:

| PetClinic | `01-monolith` | Reason |
|---|---|---|
| the entity is the object of the form, limited with `setAllowedFields` | an object for each form, limited in the same way | an entity of `core` does not change and holds only valid values, so it cannot keep a rejected text; the documentation of Spring, [Model Design](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-data-binding.html), calls dedicated objects safe |
| a method with `@ModelAttribute` reads the record before every handler, and the request then changes it | the handler reads the record | the version has to come from the page: if the request left it out, the form would keep the current one, and a newer text would be replaced silently |
| the fragment `inputField` has the kinds `text` and `date` | `text`, `password` and `textarea`, with the classes of Bootstrap 5 | the fields of this application, and no style sheet of its own |
| the message about a success is an English text in the controller | the controller passes the key of the text | the pages have two languages |
| a rejected form sets a flash attribute `error` | left out | it is lost, because the answer is no redirect; the errors stand under the fields |
| an identifier in the form that differs from the address is refused with a redirect | the address alone decides | the redirect would lose the typed text |
| no protection against a newer change | the typed text becomes a new note, confirmed like any other | a decision of the author: no text is lost and no question is asked |
| `CrashController` with `/oups` and its item in the menu | left out | it only shows what an error looks like, and nobody who writes notes needs it |
| `CacheConfiguration`, the classes for native images | left out | the cache comes in 37, native images in 78 |
| a logo and `petclinic.css` | Bootstrap and the icons of Font Awesome from WebJars | a decision of the author: no style sheet of the project; the look follows this application |
| the message of the exception on the page of errors | left out | it shows a stranger the inside of the application |
| the form of a record has no `action` and returns to its own address | the address stands in `th:action` | Thymeleaf adds the token against CSRF only to a form with `th:action`, and the PetClinic has no Spring Security |
| a list is a table, and its rows are read in pages | a list of links, without pages | a note has one field to show; pages come in 07 |
| no sign-in | pages of sign-up, sign-in and sign-out | they follow the documentation of Spring Security |
| integration tests ask for a page with `RestClient` | `PageTests` works as a user in a browser with HtmlUnit, in every combination of storage and DBMS | identical behaviour with every storage is a requirement of the application |

The author then asked for a comparison of the whole application, which was made on 25 December 2026. Outside `spring-web` the two projects are an example and no rule; `core` and its boundaries are the author's own search. The two projects differ from each other as well, so both are named.

| Part | PetClinic | PetClinic REST | `01-monolith` | Why it differs |
|---|---|---|---|---|
| Modules | one | one | a module for each part and function, and three starting points | SOLID on every level; a storage can be replaced |
| Packages | by function: `owner`, `vet`, `system`, `model` | by layer: `model`, `repository`, `service`, `rest` | by function inside a module | as the PetClinic |
| Model | classes of JPA that change, with a number `id` | the same classes for every storage | records without annotations; each storage has mapped classes of its own; a UUID | no technology in `core`; one key in every store |
| Rules of the data | Jakarta Validation and a `Validator` | Jakarta Validation, partly from `openapi.yml` | the lists of rules in `core`, called by a `Validator` | one rule for every interface and store |
| Service | none, a controller calls the repository | `ClinicService` for everything | an interface for each action | the interfaces are divided by action |
| Transactions | those of Spring Data, `@Transactional` on two methods of reading | `@Transactional` on the methods of the service | those of Spring Data | an action writes one record, and a surrounding transaction would break the answer to a taken username in PostgreSQL |
| Choice of the storage | JPA alone | a profile: `jdbc`, `jpa` or `spring-data-jpa` | a starting point for each | auto-configuration sees one storage only |
| Choice of the DBMS | a profile, H2 by default | the same | a profile, MySQL by default | the application runs against a real server; H2 is an open question |
| Connection | `${MYSQL_URL:…}` in the file of the profile, Docker Compose | the same | fixed values in the file of the profile; `SPRING_DATASOURCE_URL` replaces them without a placeholder | Docker Compose comes in 30, the environment in 31 |
| Schema | `schema.sql` for each DBMS, run at every start, with an index on the columns that are searched, such as `pets.owner_id` | the same | the same; `note.creator_uuid` is written as an index in PostgreSQL only, because MySQL creates one for a foreign key by itself | no example data, because users sign up themselves |
| Sign-in | none | HTTP Basic with BCrypt, switched off by default, protection against CSRF off | a form, always on, protection against CSRF on, `DelegatingPasswordEncoder` | notes are private |
| Tests of the storage | integration tests with MySQL and PostgreSQL | an abstract class with a subclass for each storage, H2 and HSQLDB in memory | an abstract class for each function with a subclass for each storage and DBMS | real servers of every DBMS |
| Tools | Actuator, a cache, DevTools, a formatter, Checkstyle, JaCoCo | OpenAPI Generator, MapStruct, Swagger UI | none yet | Actuator comes in 27, the cache in 37, OpenAPI in 26; the formatter has no stage yet; DevTools and JaCoCo are to be considered |

Beyond the parts of the table, these places would surprise a developer who knows the PetClinic or the common practice of Spring:

| Place | Common practice | Reason, or what is open |
|---|---|---|
| constants stand in interfaces, such as `UserConstants` | a final class with a private constructor; an interface for constants is widely discouraged | a decision of the author: no private constructors |
| `UserDetails.getUsername()` returns the UUID of the user | the name typed at the sign-in | the session must not depend on a name that can change |
| `spring.config.import` names the file of the active profile, which Spring Boot reads anyway | no such line | it stops the start if the profile has no file |
| `SpringCreateNoteService` and `SpringUpdateNoteService` call themselves again after a conflict | an error for the user, or a retry with a limit | no text is lost; the number of attempts has no limit in the code, to be considered |
| the constructors of the services suppress an inspection of IntelliJ IDEA | no suppression | the editor does not see the storage, which only a starting point adds |
| every starting point lists the modules of `core` | only the direct dependencies | none found; in the open questions of 01 |

The PetClinic REST has changed as well: its controllers stand in packages by version, `controller.v1` and `controller.v2`, both under `/api`, and only the list with pages has an address of the second version, `/api/v2/owners`. Whether the API of 01 names a version is to be considered when it is built.

The interfaces of Java are the one place where the approach of the PetClinic REST contradicts an earlier decision of the author, SOLID on every level. `ClinicService` gives every controller the operations on every entity, and a later microservice would have to divide it. The author took the recommendation on 25 December 2026: the path of a request and the replaceable storage follow the REST project, and the interfaces stay divided by action.

The REST project generates the interfaces of its controllers and the classes of its data from `openapi.yml`, with the OpenAPI Generator, and its mappers with MapStruct. Whether the description or the code comes first is open; it belongs to the REST API and to 26.

## Sources

- [Production Considerations](https://www.mongodb.com/docs/manual/core/transactions-production-consideration/) of transactions and [MongoDB Limits and Thresholds](https://www.mongodb.com/docs/manual/reference/limits/), MongoDB
- [Using Repositories with Multiple Spring Data Modules](https://docs.spring.io/spring-data/commons/reference/repositories/definition.html), Spring Data Commons
- [Using DBRefs](https://docs.spring.io/spring-data/mongodb/reference/mongodb/mapping/document-references.html), Spring Data MongoDB
- [Embedded data and references](https://www.mongodb.com/docs/manual/data-modeling/concepts/embedding-vs-references/), MongoDB
- [Date/Time Types](https://www.postgresql.org/docs/18/datatype-datetime.html) and [Character Types](https://www.postgresql.org/docs/18/datatype-character.html), PostgreSQL
- [Custom Conversions](https://docs.spring.io/spring-data/relational/reference/commons/custom-conversions.html), Spring Data Relational
- [The DATE, DATETIME, and TIMESTAMP Types](https://dev.mysql.com/doc/refman/9.7/en/datetime.html), MySQL
- [BSON Types](https://www.mongodb.com/docs/manual/reference/bson-types/), MongoDB
- [Null-safety](https://docs.spring.io/spring-framework/reference/core/null-safety.html), with NullAway for applications, Spring Framework
- [Preserving Time Instants](https://dev.mysql.com/doc/connector-j/en/connector-j-time-instants.html) and [Datetime types processing](https://dev.mysql.com/doc/connector-j/en/connector-j-connp-props-datetime-types-processing.html), MySQL Connector/J
- [Profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html), Spring Boot
- [`AbstractRoutingDataSource`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/datasource/lookup/AbstractRoutingDataSource.html), Spring Framework
- [Application Context Services](https://docs.spring.io/spring-cloud-commons/reference/spring-cloud-commons/application-context-services.html), with `@RefreshScope`, Spring Cloud Commons
- `JpaPersistentEntityImpl.verify` in Spring Data JPA 4.2.0, which rejects the second `@Version`
