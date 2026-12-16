# One application over several stores

The application should run on PostgreSQL, MySQL or MongoDB, with the store chosen by configuration, and behave identically on each. This note states the requirements, explains what can be shared between Spring Data JPA and Spring Data MongoDB and what cannot, describes a possible architecture, and says at which moment the store can be chosen. The annotations themselves are compared in [data-annotations.md](data-annotations.md).

The results marked "tried" were observed on 15 December 2026 in a separate application with Spring Boot 4.2.0, on PostgreSQL 18 and MongoDB 8.0: two classes, a note and its owner, with the annotations of both technologies, and a repository for each that extends `ListCrudRepository`.

## Requirements

- The technologies are Spring Boot, Spring MVC, Spring Data and Spring Security; Thymeleaf and a REST API; JPA with Hibernate, and JDBC; PostgreSQL, MySQL and MongoDB; validation and null safety.
- The application works identically with every combination of them, and its architecture guarantees this, not its tests.
- A user has a UUID, a username and a password; a note has a UUID and a content.
- There are a date of creation and a date of the last change, in universal time that depends on neither a device nor a location.
- A note keeps its creator. An owner is added later, so that the note can be handed over, and the creator stays recorded after that.

All of these requirements are met in `01-monolith`. How they are met is decided later, after the options have been considered: the architecture, the creator and the owner, and the storage of the dates described below are proposals. Two things are decided: the domain is separated from JPA, as the section on the architecture describes, and the UUID is the only key in every store, as [record-keys.md](record-keys.md) describes.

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

Two DBMS of one technology need no second model: PostgreSQL and MySQL share the entities and differ by the schema and the driver, as in 01.

A contract test runs the same cases against every adapter, such as an outdated save, a taken identifier, a save without a change and the notes of one owner. It shows a difference but does not prevent one, so by itself it does not meet the requirement; the next section describes an architecture that leaves less to differ.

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

The rest of this section is a proposal and has not been tried. Its idea is that a store is left no decision in which it could behave in its own way: shared code decides, and an adapter only writes and reads finished data.

| Means | What it ensures |
|---|---|
| shared code creates the UUID and the dates, normalizes the username, checks the rights and does not save a text that has not changed | nothing that can be computed before the store depends on it |
| types of the domain, such as one for a username, check their value when they are created | an invalid value reaches no store. ADR 0001 set such constructors aside for 01, because a form needs constraints of its own, so this would reopen that decision |
| a narrow port: insert, replace if the version matches, find by UUID, find the notes of a user in a stated order | queries, lazy loading and the automatic saving of Hibernate stay inside the adapter |
| the outcomes of an operation are a `sealed` type, handled by a `switch` without `default` | the compiler makes the pages and the API handle every outcome |
| the domain and the services are a Gradle module without JPA, JDBC and MongoDB among its dependencies | code that goes past the port does not compile |
| JSpecify with a checker in the build, such as NullAway | `null` is checked by the build and not only by the editor |

The present code of 01 differs from this in several places: `Note` refers to a whole `User`, the key `id` is generated by the DBMS, the services use `JpaRepository`, the entity is checked by Hibernate, the list of notes has no stated order, and the content has no rule of its own, although PostgreSQL cannot store the character with the code zero.

An outdated save can be refused in the same way in every store, by one update with a condition instead of reading the record and saving it:

```sql
update "note" set "content" = ?, "version" = "version" + 1 where "uuid" = ? and "version" = ?
```

One changed row means that the note was saved, none that it has been changed or deleted in the meantime. The statement suits JPA and JDBC, and MongoDB has an update with a condition as well. It also avoids a mistake of JPA that causes no error: a version set on an entity that was just read is ignored, and the newer text is overwritten (tried).

It is also proposed that the objects of the domain do not change after they are created: a changed note is a new object that has to be saved explicitly.

Besides the required fields, the proposal needs:

- the UUID of the creator, and later of the owner, in the note instead of a reference to the user, so that no store copies the hash of the password into it;
- a version, because two changes can fall into the same millisecond and the clocks of several servers differ, so a date cannot protect against a lost change;
- the lowercase form of the username, as in 01, so that uniqueness does not depend on the collation.

