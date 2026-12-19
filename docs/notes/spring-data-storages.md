# Storages with Spring Data JPA, JDBC and MongoDB

Stage 01 stores its data with Spring Data JPA, Spring Data JDBC or Spring Data MongoDB behind the same two interfaces. This note collects the differences and pitfalls met while the three were built, most of which cause no error at the place where they arise. The architecture and its reasons are in [one-application-several-stores.md](one-application-several-stores.md), the annotations in [data-annotations.md](data-annotations.md), and versions and dates in [versions-and-timestamps.md](versions-and-timestamps.md).

Everything here was observed on 18 December 2026 with Spring Boot 4.2.0, Hibernate 7.4.15, Spring Data JDBC 4.2.0, Spring Data MongoDB 5.2.0, PostgreSQL 18, MySQL 9.7 and MongoDB 8.0, unless a sentence says otherwise.

## Auto-configuration

- **Spring Boot configures what it finds on the class path.** With the three technologies in one application each of them has to switch off the others. Stage 01 therefore puts only one into a build.
- **Switching off the client does not switch off the repositories.** Without `MongoAutoConfiguration` the repositories of MongoDB were still set up, and the application failed with `No bean named 'mongoTemplate' available`. They have a setting of their own, `spring.data.mongodb.repositories.type=none`; JPA and JDBC have `spring.data.jpa.repositories.enabled` and `spring.data.jdbc.repositories.enabled`.
- **A test starter brings its technology.** `spring-boot-starter-data-mongodb-test` depends on `spring-boot-starter-data-mongodb`, so a common list of test dependencies with it would put MongoDB into the tests of JPA as well. The module `application` therefore has no test starter of a storage, and a container of Testcontainers is created only if the library of its storage is present (`@ConditionalOnClass`).
- **The settings of a technology travel with its module.** `application.properties` imports `application-storage.properties` from the class path, and every technology has this file, also JDBC, which needs no settings, so that the import can be required: an optional one would miss a renamed file without a message. The name starts with `application-`, because IntelliJ IDEA does not recognise another one as a file of settings and reports every line as unused.
- **An imported file can switch a profile on.** `spring.profiles.include=mongodb` in the imported file of `data-mongodb` loads `application-mongodb.properties`, and the default profile `postgresql` is then not used.

## The reference from a note to its creator

| Technology | How the reference is kept | What to watch |
|---|---|---|
| JPA | `@ManyToOne`, lazy | the key is read without a query only through a public getter named after the field |
| JDBC | `AggregateReference` | the parameter of a query method is an `AggregateReference` too |
| MongoDB | the plain UUID | no check that the user exists |

- **JPA.** The getter of the key was first visible only in its package, and reading the key of the reference ended in a `LazyInitializationException`; with `public` the same code needs no query. The getter is `getUuid()` for the field `uuid`, an exception from the rule that abbreviations are written in capitals.
- **JDBC.** `findByCreator(UUID)` worked as well, but IntelliJ IDEA reports it, because the property is an `AggregateReference`.
- **MongoDB.** `@DocumentReference(lazy = true)` stores only the UUID, but reading this UUID back loads the user, one query for every note of a list. It brings the hash of the password into memory as well.

## Keys and uniqueness

- **A UUID on MySQL.** MySQL has no type for it. Hibernate writes `binary(16)` by itself, while Spring Data JDBC writes text, which does not fit, so it needs two converters in a bean `JdbcCustomConversions`. PostgreSQL needs nothing.
- **A UUID in MongoDB.** `spring.mongodb.representation.uuid` is `unspecified` by default and is set to `standard`. The settings of the connection begin with `spring.mongodb`, and only those of Spring Data with `spring.data.mongodb`; the older names of the connection under `spring.data.mongodb` still appear in the metadata of Spring Boot.
- **The unique index of MongoDB** is created from `@Indexed(unique = true)` only with `spring.data.mongodb.auto-index-creation=true`. Without it two users with one name are stored without an error.
- **A new record** is recognised by its empty version, because the application gives the key. A mapped class with a version set in advance would be taken for a stored one.

## Dates

- **The precision.** PostgreSQL keeps microseconds, MySQL whole seconds unless the type names more, and MongoDB milliseconds. The service truncates the moment to milliseconds and the columns have the same precision, so the date in memory equals the stored one.
- **MySQL with Spring Data JDBC.** `datetime` has no time zone, and the date is read in the time zone of the JVM without an error, so a JVM in UTC, such as in many containers, hides the mistake. The adapter has two converters, and the tests use a date that does not exist in the local time of Jerusalem, where summer time begins; the reasons are in [one-application-several-stores.md](one-application-several-stores.md#dates-in-universal-time) (tried on 19 December 2026).

## A violated constraint and transactions

Every technology reports a taken key or username as a `DataIntegrityViolationException`, so the shared code sees no difference. To name the cause, the adapter asks afterwards whether the username is taken.

This second query needs a transaction of its own: PostgreSQL accepts no further statement in a transaction that has failed. **A `@Transactional` on the service around the creation of a user would break this answer**, so the services have none, and every operation of the storage is one transaction. An action that writes several records needs a decision of its own; a standalone server of MongoDB, as in 01, supports no transactions at all.

## What MongoDB does not guard

- There is no foreign key, no `not null` and no length of a column. The check of the storage interface (`@Validated` and `@Valid`) and the constructors of the domain are the only guard.
- Every document holds the field `_class` with the full name of its mapped class, so the name of a class or a package gets into the data. What a renaming does to stored documents has not been tried; to be considered before the first real deployment.

## Checking a change

`./gradlew check` runs the same tests with every storage, whichever one is selected, and needs Docker. `./gradlew test` covers only the selected one, so it says nothing about the others. A test that only creates and reads would not have shown the query for every note in MongoDB: it was seen in the log of the driver, with `logging.level.org.mongodb.driver.protocol.command=DEBUG`; for Hibernate the same is `logging.level.org.hibernate.SQL=DEBUG`.

## Sources

- The results above come from the tests of 01 and from the logs of the drivers.
- The conditions of the auto-configuration, the names and the defaults of the settings were read in the files of Spring Boot 4.2.0: `DataMongoRepositoriesAutoConfiguration` and the metadata of `spring-boot-mongodb` and `spring-boot-data-mongodb`.
