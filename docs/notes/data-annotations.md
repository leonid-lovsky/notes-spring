# Annotations for data and their checks

The annotations around data come from several owners, often share a name and fail silently when they are put in the wrong place. This note explains why they differ, who reads each of them and which mistakes produce no error. Timestamps, versions and the history are described in [versions-and-timestamps.md](versions-and-timestamps.md), validation in [jakarta-validation.md](jakarta-validation.md) and the mapping of columns in [hibernate-mapping-and-schema.md](hibernate-mapping-and-schema.md).

The results marked "tried" were observed on 15 December 2026 in a separate application with Spring Boot 4.2.0, on PostgreSQL 18 and MongoDB 8.0. The rest comes from the sources of the libraries and from the documentation named at the end.

## Why there are so many differences

An annotation does nothing by itself. It is a mark on the code, and it acts only when some library looks for exactly this mark, at a certain moment. Every question about an annotation is therefore answered by three others: who reads it, when, and what happens when nobody does. In the last case there is usually no error.

The differences follow from the owners, each of whom solves a task of its own:

| Owner | What it is | Why it has annotations of its own |
|---|---|---|
| Jakarta Persistence, Validation, Transactions | specifications with several implementations | they state what every implementation must support, and Persistence covers relational databases only |
| Hibernate ORM | an implementation of Jakarta Persistence | it adds what the specification lacks, such as `@CreationTimestamp` |
| Spring Framework | a framework that works without Jakarta EE | its `@Transactional` and `@Validated` offer more than the standard ones |
| Spring Data | one programming model over many stores | a store such as MongoDB has no Jakarta Persistence, so a common `@Id`, `@Version` and `@Transient` are needed |
| JSpecify | an agreement of several vendors on `null` | Java has no such mark, and every tool used to bring its own |

In JPA the entity is read by Hibernate, so Spring Data leaves the mapping to the annotations of Jakarta. A document is read by Spring Data MongoDB itself, which looks only for its own. Auditing is not a part of Jakarta Persistence, so the annotations of Spring Data for dates and authors serve both.

## Equal names

The import decides which annotation is meant, and a wrong one compiles. Putting both on one field does not help with `@Version`: Spring Data JPA then refuses to start (tried), as [one-application-several-stores.md](one-application-several-stores.md) describes.

| Name | For an entity of JPA | For a document of MongoDB | The wrong one |
|---|---|---|---|
| `@Id` | `jakarta.persistence` | `org.springframework.data.annotation` | in a document the field is an ordinary one, and every `save` creates another document (tried) |
| `@Version` | `jakarta.persistence` | `org.springframework.data.annotation` | no protection: the version stays `null` (tried in both directions) |
| `@Transient` | `jakarta.persistence` | `org.springframework.data.annotation` | the field is stored (tried in both directions) |
| `@Column`, `@Field` | `@Column` of `jakarta.persistence` | `@Field` of Spring Data MongoDB | `@Column` is ignored in a document, its `name` included (tried) |
| `@Transactional` | `org.springframework.transaction.annotation` | the same | `jakarta.transaction` works too, with fewer attributes |
| `@Nullable` | `org.jspecify.annotations` | the same | `org.springframework.lang` is deprecated since Spring Framework 7; `jakarta.annotation` is another one |
| `@NotNull`, `@NonNull`, `@Nonnull` | see the section on `null` | the same | the first is checked by a validator, the others are only information |
| `@Audited` | Hibernate and Envers have one each | none | they keep different logs |

## What a store guarantees

`@Column(nullable, unique, length)` describes a column. It creates a constraint only when Hibernate generates the schema; with a hand-written schema the constraint has to be written there as well.

- `null` in a column with `nullable = false` and a text longer than `length` reached PostgreSQL, which rejected them: `DataIntegrityViolationException` (tried, with the validation starter present).
- In MongoDB `@Indexed(unique = true)` does not create the index by default, so equal values were stored (tried). The index is created by hand or with `spring.data.mongodb.auto-index-creation=true`.

## `@Transactional`

| | Spring | Jakarta |
|---|---|---|
| default rollback | `RuntimeException` and `Error` | `RuntimeException` |
| a checked exception | the changes are committed (tried) | the changes are committed (tried) |
| to change it | `rollbackFor`, `noRollbackFor` | `rollbackOn`, `dontRollbackOn` |
| read only, isolation, timeout, choice of the manager | yes | no |

Both are read by Spring and work through a proxy around the bean. What follows from it:

- A call from inside the same class goes past the proxy: no transaction is started, and the row written before the exception stayed (tried).
- A managed entity that was changed is written at the end of the transaction without `save` (tried). Without a transaction the same change is lost without an error (tried), and with `readOnly = true` as well (tried).
- A method that catches the exception of an inner method with a transaction of the same scope still fails at its end with `UnexpectedRollbackException` (tried), because the common transaction is already marked for rollback.
- A transaction belongs to one manager. In an application with JPA and MongoDB a rollback left the document of MongoDB in place (tried). For MongoDB transactions are off until a `MongoTransactionManager` is declared.
- It does not prevent a lost change: two transactions may read the same state one after another, which is the task of `@Version`.

## Validation

A constraint is checked only where something starts a check. Without `@Validated` on the interface or the class of a service neither a constraint nor `@Valid` on a parameter does anything:

| On a bean such as a service | Interface and class without `@Validated` | Interface or class with `@Validated` |
|---|---|---|
| `@NotBlank String name` | accepted (tried) | `ConstraintViolationException` (tried) |
| `@Valid Form form` | accepted (tried) | `ConstraintViolationException` (tried) |
| `@Validated Form form` | accepted (tried) | not tried |
| `Form form` without `@Valid` | accepted | accepted (tried) |
| a call from the same class | accepted | accepted (tried) |

- A nested object is checked only with `@Valid` on its field, and the elements of a list with `List<@Valid Child>` (tried).
- `@Size`, `@Pattern`, `@Email`, `@Min` and the other constraints except `@NotNull`, `@NotBlank` and `@NotEmpty` accept `null`. A required value needs one of these three next to them.
- `@NotNull` accepts an empty text, `@NotEmpty` accepts spaces, `@NotBlank` accepts neither.
- In a controller of Spring MVC `@Valid` on the form object is enough, because Spring MVC itself starts the check. A violation without a `BindingResult` after the object gives `MethodArgumentNotValidException`, a violated constraint directly on a parameter `HandlerMethodValidationException`. `@Validated` on the class of a controller is not needed and replaces this support with the proxy.
- An entity is checked by Hibernate before it is written. A document of MongoDB is not: it was stored with a text too long and with `null` in a `@NotNull` field (tried), until a `ValidatingEntityCallback` is declared as a bean.

## `null`

| Annotation | Meaning | Checked at run time |
|---|---|---|
| `@NotNull` of Jakarta Validation | the value must not be `null` | yes, where a check is started |
| `@Column(nullable = false)` | the column takes no `null` | by the DBMS, if the schema says so; by Hibernate without the validation starter |
| `@Nullable`, `@NonNull` of JSpecify | information for the compiler, the editor and the reader | no: `null` passed to a `@NonNull` parameter was accepted (tried) |
| `@NullMarked` of JSpecify on a package | everything not marked `@Nullable` is not `null` | no, with the exceptions below |
| `@Nonnull`, `@Nullable` of `jakarta.annotation` | the same kind of information | no |

In a few places Spring does read the information about `null`:

- A repository of Spring Data in a package marked `@NullMarked` in `package-info.java` throws `EmptyResultDataAccessException` when a method without `@Nullable` finds nothing, and `IllegalArgumentException` for an argument that is `null` (tried). The same mark on the interface of the repository alone had no effect (tried).
- A constructor parameter marked `@Nullable` receives `null` when there is no such bean (tried).

`@Nullable` and `@NotNull` on the same field do not contradict each other. In a form object `@Nullable` says that the field is `null` before the form is filled, and `@NotNull` or `@NotBlank` that the submitted value must be present.

## Mistakes without an error

| What was written | What was expected | What happens |
|---|---|---|
| an annotation of the wrong owner | the usual behaviour | it is ignored |
| `@UpdateTimestamp` or `@LastModifiedDate` instead of `@Version` | protection against a lost change | the last save wins |
| a version from the form set on the entity that was just read | a conflict | no conflict: the change was saved and the set value ignored (tried) |
| `@Modifying` with `@Query` | a new version and date | both stay as they were (tried) |
| `@CreatedDate` without auditing | a date | `null` (tried) |
| a document with an identifier of its own and without `@Version` | an error for a taken identifier, a date of creation | `save` overwrites the document, `@CreatedDate` stays `null` (tried) |
| `@Transactional` and a checked exception | a rollback | the changes are committed |
| `@Transactional` or `@Validated` and a call from the same class | a transaction, a check | neither |
| constraints on a parameter without `@Validated` on the interface or the class | a check | none |
| `@Size` or `@Pattern` alone | `null` is rejected | `null` is accepted |
| constraints on a document of MongoDB | a check before it is stored | none |
| `@NonNull` of JSpecify | an exception for `null` | none |

A safe habit is a test that breaks the rule on purpose: an annotation that nobody reads passes every test in which the data are right.

## Where each one belongs in this project

| Task | Annotation and place |
|---|---|
| rules of a value | constraints composed into one annotation, on the form, the parameter of the service and the entity |
| check of a form | `@Valid` on the form object in the controller |
| check of a service | `@Validated` on the interface of the service, next to the constraints of its parameters |
| transaction | `@Transactional` of Spring on the methods of the service |
| description of a column | `@Column`, repeated by the hand-written schema |
| protection against a lost change | `@Version` with a `Long` |
| `null` as information | `@Nullable` of JSpecify |

## Sources

- [Using `@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) and [Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html), Spring Framework
- [Java Bean Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html) and [Validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) in Spring MVC, Spring Framework
- [Null-safety](https://docs.spring.io/spring-framework/reference/core/null-safety.html), Spring Framework
- [User guide](https://jspecify.dev/docs/user-guide/), JSpecify
- [Sessions and Transactions](https://docs.spring.io/spring-data/mongodb/reference/mongodb/client-session-transactions.html) and [Lifecycle Events](https://docs.spring.io/spring-data/mongodb/reference/mongodb/lifecycle-events.html), Spring Data MongoDB
- The Javadoc of `jakarta.transaction.Transactional` 2.0.1, of the constraints of Jakarta Validation 3.1.1 and of `org.springframework.transaction.annotation.Transactional` 7.1.0
