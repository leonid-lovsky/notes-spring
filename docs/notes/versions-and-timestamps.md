# Annotations for versions and timestamps

Several libraries offer annotations that fill a field of an entity when it is saved: Jakarta Persistence, Hibernate and Spring Data, the last one for both Spring Data JPA and Spring Data MongoDB. They look alike but solve two different tasks: a version protects the data against a change made in the meantime, while a timestamp or an author only records what happened. This note says which annotation does what and where it works.

The statements about Jakarta Persistence 3.2.0, Hibernate ORM 7.4.15.Final, Spring Data JPA 4.2.0 and Spring Data Commons 4.2.0 were checked in the sources of these versions. The project has no dependency on Spring Data MongoDB yet, so the statements about it come from its documentation, 5.2.0, from the `main` branch of its repository and from Spring Data Commons. The results marked "tried" were observed in the trial described in [data-annotations.md](data-annotations.md), which also covers transactions, validation and `null`.

## Overview

| Annotation | Belongs to | What it does | Protects against a lost change | JPA | MongoDB |
|---|---|---|---|---|---|
| `jakarta.persistence.Version` | Jakarta Persistence | keeps a number or a timestamp and checks it at every update | yes | yes | no |
| `org.springframework.data.annotation.Version` | Spring Data | keeps a number and checks it at every update | yes | no | yes |
| `@CreationTimestamp` | Hibernate | sets the time of the insert | no | yes | no |
| `@UpdateTimestamp` | Hibernate | sets the time of every insert and update | no | yes | no |
| `@CurrentTimestamp` | Hibernate | the general form of the two above | no | yes | no |
| `@OptimisticLock`, `@OptimisticLocking` | Hibernate | tune what the check of the version covers | change the check | yes | no |
| `@CreatedDate`, `@LastModifiedDate` | Spring Data | set the time of the creation and of the last change | no | yes | yes |
| `@CreatedBy`, `@LastModifiedBy` | Spring Data | set the user who created and last changed the record | no | yes | yes |
| `@Generated` | Hibernate | reads back a value that the DBMS generated, such as by a trigger or a default | no | yes | no |
| `@Audited`, `@Changelog`, `@Temporal` | Hibernate | keep the earlier states of a record, as the section on the history describes | no | yes | no |
| `@PrePersist`, `@PreUpdate` | Jakarta Persistence | call a method of the entity before the insert or the update, which can set any field by hand | no | yes | no |

MongoDB itself has no annotations: it stores documents, and the annotations are read by Spring Data MongoDB.

## The version

Both annotations named `@Version` implement optimistic locking: nobody waits for anybody, and a save that comes too late is detected. The version is a part of the condition of the update:

```sql
update "note" set "content" = ?, "version" = 2 where "id" = ? and "version" = 1
```

When no row matches, the record has changed or is gone, and the save fails. Spring reports it with `OptimisticLockingFailureException`, in JPA with its subclass `ObjectOptimisticLockingFailureException`, so the code above the repository can handle one exception for every storage.

The two annotations are not interchangeable, and the import decides which one is used:

| | Jakarta Persistence | Spring Data |
|---|---|---|
| read by | Hibernate, and Spring Data JPA | Spring Data JDBC and Spring Data MongoDB |
| the version that is compared | the one with which the record was read into the persistence context | the one of the object that is saved, because there is no persistence context |
| types | `int`, `Integer`, `short`, `Short`, `long`, `Long`, `java.sql.Timestamp`, `Instant`, `LocalDateTime` | a number: the code reads the version as a `Number` and adds one |
| first value | `0` in Hibernate | `0` for a wrapper type such as `Long`, `1` for a primitive type |