Two guarantees remain with the store, because they concern requests that overlap: the uniqueness of a value, through a unique index, and the replacement only of the expected version, through an atomic write. The compiler also cannot see that an adapter confuses two fields or omits a condition, so a small test of each adapter is still needed as a check of its few lines. The cost is a set of mapped classes for each technology and their conversion to the domain and back.

## The fields of the model

The fields of a user and of a note are still to be decided as a whole. Only the key is decided, the UUID. The table tells the requirements from the proposals:

| Field | User | Note | State |
|---|---|---|---|
| UUID | yes | yes | decided, the only key |
| username | yes | – | required, in the code |
| lowercase form of the username | yes | – | in the code |
| hash of the password | yes | – | required as the password, in the code |
| content | – | yes | required, in the code |
| UUID of the creator, which never changes | – | yes | required; the code has an owner instead |
| date of creation | yes | yes | required; that both records have it is a proposal |
| date of the last change | yes | yes | required; that both records have it is a proposal |
| version | yes | yes | planned for the note in step 7 of 01; for the user a proposal |

To be decided are:

- whether both records have the dates. For a user they would tell when the user signed up and last changed the data of the account;
- who has the rights to a note until there is an owner, and how the owner is added later, as the next section describes;
- whether a user has a version as well, so that a change of the username and a change of the password at the same time do not undo each other;
- whether all fields are added at once. Proposed is yes, while the databases hold only test data, because a date of creation cannot be found out later for records that already exist;
- in what form the dates are stored, as described below.

## The creator and the owner

| | Creator | Owner |
|---|---|---|
| Meaning | who created the note | to whom it belongs now |
| Changes | never | when the note is handed over |
| Appears | from the start | later, with the handover |
| Gives the rights to the note | until there is an owner | from then on |

The code of 01 and the access model of ADR 0001 use only an owner, who is at first the creator. The proposal for the way from one field to two:

- only the creator is stored at first, because both fields would be equal until the first handover;
- the question who controls a note is answered in one place of the shared code, so that the owner changes this rule and the query for the notes of a user, but neither the pages nor the API;
- when the owner is added, it is filled with the creator in every existing note, which is exact because no note has been handed over yet.

The opposite order, only an owner at first, as in the present code, loses nothing either if the creator is added and filled before the first handover.

Open is what a note keeps when its creator deletes the account after the note was handed over: no creator, or the UUID of a user who no longer exists.

## Dates in universal time

In Java the proposal is an `Instant`, a moment in UTC without a time zone, taken from a `Clock` of the server and never from the client, and truncated to milliseconds, the precision of MongoDB. The stores differ:

| Type | Precision | Time zone |
|---|---|---|
| `timestamp with time zone` of PostgreSQL | microseconds | does not exist in MySQL under this name and meaning |
| `timestamp` of MySQL | up to microseconds | converted from the time zone of the connection to UTC and back; ends on 19 January 2038 |
| `datetime` of MySQL | up to microseconds | none, so the driver and Hibernate decide how a moment is converted |
| `Date` of MongoDB | milliseconds | none: the number of milliseconds since 1970-01-01T00:00:00Z |
| `bigint` of PostgreSQL and MySQL | as written | none: a number is not converted |

There are two options for PostgreSQL and MySQL:

- **the number of milliseconds in a `bigint`**, proposed, because no setting of a time zone can change it, whichever of JPA and JDBC reads it. A date is then not readable in the console of the DBMS without a function, and reports in SQL are less convenient;
- **the date types of each DBMS**, readable and usual, with identity that depends on the right setting of UTC in every adapter.

The API would give a date in ISO 8601 with `Z`, such as `2026-12-16T10:15:30.123Z`. A browser does not send its time zone with a request, so a page would give the time in UTC in a `<time>` element, and a few lines of JavaScript would show it in the local time of the reader.

## What can be built when

No technical obstacle is known, but the parts depend on different decisions, most of which have not been made yet:

| Part | Depends on the architecture | What has to be decided first |
|---|---|---|
| the creator of a note | no | how it fits the access model of ADR 0001, which starts with an owner |
| the dates of creation and of the last change | no | which records have them and how they are stored |
| the version of a note | no | whether it comes with the other fields rather than in step 7 of 01, where it is planned |
| the UUID as the only key instead of the number `id` that the DBMS generates | no | nothing: it is decided in [record-keys.md](record-keys.md) |
| the REST API | no, it stands over the same services | nothing new: it starts with HTTP Basic, and each function comes to it together with the page |
| the storage port, the domain without JPA, the adapters for JDBC and MongoDB | yes | the shape of the port and the place where the rules of the content are checked; the separation of the domain is decided |

The first four concern the fields of the model, whose list is to be decided as a whole, and fit the present code on JPA. It is proposed to settle them before step 5.2 of 01, the creation of a note, because the creation is built on these fields.

All of them belong to 01. Bringing the architecture in stages right after 01 was rejected: 01 would have stayed what a junior writes first, but a part of its services would have been rewritten.

The application would then start in five combinations, with the pages and the API in each of them: JPA or JDBC with PostgreSQL or MySQL, and MongoDB. The proposed order of work is:

1. a trial on a copy outside the repository: one port, three adapters, and the creation and the saving of a note;
2. the domain with its new fields, the port and the adapter for JPA, for what already works: sign-up, sign-in and the list of notes;
3. the adapter for JDBC;
4. the adapter for MongoDB;
5. the REST API for the list of notes;
6. the creation, the viewing and the editing of a note, each at once on the pages, in the API and in every adapter.

The adapters come before the new functions, because they have few operations now, and a difference between the stores shows itself on little code.

## When the store is chosen

| Moment | Possible | How |
|---|---|---|
| building | yes | only one adapter is put into the application |
| deployment or start | yes, recommended | a profile or a property selects the adapter and the connection; one image contains both |
| while the application runs | not recommended | see below |

At the start Spring creates only the beans of the chosen profile, so the other store needs no server. The auto-configuration of the other technology has to be switched off as well, because an application with JPA on the classpath and without a database does not start. Spring Boot has `spring.data.jpa.repositories.enabled=false` and `spring.data.mongodb.repositories.type=none` for the repositories.

A change while the application runs is technically possible in parts. `AbstractRoutingDataSource` routes each connection to one of several databases by a key, which serves replicas or tenants of one technology and knows nothing of MongoDB. Spring Cloud can rebuild beans with `@RefreshScope`, but its documentation says that the default `HikariDataSource` "can not be refreshed". Both adapters could be created and a switch put before them. None of this solves the main difficulty: **the data stay in the old store**. Users would see no notes until the data are moved, and a change saved during the move would be lost without additional measures.

Moving to another store is therefore an operation and not a setting:

1. the data are copied into the new store, for example by a batch job;
2. the changes made in the meantime are transferred, or saving is closed for a short time;
3. the numbers and samples of both stores are compared;
4. new instances are started with the new setting and replace the old ones.

With several instances step 4 needs no interruption for reading.

## Sources

- [Using Repositories with Multiple Spring Data Modules](https://docs.spring.io/spring-data/commons/reference/repositories/definition.html), Spring Data Commons
- [Using DBRefs](https://docs.spring.io/spring-data/mongodb/reference/mongodb/mapping/document-references.html), Spring Data MongoDB
- [Embedded data and references](https://www.mongodb.com/docs/manual/data-modeling/concepts/embedding-vs-references/), MongoDB
- [Date/Time Types](https://www.postgresql.org/docs/18/datatype-datetime.html) and [Character Types](https://www.postgresql.org/docs/18/datatype-character.html), PostgreSQL
- [The DATE, DATETIME, and TIMESTAMP Types](https://dev.mysql.com/doc/refman/9.7/en/datetime.html), MySQL
- [BSON Types](https://www.mongodb.com/docs/manual/reference/bson-types/), MongoDB
- [Null-safety](https://docs.spring.io/spring-framework/reference/core/null-safety.html), with NullAway for applications, Spring Framework
- [Profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html), Spring Boot
- [`AbstractRoutingDataSource`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/datasource/lookup/AbstractRoutingDataSource.html), Spring Framework
- [Application Context Services](https://docs.spring.io/spring-cloud-commons/reference/spring-cloud-commons/application-context-services.html), with `@RefreshScope`, Spring Cloud Commons
- `JpaPersistentEntityImpl.verify` in Spring Data JPA 4.2.0, which rejects the second `@Version`
