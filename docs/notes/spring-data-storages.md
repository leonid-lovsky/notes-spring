# Storages with Spring Data JPA, JDBC and MongoDB

Stage 01 stores its data with Spring Data JPA, Spring Data JDBC or Spring Data MongoDB behind the same two interfaces. This note collects the differences and pitfalls met while the three were built, most of which cause no error at the place where they arise. The architecture and its reasons are in [one-application-several-stores.md](one-application-several-stores.md), the annotations in [data-annotations.md](data-annotations.md), and versions and dates in [versions-and-timestamps.md](versions-and-timestamps.md).

Everything here was observed on 18 December 2026 with Spring Boot 4.2.0, Hibernate 7.4.15, Spring Data JDBC 4.2.0, Spring Data MongoDB 5.2.0, PostgreSQL 18, MySQL 9.7 and MongoDB 8.0, unless a sentence says otherwise.

## Auto-configuration

- **Spring Boot configures what it finds on the class path.** With the three technologies in one application each of them has to switch off the others. Stage 01 therefore puts only one into a build.
- **Switching off the client does not switch off the repositories.** Without `MongoAutoConfiguration` the repositories of MongoDB were still set up, and the application failed with `No bean named 'mongoTemplate' available`. They have a setting of their own, `spring.data.mongodb.repositories.type=none`; JPA and JDBC have `spring.data.jpa.repositories.enabled` and `spring.data.jdbc.repositories.enabled`.
- **A test starter brings its technology.** `spring-boot-starter-data-mongodb-test` depends on `spring-boot-starter-data-mongodb`, so a common list of test dependencies with it would put MongoDB into the tests of JPA as well. A starting point therefore has no test starter of another storage, and the container of a DBMS is declared in the test fixtures of the module of that DBMS.
- **The settings of a part travel with its module.** Each module with settings has the file of a profile named after it, such as `application-storage-jpa.properties`, and a starting point switches the profiles of its parts on with `spring.profiles.include`, or with `spring.profiles.active` for the DBMS, which can be replaced at the start: a value given from outside replaces `active` but only adds to `include`. Spring Boot then loads the files from the class path, whatever module they lie in. Two things are to be known. Spring Boot does not report a profile without a file, so only the tests notice a renamed one. And IntelliJ IDEA recognises the settings in a module only if the library that reads them is among its dependencies, otherwise it reports every line as unused; the modules of the DBMS therefore declare `spring-boot-starter-jdbc` or `spring-boot-starter-mongodb`, which they rely on anyway.
- **An import is reported by the editor.** `spring.config.import=classpath:application-storage-jpa.properties` works and stops the start if the file is missing, but IntelliJ IDEA reports `Cannot resolve file` for a file of another module, also when the module depends on it at the build (tried on 19 December 2026). Switching the report off was rejected in favour of the profiles, which cause none.

## The reference from a note to its creator

All three storages keep the plain UUID of the creator, in the column or the field `creator_uuid`. JPA and JDBC had the means of their technology until 25 December 2026, and these were left for one reason: they make the storage of the notes depend on the one of the users, although only the UUID was ever read through them.

| Technology | Its own means | What was seen with it |
|---|---|---|
| JPA | `@ManyToOne`, lazy, filled by `getReferenceById` without a query | the key is read without loading the user only through a public getter named after the field, `getUuid()`; with a getter visible in its package it ended in a `LazyInitializationException` (tried) |
| JDBC | `AggregateReference` | the parameter of a query method is an `AggregateReference` too; IntelliJ IDEA reports a plain UUID there |
| MongoDB | `@DocumentReference(lazy = true)` | reading the UUID back loads the user, one query for every note of a list, with the hash of the password (tried) |

What is given up is a query that joins a note with its user, such as a list of notes with the names of their creators. No function needs it now; one that does, such as sharing in 06, reads the names through the service of the users, as it would have to after the division into services. The foreign key stays in the schemas, so PostgreSQL and MySQL still refuse a note of a user who does not exist, and MongoDB does not.

## Keys and uniqueness

- **A UUID on MySQL.** MySQL has no type for it. Hibernate writes `binary(16)` by itself, while Spring Data JDBC writes text, which does not fit, so it needs two converters in a bean `JdbcCustomConversions`. PostgreSQL needs nothing.
- **A UUID in MongoDB.** `spring.mongodb.representation.uuid` is `unspecified` by default and is set to `standard`. The settings of the connection begin with `spring.mongodb`, and only those of Spring Data with `spring.data.mongodb`; the older names of the connection under `spring.data.mongodb` still appear in the metadata of Spring Boot.
- **The unique index of MongoDB** is created from `@Indexed(unique = true)` only with `spring.data.mongodb.auto-index-creation=true`. Without it two users with one name are stored without an error.
- **A new record** is recognised by its empty version, because the application gives the key. A mapped class with a version set in advance would be taken for a stored one.

## Dates

- **The precision.** PostgreSQL keeps microseconds, MySQL whole seconds unless the type names more, and MongoDB milliseconds. The service truncates the moment to milliseconds and the columns have the same precision, so the date in memory equals the stored one.
- **MySQL with Spring Data JDBC.** `datetime` has no time zone, and by default Spring Data JDBC takes it for the local time of the JVM without an error. The adapter has two converters, and a test reads one date in two time zones; the reasons are in [one-application-several-stores.md](one-application-several-stores.md#dates-in-universal-time).

## A violated constraint and transactions

Every technology reports a taken key or username as a `DataIntegrityViolationException`, so the shared code sees no difference. To name the cause, the adapter asks afterwards whether the username is taken.

This second query needs a transaction of its own: PostgreSQL accepts no further statement in a transaction that has failed. **A `@Transactional` on the service around the creation of a user would break this answer**, so the services have none, and every operation of the storage is one transaction. An action that writes several records needs a decision of its own; a standalone server of MongoDB, as in 01, supports no transactions at all.

## What MongoDB does not guard

- There is no foreign key, no `not null` and no length of a column. The value objects and the constructors of the domain are the only guard.
- Every document holds the field `_class` with the full name of its mapped class, so the name of a class or a package gets into the data. What a renaming does to stored documents has not been tried; to be considered before the first real deployment.

## Checking a change

`./gradlew check` runs the same tests with every storage, whichever one is selected, and needs Docker. `./gradlew test` covers only the selected one, so it says nothing about the others. A test that only creates and reads would not have shown the query for every note in MongoDB: it was seen in the log of the driver, with `logging.level.org.mongodb.driver.protocol.command=DEBUG`; for Hibernate the same is `logging.level.org.hibernate.SQL=DEBUG`.

## Sources

- The results above come from the tests of 01 and from the logs of the drivers.
- The conditions of the auto-configuration, the names and the defaults of the settings were read in the files of Spring Boot 4.2.0: `DataMongoRepositoriesAutoConfiguration` and the metadata of `spring-boot-mongodb` and `spring-boot-data-mongodb`.