- The first value differs, so the application takes the version from the stored record and never assumes it.
- The application never sets the version of a stored entity: the guide of Hibernate says that it "is forbidden from altering the version number set by Hibernate". A version that came from a form is therefore compared with the stored one rather than written into the entity: Hibernate ignores a version set on an entity that was just read, and the newer text is overwritten (tried). Spring Data JDBC compares the version of the object that is saved, so a mapped class with the expected version is enough there (tried); an adapter for JPA compares the version of the client itself, or merges a detached object that carries it.
- The version covers every field of the entity and every association that the entity owns, such as the owner of a note, so a change of the owner increases it as well.
- An update by a query bypasses this. In JPA a method with `@Modifying` and `@Query` changed neither the version nor `@UpdateTimestamp` (tried); the specification leaves the version there to the application. In MongoDB `updateFirst` increased the version but did not set `@LastModifiedDate` (tried).
- Saving without a change differs. Hibernate writes nothing and keeps the version, while Spring Data MongoDB writes the document, increases the version and sets `@LastModifiedDate` (tried). For an equal behaviour the service should not save a text that has not changed; `SpringUpdateNoteService` still does, as was found on 1 January 2027.
- A version is recommended by default. The specification encourages it "for every entity which may be concurrently accessed", and the introduction to Hibernate says that "almost every entity which is frequently updated should have a version attribute".

### A new record or a stored one

`save` of a repository inserts a new record and updates a stored one, and the version helps to tell them apart:

| | Spring Data JPA | Spring Data MongoDB |
|---|---|---|
| version of a wrapper type, such as `Long` | new while it is `null` | new while it is `null` |
| version of a primitive type, such as `long` | does not help, the identifier decides | new while it is `0` |
| no version | new while the identifier is `null` | new while the identifier is `null` |

An identifier that the application assigns itself, such as a UUID, is never `null`. A document with such an identifier and without a version is taken for a stored one: `save` overwrites a document with the same identifier, and `@CreatedDate` is not set (tried). A version of the type `Long` removes both problems and tells a new record alike in JPA and MongoDB; `save` then reports a taken identifier with `DuplicateKeyException` (tried). Since the UUID became the only key of 01, as [record-keys.md](record-keys.md) describes, the empty version is what tells a new record in JPA as well: `save` of a new user runs one `insert` without reading the record first, and Hibernate writes `0` into the version (tried on 17 December 2026). `JpaMetamodelEntityInformation.isNew` of Spring Data JPA 4.2.0 decides by the version when it has a wrapper type and by the identifier otherwise, as its bytecode shows.

The version therefore stays `null` until the insert, although its column is `not null`. Three other ways were considered:

- **A version assigned when the object is created**, such as `private Long version = 0L`, an assignment in the constructor or the domain's own version: the record is taken for a stored one, `save` calls `merge`, `merge` reads the record by its key and finds nothing, and Hibernate throws `ObjectOptimisticLockingFailureException`, "Row was already updated or deleted by another transaction", so no user is created (tried on 17 December 2026). A primitive `long` changes nothing, because Spring Data JPA then decides by the identifier, which is never `null`.
- **`EntityManager.persist` called directly** in a fragment of the repository: it inserts whatever the version is, but replaces the standard `save` with code of the project. Once the domain is separated, the adapter is code of the project anyway, and an explicit insert in every technology is proposed there, as [one-application-several-stores.md](one-application-several-stores.md#identical-behaviour-by-architecture) describes.
- **`Persistable` with a flag of its own**: it works as well, but every entity gets a field and a method that repeat what the empty version already tells.

### A number or a timestamp

Jakarta Persistence allows a timestamp as a version, but a number is the one that works alike everywhere:

| | Precision of a timestamp |
|---|---|
| PostgreSQL | [1 microsecond](https://www.postgresql.org/docs/current/datatype-datetime.html) |
| MySQL | [1 second by default](https://dev.mysql.com/doc/refman/8.4/en/fractional-seconds.html), up to a microsecond with `datetime(6)`; the rest is rounded without a warning |
| MongoDB | [1 millisecond](https://www.mongodb.com/docs/manual/reference/bson-types/) |

Two changes within the precision get an equal timestamp, so the second one is not noticed. The clocks of several servers of the application also differ, so a later change can get an earlier timestamp. A number has neither limit, and Spring Data MongoDB expects one. The guide of Hibernate also calls timestamps "a less reliable way of optimistic locking than version numbers".

### Without a version

A save from an outdated page can be detected without a version only in worse ways:

- **No check**: the last save wins, and a text saved from an outdated page silently replaces the newer one, which the rule that a typed text is never lost silently forbids.
- **A comparison of the content**, such as `update ... where "uuid" = ? and "content" = ?` with the text that the client has seen: the form has to send back the whole earlier text or its hash, every field that can change has to be compared, and a change from A to B and back to A is not noticed.
- **A comparison of the date of the last change**: rejected for the reasons of the previous section.

The version is therefore kept. It is a value of the domain, `EntityVersion` over a number, which the domain reads but never changes, and which the adapter returns increased after a write: the client sends it back, and the rule of the application about a save from an outdated page depends on it, so it is data of the application rather than a detail of the store. The way it is checked and increased stays in the adapter. A port that returns a record together with its version and accepts the expected version as a separate parameter keeps the version out of the domain, but was rejected, because it adds a wrapper to every read and write and the client still needs the version.

### A store without a version

A version is not a feature of a DBMS but of a library: Hibernate and Spring Data keep it in an ordinary column and check it with a condition of the write. What a store has to offer is a write with a condition in one atomic operation, "write only if the version is N". The DBMS of the project offer it, and so do, for example, Elasticsearch with `if_seq_no` and `if_primary_term` and Cassandra with `IF`; to be considered: these two examples are given from memory and have not been checked against their documentation. Where a library has no `@Version`, the adapter writes the condition itself, such as `update ... set "version" = ? where "uuid" = ? and "version" = ?`, and no changed row means a conflict. A store without such a write cannot protect data that are changed concurrently, so such data are not kept in it.

### What a version does not see

`@Version` compares the record that was read in the transaction with the record that is written. A page is opened and saved in two requests, so at the save the record is read anew and is up to date, while the page may be a day old. Two checks are therefore needed:

| Check | Made by | Detects |
|---|---|---|
| the version sent by the form against the stored one | the application | a page opened before the latest change |
| the version read against the version at the write | `@Version` | two requests that overlap |

### The annotations of Hibernate for the version

- `@OptimisticLock(excluded = true)` on a field: a change of this field does not increase the version.
- `@OptimisticLocking` on an entity chooses what is compared: `VERSION`, the default; `DIRTY`, the changed fields; `ALL`, all fields; `NONE`, nothing.

## Timestamps of Hibernate

`@CreationTimestamp` and `@UpdateTimestamp` work without any configuration. The time is taken in the application by default and from the DBMS with `source = SourceType.DB`. `@CurrentTimestamp` is the general form, whose default is the time of the DBMS.

With `@Version @CurrentTimestamp` the time of the DBMS becomes the version itself.

The two annotations take the time separately, so the dates of one insert differ by a fraction of a millisecond. A column with a precision of milliseconds then holds different dates when a millisecond ended between them: of 20 users signed up on 17 December 2026 two had a date of the last change one millisecond later than the date of the creation on MySQL, none on PostgreSQL. The object in memory also keeps the time to the nanosecond, while the column keeps milliseconds, so the two differ until the record is read again. A callback of Jakarta Persistence, `@PrePersist` and `@PreUpdate`, needs no configuration either, takes the time once and can truncate it, so it writes one date into both fields at the insert.

Alone they write the value and check nothing: an update sets the new time whatever time the record had, so the second of two overlapping saves replaces the first one. The time of the creation never changes and cannot show a change at all.

## Auditing of Spring Data

`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy` and `@LastModifiedBy` are the same for every store, but have to be switched on:

| | Spring Data JPA | Spring Data MongoDB |
|---|---|---|
| on a configuration class | `@EnableJpaAuditing` | `@EnableMongoAuditing` |
| on the entity | `@EntityListeners(AuditingEntityListener.class)` | nothing |
| on the classpath | `spring-aspects`, which `spring-boot-starter-data-jpa` brings | nothing more |

- The dates may have the types of `java.time`, `long`, `Long`, `Date` and `Calendar`.
- The author comes from a bean of type `AuditorAware<T>`, which the application writes, for example over the signed-in user of Spring Security. Without `@CreatedBy` and `@LastModifiedBy` it is not needed.
- In JPA the listener is called by the events of an entity, `@PrePersist` and `@PreUpdate`, so a change made by a query past the entity does not set the fields.
- The date of the last change is also set at the creation; `modifyOnCreate = false` switches this off.
- Only the last change is kept; the earlier ones need a history.

## The history of changes

Timestamps and authors tell about the last change only. To keep the earlier states, there are:

| Means | What it keeps | State |
|---|---|---|
| Hibernate Envers, through Spring Data Envers | every revision in separate tables | established |
| `@Audited` with `@Changelog` of Hibernate | a log of the creations, changes and deletions in a separate table, with a common record for each transaction that can hold the user | new in 7.4, marked `@Incubating`; compatible with the format of the logs of Envers |
| `@Temporal` of Hibernate | the state of the record for every period of time | marked `@Incubating` |
| a table of the application | what the application writes | works with any storage |

`@Incubating` means that the annotation may still change, so it is weighed before it goes into a finished stage. All but the last one work only with JPA. `org.hibernate.annotations.Audited` and the annotation of Envers with the same name are two different ones.

`@SoftDelete` of Hibernate, also `@Incubating`, marks a record as deleted in a column instead of deleting it. It concerns deleting rather than changing and works only with JPA as well.

## Which one to take

| Need | Annotation |
|---|---|
| not to lose a change | `@Version` with a number: of Jakarta Persistence in an entity, of Spring Data in a document |
| to show or sort by the dates, in one storage with Hibernate | `@CreationTimestamp` and `@UpdateTimestamp`, which need no configuration |
| the same for JPA and MongoDB | `@CreatedDate` and `@LastModifiedDate` |
| to record who made the change | `@CreatedBy` and `@LastModifiedBy` |
| to see and restore earlier texts | a history rather than any of these annotations |

One does not replace another: an entity may have a version and both dates. How the dates could be stored alike in every store, and why shared code rather than an annotation would set them, is described in [one-application-several-stores.md](one-application-several-stores.md).

## Sources

- [Locking](https://docs.hibernate.org/orm/7.4/userguide/html_single/#locking), the user guide of Hibernate ORM 7.4
- [An introduction to Hibernate 7](https://docs.hibernate.org/orm/7.4/introduction/html_single/), with the sections on version attributes, temporal and audited entities
- [Jakarta Persistence 3.2](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2), sections 3.5.1 and 3.5.2
- [Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html), how Spring Data JPA recognises a new entity
- [Auditing](https://docs.spring.io/spring-data/jpa/reference/auditing.html), Spring Data JPA
- [Auditing](https://docs.spring.io/spring-data/mongodb/reference/mongodb/auditing.html), Spring Data MongoDB
- [Saving, Updating, and Removing Documents](https://docs.spring.io/spring-data/mongodb/reference/mongodb/template-crud-operations.html), with the section on optimistic locking, Spring Data MongoDB
- [`EntityOperations`](https://github.com/spring-projects/spring-data-mongodb/blob/main/spring-data-mongodb/src/main/java/org/springframework/data/mongodb/core/EntityOperations.java), where Spring Data MongoDB reads and increases the version
- [`ObjectOptimisticLockingFailureException`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/orm/ObjectOptimisticLockingFailureException.html), Spring Framework
