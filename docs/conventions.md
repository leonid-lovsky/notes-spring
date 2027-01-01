# Conventions

This file says how the code, the tests, the build and the documentation of the project are written, and why. The section of a subject is read before that subject is changed. The short list that is needed at every change is in `CLAUDE.md`; the structure of the application is in [ARCHITECTURE.md](../ARCHITECTURE.md).

## Where a rule comes from

The project is strict: in all of its parts it follows the known conventions, standards and specifications as far as possible. They are asked in this order:

1. the specification, the RFC or the standard;
2. the documentation of Spring and of the tool, such as Gradle;
3. the Spring PetClinic and the Spring PetClinic REST;
4. the common style of Java.

They outweigh tutorials and proposals of the author and the assistant. A rule of the project may be stricter than a convention or fill what it leaves open, and a deviation has a stated reason. The author kept these departures: abbreviations in capitals, code without Javadoc, the smallest use of `api` and lines that are not wrapped, for good, and the language and the titles of the pages until the publication. The review is in [architectural-approaches.md](notes/architectural-approaches.md#the-strict-project-the-review-of-the-rules).

Technical decisions follow these priorities:

1. **Auto-configuration of Spring Boot.** Standard starters and properties are used. A bean of the project's own is allowed only when a task cannot be solved without it, and the reason is stated.
2. **KISS and DRY.** KISS asks that the code is simple to read, and not that there are few modules. When the two conflict, the option that keeps auto-configuration and avoids duplication wins; when both options keep it, the simpler one wins. Which abstractions are left out is listed in [CLAUDE.md](../CLAUDE.md#simplicity), "Simplicity"; the list binds every developer and not only the assistant.
3. **Least astonishment.** Between options that are equally simple, like parts look alike and behave alike, and a difference that remains has a reason the reader can see. Every starting point of 01, for example, names the profiles of its pages, its storage and its DBMS in the same order.
4. **Defaults first.** A project starts from what its generator produces, Spring Initializr for a stage and `gradle init` for a plain Gradle project, and keeps the default behaviour of its tools. An adaptation is a step of its own, motivated by a problem of the default that has been seen in work. A known issue of a default is recorded, a compromise in ADR 0001 and a warning in "Known warnings" of the stage.
5. **The popular tool.** The choice is made only among the most popular tools for the task, as [roadmap.md](roadmap.md#technologies) explains.

Three published standards bind the application: the principles of object-oriented programming, SOLID, KISS and DRY for the code, from 01 on; OWASP ASVS 5.0.0 for the security, as [ARCHITECTURE.md](../ARCHITECTURE.md#passwords-and-security) says; and The Twelve-Factor App for building, configuring and running, which 24 reaches, every earlier deviation being a known limitation of its stage. The reasons are in [ADR 0001](adr/0001-evolution-in-stages.md).

Facts about Spring, whether a starter exists, its name, its version and its status, are checked against Spring Initializr, docs.spring.io and GitHub spring-projects, never from memory and never through the search of Maven Central, whose index lags behind.

## Files

These rules hold for every format, including the files that a generator produces, which are brought in line after generation.

- Indentation is four spaces. `.editorconfig` holds what every editor can apply.
- A line is not wrapped because of its length. A long line is a sign: its cause, such as a class with too many dependencies, is looked for first and removed where that makes the code clearer. A chain of calls stands with one call on a line.
- Two blank lines never stand in a row, and a file ends with exactly one line break.
- Exactly one blank line follows the line that opens a class. No blank line precedes a closing brace, except in an empty body, which holds exactly one blank line.
- A file says what its reader needs once, in the place where it belongs, and leaves the details to the file that describes them.

## Java

- **No comments.** Code that needs one is not right yet: a name, a variable or another division says it, and the reason of a decision stands in the documentation. What only a tool reads is no comment in this sense: `@thymesVar`, `suppress inspection`, and the sentence in a file of settings that would otherwise be empty.
- **One function for each part.** A part is divided while it has more than one reason to change, and no further, so that it can be named without "and", taken out and replaced without opening its neighbours. Where no precise name can be found, the content is mixed and is divided first. What is complex comes from how simple parts are put together, and never from a part itself.
- **Clear to a beginner.** A plain guard `if` is preferred to a clever construction that hides the branch.
- **No nested calls.** The result of a call first goes into a variable whose name says what the result is. A call that only returns a value that already exists, such as a getter or `Customizer.withDefaults()`, is passed directly. The supplier of `orElseThrow` stays one expression, even when the line becomes long.
- **No `switch`, no private method, no private constructor.** They often hide a repeated choice and a second responsibility; polymorphism, a strategy, a value object or a class of its own takes their place, chosen for the place where it is needed and as clear as what it replaces. The exceptions are `th:switch` in `error.html` and `inputField.html`, the way of the Spring PetClinic. The candidates are in [architectural-approaches.md](notes/architectural-approaches.md#patterns-in-place-of-switch-and-private-methods).
- **No code smell because it is usual.** A smell stays only if its remedy would make another one, if a framework requires it inside an adapter, or if the result would be less clear to a beginner; then it stands with its reason in [code-smells.md](notes/code-smells.md).
- **No circles.** Classes and packages never refer to each other in a circle.
- **Nested classes are avoided**, so that every type stands in a file of its own. Proposed by the author on 31 December 2026 and to be considered; until it is decided no new one is added. Not every language has them, and the core is to be moved to any language with ease; a nested class is not seen in the tree, gives its file a second responsibility and shares its private members with the class around it. Recommended for the whole project and not only for the core, which has none; the only ones are the four converters of `MySQLJDBCConfiguration`.
- An instance field is always accessed through `this.`.
- A getter, an operation or a parameter is added together with the first code that needs it.
- An enum is a flat list of names without fields; what its values allow is kept in a separate mapping, so that a new value never needs a new flag column or field in every layer.
- **Constants** are `private` in the class that uses them; there are no files of constants. One is visible to others only when another class needs the same value for the same reason, such as `Username.MAX_CHARACTERS`, and then it stands in the class whose rule it is. A number or a text whose meaning is not evident gets a name. A text that is used once and explains itself stands in its place, such as `@Column(name = "created_at")`, `Objects.requireNonNull(id, "id")` or a key of a message.
- The attributes of an annotation are written in the order in which the annotation declares them.
- A regular expression is an extended one of POSIX (ERE), with another feature of Java only where it makes the expression clearer; it causes no warnings in the editor, and similar rules have expressions of the same form.
- Every package has a `package-info.java` with `@NullMarked`.

The rules about style are guidelines: when one conflicts with Spring's own templates or generated code, the convention of Spring wins and the rule is corrected.

## Names

- Abbreviations in identifiers are in capitals, such as `JPANoteStorage`, `creatorUUID` and `NoteRESTController`, except `Id`.
- A layer has one word, which stands in the module, the package and the ending of the interface: `note/service`, `note.service`, `CreateNoteService`.
- An action is named after the operation and the entity: `CreateUserService`, and `ReadNotesService` when it returns a list.
- An implementation puts its technology in front: `SpringCreateNoteService`, `JPANoteStorage`, `SpringSecurityPasswordHasher`. An implementation of an interface of Spring is named after its source of data, such as `StorageUserDetailsService`. `UserServiceImpl` says nothing about what tells an implementation apart.
- The first word of a value says whose it is, such as `NoteContent`, and is left out only where the word can belong to nothing else, such as `Password`.
- A limit or a quantity says in what it is measured: `PASSWORD_MAX_CHARACTERS` and not `PASSWORD_MAX_LENGTH`.
- Parts with like content have like names and a like structure, and a difference in a name stands for a difference in the content.
- A name that leaves the code, a table, a column, an address, a field of an answer or the class in `_class` of MongoDB, is behaviour and is not changed as a mere name.
- A structure and its names are looked for in known projects before they are proposed.

## The web, as in the Spring PetClinic

Everything that belongs to the web, the modules `web/thymeleaf` and `web/rest` and their tests, is done as in the [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) and the [Spring PetClinic REST](https://github.com/spring-petclinic/spring-petclinic-rest), even where this departs from the other rules of this file. The matching files are opened before anything is written. A departure needs a written reason: a requirement that the PetClinic does not have, a decision of the author about this very place or a recommendation of the documentation of Spring. The reasons stand in [one-application-several-stores.md](notes/one-application-several-stores.md#implementation-and-interfaces-as-in-the-spring-petclinic).

- The addresses and the methods of the pages follow the PetClinic, such as `GET` and `POST /notes/{noteId}/edit`, and those of the API the PetClinic REST, such as `PUT /api/notes/{noteId}`.
- Each form has a form object and a `Validator`, set in `@InitBinder`, which tries to create the values and shows the first broken rule of each field.
- The templates stand in directories by function, with their texts in `th:text`, the frame in the fragment `layout` and a field in the fragment `inputField`. Every text is a message in English and Russian.
- The language is kept in the session and changed with `?lang=`; a saved record is confirmed by a flash attribute.
- The styling is Bootstrap from a WebJar, without a style sheet of the project.
- HTML attributes follow the templates of Spring, including `type="text"`, `type="submit"` and `required` on the inputs of a login form.

Outside the web the two projects are an example and no rule.

## Dependencies and modules

Every dependency is declared with the kind that says who needs it, and one question decides: does the code of the module import its classes?

| Kind | When |
|---|---|
| `implementation` | the code of the module imports its classes |
| `runtimeOnly` | only the running application needs it, such as every part of a starting point |
| `api` | a module that uses this one does not compile without the class although it does not import it: jMolecules in `user/domain` and `note/domain`, and nothing else |
| `compileOnly` | the running application does not need it; not used at present |

Gradle and JSpecify advise `api` for every type in a public method and for the annotations. The project departs from this, because each of its modules declares what it imports by itself, and then nothing comes in unseen.

The tests and the test fixtures follow the same rule with `testImplementation`, `testRuntimeOnly`, `testFixturesImplementation` and the like. The kinds are checked whenever a dependency, a module or an import changes.

Every stage is a Gradle build of its own, in the Groovy DSL that Spring Initializr generates, without a root build and without shared build logic. The build has no rule and no task of the project's own, because the structure and not the build guarantees the behaviour; a need for one is proposed in words first. XML is avoided where a property or the DSL of Gradle does the same.

## Tests

- The tests are as varied as possible, as the author asked on 1 January 2027: plain JUnit, the slices of Spring, MockMvc, HtmlUnit, `RestTestClient`, REST Assured and Testcontainers stand side by side, and every kind of test of Spring is used or has a reason why not.
- The table in [spring-tests.md](notes/spring-tests.md) names every kind, adapter and combination. It is brought up to date with every test, adapter or technology that is added, changed or removed.
- A suite such as `NoteStorageTests` states what every storage promises and stands in the test fixtures; each of the five combinations has a class that extends it.
- A substitute is used only where a case is hard to bring about for real, because such a test proves only what the substitute was told. Where a storage has an implementation in memory that passes the common suite, such as `InMemoryNoteStorage`, a test of a service uses it instead. It is never a reason to leave out a DBMS.
- The data are the same everywhere unless a test is built on a different one. A test stays on one level of abstraction, comparing objects rather than strings of JSON, and names its values after their role, such as `requestBody`, `responseBody` and `expected`.
- A new test is tried against the mistake that it is to find.

## Tools

Only versions of Java with long-term support are used, at present Java 25, because a finished stage is frozen. The repository is named `notes-spring`; the application is named `notes` in every stage: the Gradle project, `spring.application.name` and the package `com.example.notes`.

The build and the editor show no errors and warnings caused by the project's own code; one that only a hint can resolve is resolved with that hint. Reports of unused members that a framework calls through reflection, and warnings that a tool emits in its default behaviour, are accepted and not suppressed.

The rules of this file are kept with `.editorconfig`, the formatter of the editor and discipline. A later stage of its own, not yet placed in the sequence, chooses one tool that checks the formatting in the build and formats the code, and that works with every development environment.

## Documentation

- All content of the project is written in correct technical English.
- Every place uses the most precise term: the DBMS (PostgreSQL, MySQL), its server, and the `notes` database on that server. The word module always means a module of Gradle; what Spring Modulith calls a module, a package with everything under it, is called a function here.
- A text is coherent and organised in sections, and records the outcome and its reason, without quotations of the dialogue. A note in `docs/notes/` also keeps the way to an outcome: the options in the order in which they were considered, what was tried, and which recommendation was withdrawn and why. A rejected option stands with its explanation in the same place.
- A recommendation is never written as a decision, and a promise about behaviour that the code does not keep yet says so.

| What | Where |
|---|---|
| what is needed at every task of the assistant | `CLAUDE.md`, at most 200 lines and 12 KB |
| how the application is built now | `ARCHITECTURE.md` |
| what is planned | the table in `README.md`, [roadmap.md](roadmap.md), the `README.md` of each stage |
| the state of a stage, its steps and open questions | the `README.md` of the stage |
| one decision with its alternatives | `docs/adr/NNNN-title.md` |
| how a technology or a concept works, and the options | `docs/notes/`, one topic for each file |

A rule or a decision is written in full in one of these places and linked from the others. Between commits existing records are edited in place. A decision that is made after a commit gets a record of its own in `docs/adr/`. While the application has no real data and no foreign clients, any decision may be reconsidered, and one that becomes expensive to change later is checked again before the first real deployment.
