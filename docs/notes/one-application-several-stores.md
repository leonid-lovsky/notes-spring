# One application over several stores

The application should run on PostgreSQL, MySQL or MongoDB, with the store chosen by configuration. This note explains what can be shared between Spring Data JPA and Spring Data MongoDB, what cannot, and at which moment the store can be chosen. The annotations themselves are compared in [data-annotations.md](data-annotations.md).

The results marked "tried" were observed on 15 December 2026 in a separate application with Spring Boot 4.2.0, on PostgreSQL 18 and MongoDB 8.0: two classes, a note and its owner, with the annotations of both technologies, and a repository for each that extends `ListCrudRepository`.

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

The contract test is what makes the behaviour equal: every adapter passes the same cases, such as an outdated save, a taken identifier, a save without a change and the notes of one owner.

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
- [Profiles](https://docs.spring.io/spring-boot/reference/features/profiles.html), Spring Boot
- [`AbstractRoutingDataSource`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/datasource/lookup/AbstractRoutingDataSource.html), Spring Framework
- [Application Context Services](https://docs.spring.io/spring-cloud-commons/reference/spring-cloud-commons/application-context-services.html), with `@RefreshScope`, Spring Cloud Commons
- `JpaPersistentEntityImpl.verify` in Spring Data JPA 4.2.0, which rejects the second `@Version`
