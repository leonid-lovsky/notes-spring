# notes-spring

One application for notes that grows from a monolith to a distributed system in 76 stages, a directory for each. It is a portfolio of Spring and an experiment in the ideal architecture. Only `01-monolith` has code; the other stages hold a `README.md` with their plan.

This file holds what is needed at every task, at most 200 lines and 12 KB. Everything else stands in the file of its subject; the section that the table names is read before the first change, not the whole file:

| Task | Read first |
|---|---|
| any work on 01, "что дальше?" | `01-monolith/README.md`, "Now"; from "Open questions" only what "Now" or the task names |
| a module or a boundary | `ARCHITECTURE.md`, from "The foundation" to "What may depend on what" |
| the model, a storage, the schema, an interface, an error | `ARCHITECTURE.md`, the section of the subject |
| Java, names, dependencies, tests, documents | `docs/conventions.md`, the section of the subject |
| pages, REST API and their tests | `docs/conventions.md`, "The web, as in the Spring PetClinic" |
| a new or changed test | `docs/notes/spring-tests.md`, "Adapters and their tests"; the rest for a new kind of test |
| a stage, its order, a new technology | the table of `README.md`; `docs/roadmap.md`; `docs/adr/0001-evolution-in-stages.md` is searched for the stage or the technology |
| a commit, "проверь", "выводы" and the like | `docs/notes/working-together.md`, "Topics, records and commits" and "The check of the structure" |
| another word of command | `docs/notes/working-together.md`, "What the author gives" |
| a technology or a concept in question | its note in `docs/notes/` |

## Commands

Run in `01-monolith`. `build`, `bootRun` and the tests of a storage need Docker; the tests start their own servers.

```
./gradlew build
./gradlew :note-storage-jpa:test
./gradlew :core-application-jpa:test --tests '*StorageTests' :core-application-jdbc:test --tests '*StorageTests' :core-application-mongodb:test --tests '*StorageTests'
./gradlew :core-application-jpa:test --tests '*ModularityTests' --tests '*ArchitectureTests'
./gradlew :core-application-jpa:bootRun
SPRING_PROFILES_ACTIVE=database-postgresql ./gradlew :core-application-jpa:bootRun
```

- `build` runs before every commit, without `clean`. Its result is read before the commit, which is a command of its own.
- The application runs against a real server, MySQL by default; the commands are found with `grep "docker run" 01-monolith/README.md`. `bootTestRun` is never used.
- The starting points are `core-application-jpa`, `core-application-jdbc` and `core-application-mongodb`. A change of a storage is tested in all five combinations of a technology and a DBMS: with the command for `*StorageTests` while working, with `build` before the commit.

## Stack

Java 25 (only LTS), Spring Boot 4.2, Gradle with the Groovy DSL, Spring MVC with Thymeleaf and Bootstrap, a REST API with HTTP Basic and OpenAPI, Spring Security, Spring Data JPA, JDBC and MongoDB, MySQL, PostgreSQL and MongoDB, jMolecules, ArchUnit, Spring Modulith, NullAway, Testcontainers.

## Boundaries

The path of a module is function, layer, technology: `note/storage/jpa` is the module `note-storage-jpa` and the package `note.storage.jpa`.

- `user` and `note` do not know each other. The only exception in the code is `note/listener/spring`, which hears the event of a deleted user.
- `core` holds what the functions share and knows none of them, except in `core/application`, where an application is put together.
- `domain`, `service`, `storage` and `security` of a function use only the JDK, jMolecules, JSpecify and `core/exception`. They take neither the time nor a new identifier by themselves.
- `web` uses `domain` and `service`, never `storage` or `security`.
- A new technology adds an adapter and changes no file of the core.
- Rules of the application stand in the model and the services, never in a controller or a template. A rule of a value stands once, in its constructor.
- Every operation of a service on a note takes the creator; a note of another user is answered like a missing one.
- Tables of two functions have no foreign key; the only key is the UUID; dates are UTC.
- The REST API grows only by addition once 03 has fixed it. An entity never goes into an answer.

The compiler, `ArchitectureRules`, `ModularityTests` and NullAway check most of this. A check that fails shows a mistake in the code: it is never weakened or suppressed to make the build pass.

## Code

- No comments, no `switch`, no private methods, no private constructors, no Lombok. No new nested classes; the four converters in `MySQLJDBCConfiguration` are the only ones.
- Models are records, and every field has a type of its own. A type that holds a text of the user hides it in `toString`.
- A package is `@NullMarked` in its `package-info.java`; `@Nullable` stands only where `null` is a value.
- The result of a call goes into a named variable before it is passed on.
- Fields are accessed through `this.`; injection goes through the constructor; implementations are not public.
- Abbreviations are in capitals: `JPANoteStorage`, `creatorUUID`; only `Id` is not.
- Constants are private in the class that uses them. Lines are not wrapped. One blank line follows the line that opens a class.
- `implementation` only for what the module imports, otherwise `runtimeOnly`; `api` only for jMolecules in `user/domain` and `note/domain`.
- Every text of the pages is a message in English and Russian, in `core/web/messages`.
- The web follows the Spring PetClinic and the Spring PetClinic REST, even against the rules above.

## Simplicity

The structure above is radical on purpose. Inside it nothing is written in advance; the border is explained in `docs/adr/0002-radical-structure-without-speculative-code.md`.

- An interface is written for an action in `service`, for an operation in `storage` and for a need in `security`. Any other needs two implementations that are in use.
- No common ancestor, generic service, generic repository or universal entity. The types of jMolecules are the only ancestors of the model.
- No command object, mapper class, builder or facade around a single call. The conversion stands in the mapped class, as in `JPANote`.
- A pattern comes where a repeated choice or a second responsibility exists now, not where one may come.
- No method, parameter, field, setting, event or message without a caller in the same change.
- No second check of what a type guarantees already.
- No bean that Spring Boot configures by itself, and no property that changes nothing; a trial without it decides.
- No new library and no technology of a later stage. No task, plugin or rule of Gradle of our own; a need for one is proposed in words.
- No cache, asynchronous call, retry or tuning without a measurement.
- A new module only for a new adapter, for a part that is replaced separately or for one with a reason to change of its own.
- Before a type or a file is added: does it draw a boundary of the foundation, or does the present function fail without it? If neither, it is left out.

## Examples to follow

The modules are in `01-monolith`.

| For | Module | Class |
|---|---|---|
| an entity and a value | `note/domain` | `Note`, `NoteContent` |
| an action | `note/service`, `note/service/spring` | `CreateNoteService`, `SpringCreateNoteService` |
| a need of a storage | `note/storage` | `CreateNoteStorage` |
| an adapter of a storage | `note/storage/jpa` | `JPANoteStorage`, `JPANote` |
| a page with a form | `note/web/thymeleaf` | `NoteController`, `NoteForm`, `NoteFormValidator` |
| the API | `note/web/rest`, `core/web/rest` | `NoteRESTController`, `RESTExceptionHandler` |
| a test for every storage | `note/service/spring`, test fixtures | `NoteStorageTests` |
| a rule of the architecture | `core/archunit` | `ArchitectureRules` |

## Work with the author

- Answers are in Russian, literary and brief: the recommendation first, then the thought in plain words, an example from the code, and only then the term. The repository is in English.
- **Code is changed only on an exact instruction that names the action, or on the word "рекомендации".** A question, an observation, an agreement with an idea or an emotion is answered and changes nothing. "Делай" after a named step means exactly that step: code, test, build, documentation, commit.
- A step can be read in 10 to 15 minutes and holds one kind of change. The next step is neither started nor proposed without a command.
- "Что дальше?" is answered with one action from "Now", the options and a recommendation, without a plan and without a change.
- "Проверь" means the whole project by the lists of `docs/notes/working-together.md`: breaches of recorded rules are corrected, decisions are asked.
- "Рекомендации" means: look through the project, its tests included, for an architecture and a structure that would improve it, apply them one commit at a time, then do the sequence of the next line. A change of the foundation, of a recorded rule or of the behaviour, a new function or technology is only named. The order of the steps is in `docs/notes/working-together.md`, "The improvements".
- "Выводы", "фиксируй", "подумай", "до завтра" and the like mean one sequence: think the open questions through, review the repository, correct the documentation, write down the conclusions and the lessons, correct the memory, build, commit, push, report in a few lines.
- A finished step is committed and pushed at once, on the branch `auth`, with Conventional Commits in English. What does not build is named and not committed.
- Changes that the assistant did not make are never reverted, and are committed only at the word of the author. `.idea/`, `.claude/` and secrets are never committed.
- Decisions of architecture are the author's. One question is taken at a time: the problem, the options with their price, a recommendation. Only words such as "решено" or "берём" close it; a recommendation is never recorded as a decision. A deferred topic is not mentioned.
- A command that contradicts a recorded rule is carried out, and the contradiction is named at once.
- Before a change every file that it touches is read, and an earlier solution is looked for in the project and under the tag `legacy-2026-11`.
- Versions, names and behaviour of libraries are checked in the documentation or the jar of the version in use, a doubt by a trial on a copy, never from memory. A link that the author sends is read first.
- The report says what was done, how it was checked and what is not certain.

## Documentation

- A rule or a decision is written once, in the file of its subject, and linked from the others; the table of places is in `docs/conventions.md`, "Documentation".
- A change of the code corrects the documents that describe it in the same commit: "Now" in the `README.md` of the stage, `ARCHITECTURE.md`, `docs/notes/spring-tests.md`.
- A new decision after a commit gets a record in `docs/adr/`. Dates are taken from `date`.
- A rule enters this file only if it is needed at every task and can be checked.
