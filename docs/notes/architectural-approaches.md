# The architecture of 01 and the main architectural approaches

This note compares the architecture of `01-monolith` with the main architectural approaches, evaluates how well it serves the application, and names where it departs from them. How the application is built now is in [ARCHITECTURE.md](../../ARCHITECTURE.md); this note keeps the evaluation, the options and the way to the present structure, in the order in which they came. The evaluation rests on a reading of the code on 19 December 2026, when sign-up, sign-in and the list of notes had pages and the creation of a note existed only in the service, and what changed later is added with its date. Names of classes and modules in an older passage are those of its day. What the modules guarantee, and what still rests on care, is listed in [one-application-several-stores.md](one-application-several-stores.md#what-the-structure-guarantees-and-what-it-does-not).

## Summary

The application is a monolith with a hexagonal architecture, ports and adapters, on the side of the storage and a classic layered one on the side of the pages:

```
user|note/web/thymeleaf ──> user|note/service <── user|note/service/spring ──> user|note/storage <── user|note/storage/jpa | jdbc | mongodb
```

The choice fits the main requirement, identical behaviour with every store: three technologies of storage stand behind the same ports, so the abstraction serves a present need. Its price is complexity: nine modules for two entities at the time of the evaluation; since then three starting points have replaced the module `application` and `spring-security`, `spring-service` and the tests of the storages have left `core`, `core` has been divided into eight and `spring-service` into two, and there were twenty-three. Since 1 January 2027 the functions come first and there are 41. Without the requirement of several stores a plain layered application would be enough, which has to be said to a reader who expects a first application of a junior.

## Comparison with the approaches

The marks, out of 10, are a judgement from reading the code and not a measurement. They say how fully an approach is followed, so a low mark is not a defect where the approach belongs to a later stage.

| Approach | Mark | What corresponds | What does not | Needed more fully in 01 |
|---|---|---|---|---|
| Hexagonal | 9 | the ports of the storage belong to `core` and have three adapters; the use cases, such as `CreateUserService`, are the entry ports; a service cannot use JPA, because the library is not among the dependencies of `core` | the pages see the ports of the storage and could pass by the services | yes, by the time the services hold rules of access |
| Layered | 8 | the layers of a page, a service and a storage, with dependencies in one direction; since 20 December 2026 the names of the classes tell them apart and no longer the packages | the same possible bypass; the storage depends on the core rather than the service on the storage, which is deliberate | yes, for the same reason |
| Onion | 8 | dependencies point inwards, and the domain knows nothing about the storage | the domain, the services and the ports share one module, so the compiler does not check the boundaries between them | no |
| Clean | 6 | the rule of dependencies | `core` uses Spring and Spring Security, and the services return the domain objects themselves | none for the hash of the password, which left `User` on 25 December 2026 |
| Domain-driven design | 4 | a note refers to its creator by the identifier; the objects do not change; since 24 December 2026 the fields with rules and the identifiers are value objects, and an entity is equal to another by its identifier | the model has almost no behaviour, since nothing is changed yet | no, 72 |
| Modules by function | 5 | since 20 December 2026 the packages follow the functions, `user` and `note`, which do not know each other; 3 before | since 25 December 2026 the modules of `core` follow the functions as well; the adapters are divided by technology and serve both | the adapters, 57 |

Command query responsibility segregation, an event-driven architecture and microservices are deliberately absent and get no mark: they belong to 73, to 09 and 53, and to 57.

## Calls, commands and events

The services with the model are the application itself, the controllers are wrappers around it, and the storages are replaceable details that owe it certain guarantees, such as the uniqueness of a username. Both sides depend on `core`, which knows neither:

- A service calls the storage against the direction of the dependency, so the interface in between, such as `CreateNoteStorage`, is indispensable.
- A controller calls a service in the direction of the dependency, so the interface there is not needed for the boundary; the use cases are interfaces because they describe in `core` what `service/spring` carries out and because the project wants classes to depend on interfaces and every service to be built alike.

The ideal of the author is that the view reports what the user does without knowing who listens, and that the application announces its changes to the views without knowing them. 01 has the first half: a form sends a request, Spring MVC finds the method that is subscribed to its address with a mapping such as `@PostMapping`, and the controller translates the request into the language of the application. It calls the service directly rather than through an event, because a request needs its answer at once, a refusal such as a taken username included, and an event returns none. A callback in place of the returned value was considered for the same call: it would need an object for each request, because one controller serves all of them.

The second half needs a view that lives on after the answer, while a page of 01 is no longer connected to the server. It comes with the events of the application in 09, the live feed in 17 and the open pages in 18. What prepares for it now is that every change goes through a service, so an event has one place from which it is published.

## Evaluation by quality

| Quality | Mark | Reason |
|---|---|---|
| replacement of the store | 9 | three adapters behind the same ports, of which the services know nothing |
| direction of dependencies | 9 | everything points to `core`, and the compiler guards the boundaries between modules |
| readiness for the REST API | 7 | the services do not depend on the web and return a `User` without the hash of the password |
| price of a change | 6 | a new field changes `core`, three adapters and two schemas, as the dates showed on the same day |
| simplicity | 5 | nine modules for two entities |
| integrity of the data under change | not marked | the change of a note with the expected version and the deletion of a user with the notes were not built on that day; both exist since 1 January 2027 |

The overall mark is 8 of 10. It was to be reviewed after the two operations of the last row, because creating and reading records hardly load the architecture. They are built since 1 January 2027, and the review is still to be made.

## Departures

In the order of importance:

1. **The hash of the password reached the web layer.** Corrected on 25 December 2026: `User` holds no hash. `CreateUserStorage.create` takes it beside the user, so that one record is still written at once, and only sign-in reads it, through `ReadPasswordHashStorage`, at the price of one more query at sign-in. The data of sign-in are thereby separate from those of the application, as the move to an identity provider needs.
2. **A controller could pass by a service**, until 25 December 2026. The interfaces of the storage stood in the same modules as the actions, so the pages saw them, and once the services hold the rules of access to a note, a bypass would be a problem of security. They are now in the modules `storage` of each function, which the pages do not depend on, so such a call does not compile. A first form of this protection, modules for the ports inside each function, had been given up a few hours earlier because of its nesting; as a layer of its own, beside the use cases, it needs no deeper nesting than they do.
3. **A note was tied to a user in JPA and JDBC**, by a `@ManyToOne` and an `AggregateReference`. Since 25 December 2026 all three storages keep the plain UUID. The foreign key in the schemas went on 1 January 2027.
4. **The model has almost no behaviour.** Since 24 December 2026 the username, the password, its hash and the content of a note are value objects, so an entity with an invalid value cannot be created. The methods that change an entity come with the functions that need them.
5. **`core` contained an adapter of sign-in.** `StorageUserDetailsService` implements an interface of Spring Security. Resolved on 25 December 2026: it stands in the module `user/security/spring`, `spring-security` until 1 January 2027, and `core` keeps only the interface `PasswordHasher`.

## The direction of development

The structure is brought radically towards the ideal architecture, step by step, as [ADR 0001](../adr/0001-evolution-in-stages.md) decides. The approaches fit together because they answer different questions:

| Question | Answered by |
|---|---|
| Where do the dependencies point? | onion, clean, ports and adapters: inwards |
| How does the core meet the outside world? | ports and adapters |
| In which order does a call go? | layered |
| What is inside the core? | domain-driven design and object-oriented programming |
| How is one class built? | SOLID |
| When is it enough? | clarity to a beginner, with KISS as code that is simple to read, and DRY |

In the target the adapters stand outside: the pages and the REST API with their forms and representations, and the storages with their mapped classes. Inside them the application layer leads a use case: it loads, asks the model and stores. In the centre `core` declares the services and the ports, and the model holds the behaviour and the rules, the entities keep their data consistent, and a value with rules of its own has a type of its own.

Where the approaches collide, the collision is settled as follows:

- Layered and onion: the call goes outwards from the service to the storage, the dependency inwards, through the port.
- Clean and KISS: models of the input and the output for every use case waited until they have a reason. Since the pragmatic structure was given up on 24 December 2026 the size of the application is no argument against them, so this is to be considered anew. A core without Spring no longer waits: it is decided since 24 December 2026.
- DRY and the boundaries: the fields of a form, a domain object and a mapped class may repeat, because they change for different reasons; a rule may not.

Recommended as the measure of every new class on this way: which mistake it prevents, or which change it makes cheaper. A class without an answer is not needed, whatever the approach calls it.

### The search for the ideal architecture

The author named the theme of the project on 24 December 2026: the search for the ideal architecture, in an application of the author's own in which principles are tried out. Two statements of the author set its limits:

- **without exotic choices** means without code that a developer does not understand without an explanation and without tools that are rarely used;
- **the success** is an architecture that may be more than the application needs and is still entirely clear, even to a beginner.

A radical approach is therefore not refused because it is too much for two entities. A principle taken to its end shows what it gives and where it breaks, which a compromise does not show; where it would need code that has to be explained, its limit is found, and that is a result as well.

Clarity has two sides, and a rich structure helps the first and endangers the second: a part is clear when its reader can say what it does, and the whole is clear when the reader finds the way from the page to the store. Recommended as a trial with somebody who has not seen the project, without hints:

1. find where the length of a username is limited;
2. follow a note from the button to the table when it is saved;
3. name the files that change when a note gets a title. If one is forgotten, does the compiler notice it?

Also recommended: before a principle is tried, what is expected of it is written down, and afterwards what it gave and what it cost, such as the number of files of `core` that a new storage changed, because an expectation cannot be restored honestly later. The author hopes that some of this may one day be useful to others. The principles themselves are known; what may be of interest is one application carried through many technologies, with the measured price of a principle and with the trials that failed. This is a possible consequence and not a goal, and nothing is built for it in advance.

**Where the search stands**, judged by the assistant on 25 December 2026 at the question of the author; an opinion that rests on the numbers below and on no outside reader:

| Counted | Result |
|---|---|
| modules; files and lines of `core` without imports and blank lines | 24; 49 files with 381 lines, about 8 in each |
| the three storages | 570 lines, more than any other part, nearly alike three times |
| imports of `core` beyond the JDK and JSpecify, packages in a circle, project dependencies that are not used | none |
| commits since 24 December | 7 with a function, 31 that restructure, 67 of documents |
| the four main documents | about 60,000 words for about 1,500 lines of the application |

What has proved itself: a function of a note touches no module of the user, a page cannot reach a storage, another generator of identifiers is one changed file, and a mistake such as two exchanged dates does not compile. The direction behind the questions of the author is one: a precise name shows a boundary, the boundary gets a type or a module, and then the compiler guards it.

What is not proved: that the whole is clear to a beginner, which is the measure of the success. Nobody but the author and the assistant has read it, and each part being clear says nothing about the way through 24 modules. The movability to another language is not tried either. The documents grow faster than the code, and several outdated records were found on this day alone.

Recommended and not decided: the trial with a reader described above as soon as a note can be deleted; the type for the one who asks before the deletion, because the deletion would repeat the misleading `NoteCreatorId`; and after it a change of the structure only where a function has met an obstacle.

**A model for other applications.** The author wishes, as said on 25 December 2026, that the application serves as a model for others that developers often write for practice: a blog, a shop, reminders, a list of tasks, a notice board, a chat, a service of short links. Recommended: the model is the structure and not a general code. The user, sign-in, the common fields, the ports of the storage and the check of values pass to another application as they are, while the record, its rules and its pages are its own. A universal record or service is not written, because one application does not show what is common, and `core` would become harder to read. A list of tasks, reminders, a blog and a notice board are near to the notes; a shop, which changes several records at once, and a chat need more than the ports promise now. The test is a copy in which the notes become a list of tasks: `user` and the modules of the DBMS except their schemas stay unchanged, and a storage that is not needed is removed with its module and its starting point. What has to be changed beyond that shows where parts are still mixed; one such place was known, the classes of the user and of the note in one package of each storage, which were divided on 25 December 2026. It makes sense once a note can be created on its page.

### A note without a limit of its own

The author asked on 25 December 2026 what the limit of 100 000 characters is for, remarked that a note may be a document of several hundred pages, and that a letter and an emoji are one character each while they make notes of different size. Several other numbers were proposed by the assistant before the question was turned round: whether a note has a limit at all.

It has none, as the author decided on the same day: a length belongs neither to the domain nor to the rules of the business, and what cannot be processed is a technical error, to be found and handled where it arises. Nobody who describes a note says how long it may be. The limit protects the server and the store from too much at once, and that is measured in bytes, which characters do not tell: `я` takes 2 bytes in UTF-8 and `😀` takes 4. So the limit in `core` said something untrue about a note and did not measure what it was meant to protect. The rule, its constant, its message and its tests were removed, and a test saves a document of 300 000 Cyrillic letters, about 150 pages, in every combination.

Tried on a copy without the rule and with a form of up to 128 MB, in the five combinations: 1 and 5 million Cyrillic letters are saved everywhere, in less than a second; 9 million, 18 MB in UTF-8, are saved with PostgreSQL and MySQL and end with an error of the server with MongoDB, whose document holds at most 16 MB. Without the rule and with the settings of today Tomcat refuses a form of more than 2 MB with "Error 413".

| Option | Gain | Price |
|---|---|---|
| no limit in `core`, chosen; a protection in bytes in the settings of the pages, `server.tomcat.max-http-form-post-size`, below what the smallest store holds, is recommended and not decided | `core` says only what is true of a note, a change of Unicode, of a server or of a store does not reach it, and every store answers alike | a text beyond the protection ends on a page of an error without the text; every interface, such as the REST API, needs a protection of its own |
| a limit in bytes in `core` | measures the size | `core` depends on an encoding, and a user cannot understand the message |
| a note of parts, each saved by itself, as in Notion, whose [API](https://developers.notion.com/reference/request-limits) takes 2 000 characters for a text and 500 KB for a request | a document of any length, and a change sends one part only | a different model of a note, and a function of its own; to be considered with the editing by several users |

**Where an error of processing belongs.** The author asked on the same day at which level the troubles of a large note are handled and what is done then. Each is handled where it arises, and `core` knows none of them:

| Level | What happens | What is done; recommended and not decided |
|---|---|---|
| the server, before a controller | the form is larger than Tomcat accepts, "Error 413"; the text has not been read and is only in the browser | the setting is raised far above what a person writes, and the page of the error says that the text was not saved and that the way back leads to it |
| a store | it refuses the note or fails, such as MongoDB with more than 16 MB; the text is in the memory of the server | the adapter lets the error pass, the service does nothing with it, and the page shows the form again with the whole text and the message that the note was not saved, without a guessed cause; the error goes into the log |
| the pages | the list reads and shows every text whole | the list shows the beginning of a text, and the storage reads no more |
| `core` | nothing | a technical failure is no outcome of an action, so no type of `core` names it |

The answer to a refusing store was tried on a copy with MongoDB: 9 million letters came back in the form complete, and a shortened text was saved from it. It serves every failure of saving and not only a large note. Two alternatives: an outcome "too large" in `core`, which names the cause and brings a limit of the technology back into the model; and a document divided into parts by the adapter of MongoDB, which removes this one refusal only.

The recommended place is the controller of the notes, at the creation and at the change alike: it catches `DataAccessException`, the common type of Spring for the errors of a storage, writes it to the log and returns the form with an error, while `core` and the adapters stay as they are. `spring-web` then knows this type of `spring-tx`, though no technology of storage. The Spring PetClinic does the same in `PetController`, which catches `DataIntegrityViolationException` at a save and returns the form, but only for a pet whose name is taken; it lets every other error pass to the page of errors. Catching all of them is a departure, and its reason is the requirement of this application that a typed text is never lost.

What stays open: if the DBMS does not answer at all, no page can be built, because `LayoutControllerAdvice` reads the name of the signed-in user for each of them.

The limits of a username and of a password stay, because they are rules about these values. The list of notes, which reads every text whole, is to be considered as well.

### Questions to a limit

The conclusions of 25 December 2026, for every limit of the present and the later stages:

1. Whose is it? A limit that a person would name when describing the thing belongs to `core`; one that a server, a store or an algorithm needs belongs to its adapter.
2. What does it measure? Its name says the unit, and characters do not measure a size.
3. What does it lean on? If it is right only together with another rule or a limit of a technology, one of the two is in the wrong place.
4. Where does the number come from? From a need or a known source; otherwise it is called an estimate.
5. What happens when its premise changes, such as Unicode, a setting or an algorithm, and who notices it?
6. What happens to the text of the user when the limit is reached? It is never lost silently.

### Limits that lean on another rule

The author remarked on 25 December 2026 that the length of a password and the characters that it accepts are different rules, which may not know of each other, and that the same holds for a username and for similar fields. Looked up in the code and tried with Spring Security 7.2.0 and Java 25:

| Limit | What it leans on | What happens when the other rule changes |
|---|---|---|
| a password of at most 64 characters | BCrypt takes at most 72 bytes, and 64 characters are 64 bytes only because `Password` accepts nothing but ASCII | with Cyrillic letters allowed, a password of 37 of them fails with an exception while it is hashed, and one of 29 is accepted at sign-in with anything typed after it |
| a username of at most 32 characters, and the column `normalized_username` of the same length | the lowercase form is as long as the username only because `Username` accepts nothing but Latin letters | `İ` becomes two characters in lowercase, so a valid username may not fit into its column |
| a hash of at most 500 characters | a column of the relational schemas; the number stood in `core`, though only `JPAUser` uses it, and is `PASSWORD_HASH_MAX_CHARACTERS` of `JPAUser` | another algorithm may need more; now only the storage changes, its schemas and `JPAUser` |

Nothing is broken today, because both rules hold. The cause is the same as with the length of a note: a limit of a technology stands in `core`, or is kept there by luck.

| Option | Gain | Price |
|---|---|---|
| each part guards its own limit and leans on no rule of another: `core` keeps only what is wanted of a password and a username, the module of the security takes a password of any length, the module of a storage gives its columns a length with a reserve and holds the length of the hash; recommended | a rule of `core` can change alone, as [conventions.md](../conventions.md#java) asks of every part | another algorithm for the hash, such as Argon2id, which OWASP puts first and which needs Bouncy Castle, or PBKDF2, which the JDK has: tried, it hashes 64 Cyrillic letters and tells the last one apart |
| tests at the joints, such as the longest password that the rules allow, hashed and checked | little code, and a change of one rule is noticed | the dependence stays, and only a test knows of it |
| a rule in `core` that names both, such as a length in bytes | the dependence is visible | BCrypt and an encoding enter the model |

### Patterns in place of `switch` and private methods

The author prefers patterns to a `switch` and to a private method, as said on 24 December 2026. The reason is known: with a `switch` that is repeated, every copy has to be found when a case is added, which the second edition of "Refactoring" by Martin Fowler lists as the smell "Repeated Switches", and a private method often hides a second responsibility that has no name yet. A pattern does not remove the choice but makes it once, where the object is created, and the rest of the code does not ask again.

| In place of a `switch` | When | Where here |
|---|---|---|
| polymorphism | the behaviour depends on the kind of an object | the storages with JPA, JDBC and MongoDB, done |
| strategy | an algorithm is chosen from outside | a rule of access |
| state | the behaviour changes in the course of time | a note offered to another user, accepted or declined |
| visitor, with names of the domain | one outcome has a different answer in each interface | signing up on the page and in the REST API |
| chain of responsibility | the first one that can answer does so | access as the owner, by a role, by a link |
| a mapping from an enum to a value | a value is chosen and not a behaviour | what a role allows |

| In place of a private method | When |
|---|---|
| value object | it works with one value, as `Username.normalized()` does |
| a class of its own (Extract Class) | several methods share fields and a reason to change |
| command (Replace Function with Command) | a long algorithm with many intermediate values |
| factory | it creates an object |
| decorator | it adds something before or after the main action |
| specification | it answers a question of the domain with yes or no |

The tables are candidates and not a plan: a pattern is taken when its place appears.

**The places that remain.** On 25 December 2026 the author added private constructors to the two and wants to be rid of all three. The remedies below were tried together on a copy, except the last three rows, and all the tests passed in the five combinations:

| Place | Remedy | What has to be given up |
|---|---|---|
| private constructors of the ten files of constants and of `Characters` | interfaces, as [the form of a file of constants](#a-core-that-is-read-without-knowing-a-technology) describes; done on 25 December 2026 | a line that silences SonarQube in each file |
| the private constructor of `FormRules`, which only held a static method | a `Validator` for each form, set in `@InitBinder`, as in the Spring PetClinic; `FieldRules` checks one field and is an ordinary object; done on 25 December 2026 | a class for each form |
| the private constructor of `Rule` that fills in the empty list of limits | the factories pass the constant `RuleConstants.NO_LIMITS`; done on 25 December 2026 | nothing |
| the private method `from` of `JPANote` | `forUpdate` takes the result of `forInsert` and sets the version; done on 25 December 2026 | nothing |
| the private method `from` of `JDBCNote` and `MongoDBNote` | `forInsert` and `forUpdate` each call the constructor of the record; done on 25 December 2026 | one line is written twice; a new field does not compile until both have it |
| the `switch` over `UserCreation` in `SpringCreateUserService` | a guard `if`, like the one for a taken name a few lines above; done on 25 December 2026 | the compiler does not notice a third outcome, which nobody plans; the choice of a form for all outcomes, below, stays open |
| `th:switch` in `error.html` and in `inputField.html`, where it chooses the kind of a field | stays: both files of the Spring PetClinic are written in the same way, and the rule of the author for `spring-web` follows it. The other way for the errors, a page for each status such as `error/404.html`, which Spring Boot finds by itself, was not tried | the only two of the application |
| eight private methods of `StorageTests`, which is divided into `UserStorageTests` and `NoteStorageTests` now | `TestUsers` and `TestNotes` create the users and the notes, and `TwiceAtOnce` does one action twice at the same moment; done on 25 December 2026 | four files more, with the constants that they share |
| fifteen private methods of `PageTests` and `milk` of `NoteControllerTests` | stay: the tests of the web follow the Spring PetClinic, whose tests keep their helpers as private methods of the class, such as `george()` of `OwnerControllerTests`; classes for the browser, the visitor and the pages were written and taken back | private methods in the tests of the web |

The places are discussed one at a time, as the author asked, beginning with the files of constants.

**The outcome of an operation** is the one place where the choice is open. The names below are only examples:

```java
interface SignUpAnswers<T> {

    T registered(User user);

    T usernameTaken(Username username);
}
```

The outcome calls the method that fits it, `outcome.answer(answers)`, and every interface of access brings its own answers: a view for the page, a status for the REST API.

| Option | Gain | Price |
|---|---|---|
| answers given to the outcome, a visitor with names of the domain; recommended | no choice by kind anywhere; the core knows no protocol; a new outcome is a new method, so nothing compiles until every interface answers it | a class of answers for each interface, and a generic method, the hardest place for a beginner |
| the storage throws `UsernameTakenException` | the fewest classes | the refusal is not visible in the type, and the compiler does not notice a forgotten case |
| a `sealed` interface and a `switch` without `default` | the compiler notices a forgotten case; the whole choice stands in one place | a `switch` in every interface, which the author prefers to avoid |

Since 1 January 2027 the second row is the rule where the caller stops, and a plain enum where it goes on, as [Errors, validation and exceptions](errors-and-exceptions.md#how-known-projects-do-it) explains; the recommendation of the first row is withdrawn, because it is the hardest to read. What follows is the state before. None of them is tried in code. The choice belongs to the fifth step of the scheme of the core, and whether a beginner reads the first option without an explanation decides about it.

### A core that is read without knowing a technology

Required by the author on 24 December 2026: any developer understands `core` without knowing a technology. This is stricter than a core without dependencies, because a technology can also be known to a comment, a regular expression or a number. The check is made file by file with one question: what has to be known, besides the language and the domain, to say what this file states?

On that day 8 of the 27 files of `core`, not counting `package-info.java`, import Spring or Jakarta Validation. What has to be known today, and what answers it, as recommended:

| To be known today | Where | Answer |
|---|---|---|
| Spring and Spring Security, until 25 December 2026 | the implementations of the services and the package `security`, now the modules `service/spring` and `user/security/spring` | done; no file imports a library except JSpecify |
| Jakarta Validation: a constraint made of constraints, `groups`, `payload`, keys of messages in braces | `ValidUsername`, `ValidPassword`, `ValidNoteContent`, `ValueValidator`, until 25 December 2026 | done, rules in plain Java in the package `validation` |
| regular expressions, a lookahead among them | the patterns of `Username`, `Password` and `NoteContent` | step 6 as well: a rule is named and written in the words of the domain, such as "no two hyphens in a row", so that no expression has to be decoded |
| the habits of a DBMS | the comment about PostgreSQL in `NoteConstants`; the milliseconds "that every store keeps", now in `TimeConfiguration` | the rule states what a content or a moment is; the reason that lies in a store stands with the storages or in the documentation |
| the form of a UUID | `UserId`, `NoteId` | step 2 |
| the hints for an editor | `@SuppressWarnings` for Spring and for records | the first have left with the services; the others are asked about when `User` and `Note` are next changed |

The author asks of the core that it is declarative, independent of technologies and pure at once. The steps of the scheme do not give the three in equal measure:

| Step | Independent of technologies | Declarative | Pure |
|---|---|---|---|
| 1, Spring Security, done | yes | hardly | the hashing, a new result at each call, stands behind a port |
| 2, the identifiers | yes | no | the random value stands behind a port |
| 3, the dates and the version | yes | a little | the clock stands behind a port |
| 4, the conversions of the storages | no | no | no |
| 5, the steps leave `core` | yes, the last of Spring | yes, the main step | yes: a method that calls a port is itself not pure, so only here do the values come from outside ready |
| 6, the rules in plain Java | yes, the last library | yes, the rules are read in words | no |

Whether the core has arrived is checked by three questions: does it import nothing of Spring and Jakarta; does no method of it call a port, the clock or a random generator; and can a developer who does not know Spring explain any of its files? Two limits remain. Java does not check purity: the boundary of the module keeps libraries out, but not `Instant.now()`. And the constructor of a value throws an exception for an invalid value, which is usual in Java, while an expected refusal, such as a taken username, becomes a value.

**Absolutely pure and declarative**, as the author required on 25 December 2026. A review of every file of `core` on that day found, beside the places that the steps of the scheme name already:

| Place | What it is | Recommended | Step |
|---|---|---|---|
| `UserId.parse`, `UserId.asText`, `NoteCreatorId.parse` | the form of a UUID in a session | move to the one place that finds the signed-in user; they were to disappear with an identifier that holds a text, which was withdrawn | with that place |
| `USERNAME_TAKEN_MESSAGE`, `USER_NOT_FOUND_MESSAGE` | texts for a reader of a log or an exception | each stands beside its only user: the first in `UserServiceConstants` of `user/service`, until its exception leaves, the second in `SecurityConstants` of `user/security/spring` | done on 25 December 2026; the exception with 5 |
| `PASSWORD_HASH_MAX_CHARACTERS` | the length of a column, used by `JPAUser` alone | moved to `JPAConstants` in the storage with JPA | done on 25 December 2026 |
| the constructors of the values | an exception for an invalid value, so the function has no answer for some arguments | both forms tried on 25 December 2026: the exception is taken, as the one that a beginner reads without an explanation; the form asks `RULES.brokenBy(text)` first, which is pure and answers for every text | 6, done |

The ports and the interfaces of the services stay: a declaration carries nothing out, and what is impure is its implementation outside.

**The measure of the core**, stated by the author on 25 December 2026 as the essence of the whole approach: it is brought to such a state now that a technology added later does not change it. A new function adds to the core; a new technology only adds an adapter. "To be divided when the technology comes" is therefore no answer for a place in the core. Held against the planned stages, these places would still have to change, with the answer that the assistant recommends:

| Place | Technology that would change it | Recommended now |
|---|---|---|
| one interface of a storage for all operations (done on 25 December 2026) | search in Elasticsearch, 37; separate models for reading and writing, 73 | an interface for each operation, as in buckpal; one adapter may implement several |
| `User` holds the hash of the password (done on 25 December 2026) | an identity provider keeps the password, 39 and 43 | the hash leaves `User` and is passed to the storage beside it, so that one record is still written at once |
| the outcome of a creation: an enum in the storages, for a note since 25 December 2026, and an exception in the service of a user | the REST API, GraphQL, gRPC, a broker, each with its own form of a refusal | an outcome as a value, of one form for every creation; withdrawn on 1 January 2027, an exception with a name of its own stays |
| users and notes in one module, and `UserId` inside a note (done on 25 December 2026) | separate services, 53 and 57 | modules by function, and `NoteCreatorId` in a note |
| `NoteId.random` and `UserId.random` created the UUID in `core`, and `NoteController` once more by itself (done on 25 December 2026) | another generator, such as one of version 7 | the methods left `core`, and the services and the pages take `IdGenerator` of Spring; the identifiers go on holding a UUID, as [record-keys.md](record-keys.md#another-generator-or-a-store-without-uuids) explains |
| `CurrentTime` in `spring-service`, there twice, once for each function (done on 25 December 2026) | another source of the time | `InstantSource` of the JDK, taken by the services |

**Known projects compared** (their repositories read on 25 December 2026):

| Project | Structure | What is needed from outside |
|---|---|---|
| [buckpal](https://github.com/thombergs/buckpal), Hombergs | `domain/model`, `port/in`, `port/out` | an interface for each operation: `LoadAccountPort`, `UpdateAccountStatePort` |
| [hexagonal-architecture-java](https://github.com/SvenWoltmann/hexagonal-architecture-java), Woltmann | `model/cart`, `port/in/cart`, `port/out/persistence` | an interface for each entity: `CartRepository` |
| [clean-architecture-example](https://github.com/mattia-battiston/clean-architecture-example), Battiston | `core/entity`, `core/usecase/<entity>/<action>` | an interface for each question, beside the action that asks it: `DoesExchangeExist` |
| [library](https://github.com/ddd-by-examples/library), DDD by Examples | `book/model`, `book/application`: functions first | both: an interface for each entity in the model, `BookRepository`, and one for a single question beside the action, `FindAvailableBook`; actions named `PlacingOnHold` |
| [dddsample](https://github.com/citerus/dddsample-core), Citerus | `domain/model/cargo`, `application` | an interface for each entity in the model: `CargoRepository` |

`port/in`, `port/out` and `…UseCase` are shared by the two projects about ports and adapters, and functions first by the library. The projects divide on what is needed from outside: two have one interface for an entity, two one for each operation, and the library has both. The project divides by operation, because of its own measure of the core and not because the majority does so.

**Modules of the build in known projects** (their build files read on 25 December 2026): buckpal, the library and dddsample are one module each and divide by packages. Woltmann has `model`, `application`, `adapter` and `bootstrap`, with the ports inside `application`, so his adapters see both kinds of ports. Battiston has `core`, `dataproviders`, `entrypoints` and `configuration`. The two templates of clean architecture for .NET, by [ardalis](https://github.com/ardalis/CleanArchitecture) and [jasontaylordev](https://github.com/jasontaylordev/CleanArchitecture), have a module for each layer. [modular-monolith-with-ddd](https://github.com/kgrzybek/modular-monolith-with-ddd) divides by function first and by layer inside it. None has modules for the ports. In clean architecture the use cases are a layer of their own, the second circle; here this layer is `service/spring` of each function, and what it offers and needs, `service` and `storage`, stands in `core`.

**The closest example of domain-driven design** is the library of DDD by Examples: packages by functions with `model` inside, a type for each value such as `PatronId` and `Version`, objects that do not change, an expected refusal as a value rather than an exception (`Either<BookHoldFailed, BookPlacedOnHoldEvents>`), rules as a list of policies, and a model free of Spring. Two differences remain. There the decision is a method of the entity, `Patron.placeOnHold`, and not of a service, which is worth considering when a note gets rules of its own, such as who may change it. And its model uses Vavr and Lombok, which a reader has to know, while `core` here needs plain Java only.

**One core for all the approaches.** Asked by the author on 25 December 2026: what if the core follows them all at once, clean, onion, hexagonal, domain-driven, functional and declarative, with a value object or an interface for each field. An observation, not a decision. They agree on one rule, that dependencies point inwards to a core that knows no technology, and differ in what they add:

| Approach | What it adds to the core | Conflict |
|---|---|---|
| hexagonal, ports and adapters | the ports, in the packages `service`, `storage` and `security` | none |
| onion, clean | dependencies only inwards | both keep the implementation of the actions inside, while here it stands in `service/spring`, because the core describes and does not carry out |
| domain-driven design | the language of the domain, value objects, entities | an entity that changes itself; `User` and `Note` do not change, which suits the functional core as well |
| functional | data that do not change, decisions without a side effect, an outcome in place of an exception | none; the outcome is the next step |
| declarative | rules as lists | none |
| layered | – | in its classic form the domain depends on the storage below it, which is the opposite of the common rule; only its order of the layers is kept |

Every field is a value object since 25 December 2026: the version, the date of creation, the date of the last change and `NormalizedUsername` joined the others. No field of a model, no action of a service and no operation of a storage in `core` names a type of the JDK any more; `UUID`, `Instant`, `Long` and `String` stand only inside a value, so a move to another language replaces them there. What still takes a text are `UserId.parse`, `UserId.asText` and `NoteCreatorId.parse`, the form of an identifier in a session, and the rules, which are about texts. A note and a user have an identifier of their own, `NoteId` and `UserId`, and share the types of the version and the dates, as described below. An interface for each field is not: a field has one meaning and one implementation, its type already hides the representation, and a reader would open two files in place of one.

**Where the constants of a model stand.** The author asked on 25 December 2026 why `Note` went down into `model.entity` while `NoteConstants` stood above it in `model`. The cause was technical: the values use the constants and the entity uses the values, so with the entity and the constants together in `model` the packages would refer to each other in a circle. The result was the wrong way round for a reader, who opened the package of a note and found messages and lengths first and the note one level deeper.

| Way | What it gives | What has to be given up |
|---|---|---|
| the constants in `model`, as they stood for a few hours | nothing to do | the auxiliary stands at the entrance and the main thing inside; `model` holds the one file that has no kind |
| `Note` in `model`, the values and the constants each in a package below | the note is seen first | the entity has no package of its kind, while the other two have one |
| three packages side by side, `model.entity`, `model.values` and `model.constants`; chosen by the author on the same day | every package is named after what it holds, nothing stands outside of a kind, and the references go one way: the entity to the values, both to the constants | one more package with one file for each function |
| each constant in the class that it belongs to, such as `NoteContent.MAX_LENGTH` | no file of constants, and a reason to change stands in one place | the rule of `CLAUDE.md` that constants stand in a file of their own |

The packages were `model.value` and `model.constant` at first and became `model.values` and `model.constants` on the same day, at the word of the author. `model.entity` stays in the singular, so the number of the word says how much to expect: one entity, and several values and constants.

**The packages inside `model` are gone** since 27 December 2026, at the word of the author, who had waited for the assistant to propose it. `note.model`, `user.model` and `common.model` hold their classes side by side.

| | Three packages | One package |
|---|---|---|
| Of which kind a class is | said by the package | said by the declaration, since the values have an ancestor and an entity is an `Entity<Note, NoteId>`; the package said it a second time |
| Size | `entity` and `constants` with one file each, and a `package-info.java` for each of the three | four to seven classes that are seen at once |
| The circle between the constants, the values and the entity | the reason for the third package | does not arise: the rule concerns packages, and the classes refer to each other in one direction as before |
| What others see | the constants have to be public | `NoteConstants` is visible only in its package; `UserConstants` stays public, because `JPAUser` reads the length of a username |
| When it grows | – | a function with many more classes is a sign that it is two functions |

The division had been right for its moment, when nothing in a declaration told a value from an entity. The composed `Entity` took the reason away, and the assistant did not ask what else had stood on it.

**The form of a file of constants.** Out of use since 1 January 2027, because there are no such files any more; kept as the way to it. The author asked on 25 December 2026 whether there is a better form than a class with a private constructor. Java has no form made for constants alone; those it offers were tried with the compiler, an annotation such as `@Column(length = …)` included, because it accepts only a constant that is known when the program is compiled:

| Form | What it gives | What has to be given up |
|---|---|---|
| a final class without a constructor of its own | nothing superfluous is written, and each constant is public or visible in its package only | someone can write `new NoteConstants()`, which gives an empty object and does no harm; SonarQube warns of it |
| a final class with a private constructor, as `WebAttributes` of Spring Security; the form until 25 December 2026 | it can be neither created nor extended, and each constant is public or visible in its package only | three lines that say nothing about the constants |
| an interface with constants, as `AvailableSettings` of Hibernate; chosen | the shortest: no constructor and no `public static final` | an interface promises that something implements it, and any class can do so and take the constants in; [Checkstyle](https://checkstyle.sourceforge.io/checks/design/interfaceistype.html) reports it after "Effective Java" by Joshua Bloch. Every constant is public, while the files of the pages and of JDBC keep some to their package |
| an enum without values, `enum NoteConstants { ; … }` | no constructor, and nothing can be created | a trick that a beginner does not understand without an explanation |
| an enum whose values hold the constants | a real type | does not compile in an annotation, and an enum of this project has no fields |
| a record without components, `record NoteConstants() { … }` | no constructor is written, nothing extends it, and SonarQube is silent | an empty object can be created, and a record usually holds data |
| the constant in the type that it describes, such as `NoteContent.MAX_LENGTH`, as `Integer.MAX_VALUE` of the JDK and `EntityVersion.INITIAL` here | no file and no constructor, and the name says whose the constant is | the rule that constants stand in a file of their own, and the packages `model.constants`; the names of tables, addresses and pages have no such type and keep their files |

Decided by the author on 25 December 2026 and done for the ten files of constants and `Characters`: an interface with constants. A private constructor is a smell for the author, the constants of a function are read in one file, and an interface is a named place that nobody creates, near in meaning to an `object` of Kotlin, into which each file turns, with `const val`, if the core moves there. Unlike an `object`, it can be implemented by a class, which nothing in the project does.

SonarQube, whose rules were read in its source, reports the interface by [S1214](https://github.com/SonarSource/sonar-java/blob/master/sonar-java-plugin/src/main/resources/org/sonar/l10n/java/rules/java/S1214.html), and each file silences it with `@SuppressWarnings("java:S1214")`, which belongs to Java and brings no dependency; the rule stays switched on for the rest of the code. SonarQube reports a class without a constructor by [S1118](https://github.com/SonarSource/sonar-java/blob/master/sonar-java-plugin/src/main/resources/org/sonar/l10n/java/rules/java/S1118.html) and an abstract class by S1118 and S1694, and is silent about a record and an enum. An interface has no constants of its package alone: those of `JDBCConstants` are public now, while `RuleConstants` is hidden as a whole. The three files of `spring-web` were removed on the same day, because the Spring PetClinic writes addresses and names in place.

The advice against such an interface has two reasons. The first is a class that implements it in order to write the names of the constants without their source: the constants become a part of what the class offers to others, which the documentation of Java calls [the Constant Interface Antipattern](https://docs.oracle.com/javase/8/docs/technotes/guides/language/static-import.html). It does not concern the project, where no class implements such a file. The second is the meaning of the word: an interface says what can be done, and a list of values says nothing of the kind. This one stays true and is the price of the form, because Java has no form for a named place of constants.

**In which file a constant stands.** Replaced on 1 January 2027 by [Where a constant belongs](#where-a-constant-belongs). Decided by the author on 25 December 2026: in the constants file of the module that uses it, and, if several modules use it, of the module to which its meaning belongs. `USERNAME_MAX_CHARACTERS` is a rule of the username and stays in `UserConstants`, from which `JPAUser` takes it, while the length of the column for the hash is a matter of the storage and stands in `JPAConstants`. A file that everyone may read invites what does not belong there: three of the ten constants of `UserConstants` were used by no class of the model. The files of `user/service` and `user/security/spring` are visible in their package only. The price is two files with one constant each.

Declined: each constant in the type that it describes, tried on a copy for the whole of `core`, because the constants are then searched for in several classes, and one that several classes share, such as `ID_NULL_MESSAGE` with its five, would be repeated or taken from a class that it does not belong to; and a record without components, which can be created and usually holds data. The first of the two is open again since 26 December 2026, when the author asked for it: `Entity` and `ValueObject` can own the shared messages, which was not considered at the first trial, so the second reason against it has gone, while the first one stays. The author decided it for these two classes on 27 December 2026, and `CommonConstants` is gone; for the constants of a function it stays open; see [code-smells.md](code-smells.md#smells-that-seem-to-forbid-every-form).

**A common ancestor, generics and interfaces for the models.** The author wants the entities and the values to have a common ancestor each, so that the declaration says of which kind a type is, and asked on 25 December 2026 whether they should be generic or interfaces, for the sake of moving the core elsewhere. Tried on a copy with all the tests in the five combinations, and done on the same day at the word of the author.

| Way | What the trial showed | Judgement |
|---|---|---|
| an interface as the ancestor, `ValueObject<T>` with `value()` and `Entity<I>` with `id()`, the version and the dates, which the records implement | works; `NoteId(UUID value) implements ValueObject<UUID>` says its kind at once, and a value whose field has another name does not compile. No code calls the ancestors so far, and the version has to hold a `Long` in place of a `long` | done on 25 December 2026, replaced on the next day |
| a base class as the ancestor, also with the checks written once in its constructor, as the author asked again on 26 December 2026 | does not compile: a record extends no class. With ordinary classes in place of the records it works, and the checks for `null` stand once; `equals`, `hashCode` and `toString` then have to be written by hand in the ancestor, and equality has to compare the classes too, or the identifier of a note could equal that of a user | about fifteen lines of checks are saved, and the records are lost; it alone obliges every heir, so the author chose it on 26 December 2026, below |
| equality or the hidden text written once in the ancestor | does not compile: an interface may not define `equals`, `hashCode` or `toString` | they stay in each record |
| each value an interface, such as `Username` | `Username name = () -> "not a username !!"` compiles, so the rules can be passed by, and two names with the same text are not equal | rejected: the constructor of the record is what guarantees the rules |
| one generic value in place of several, such as `Id<Note>` | the identifier of a note equals the one of a user with the same UUID, because Java forgets the parameter when the program runs, and a log shows `Id` for both | rejected |
| each model an interface, such as `Note` | not tried, the reasons are those of a value: a class of JPA could stand in for the note, which may change and has not passed the checks of the constructor | rejected |

**A rule that no heir can forget.** The author asked on 26 December 2026 whether the checks have to be repeated in each heir of `Entity` and `ValueObject`, and objected to a static method `Entity.requireFields(…)`: the author of every heir still has to remember to call it, so the task only moves to another place; besides `null`, other common rules will come; and the question is to be seen more widely than these checks. The wider question, as the assistant understands it: **how is a rule stated once so that nobody who writes the next class has a duty to remember?** Every "do not forget to" is a place where the structure fails, which the requirement of identical behaviour in `CLAUDE.md` forbids already.

The answer is known as ["Parse, don't validate"](https://lexi-lambda.github.io/blog/2019/11/05/parse-don-t-validate/) by Alexis King: a check gives back a type, and the next step takes only this type, so that "the check cannot be omitted, since its result is actually necessary for the program to proceed". The places of 01 where the author of the next class has a duty today:

| Duty | What happens if it is forgotten | What takes it over |
|---|---|---|
| to check the common fields in every entity, and to give a new entity the first version and equal dates | an invalid entity | `Entity`, an abstract class at first and a final record since 27 December 2026; done |
| to call the rules in every value | a value without its rules | the abstract class `ValueObject`; done |
| to compare the creator in every service that reads, changes or deletes a note | **a stranger changes the note**: `UpdateNoteStorage` accepts any `Note`, and a storage that deletes by a `NoteId` would accept any identifier | a type that exists only after the right has been checked, and which alone the storages of changing and deleting accept; recommended and not decided, to be considered with step 8, deleting |
| to refuse `null` everywhere else | an error far from its cause | NullAway in the build, a question of its own; tried on a copy, it works with `io.spring.nullability` of Spring and without Spring, with `net.ltgt.errorprone` |

**What Java can enforce when an heir is created.** The author put the question so: how is every heir obliged to follow a set of common rules without relying on the discipline of the developer, for example when it is created?

| Means | What it enforces | What it costs | Judgement |
|---|---|---|---|
| a constructor of an abstract class, `super(value, RULES)` | its code runs for every heir; an heir that does not call it does not compile | a record extends no class, so the heirs are classes, and `equals` and `hashCode` stand in the ancestor | chosen for values and entities |
| a part that checks itself, a record of the common fields, which the interface demands by a method | an heir without the part does not compile; works with records | `null` in place of the part passes, an entity is created in two steps, and the interface needs methods that only pass a call on | declined |
| an ancestor for each kind of data, such as a text with rules | that a text has rules | a new text can take the general ancestor and pass by them | declined; one constructor for all, which always demands the rules, leaves no such way |
| an interface | that a method exists, and never that it is called | – | does not answer the question |
| a static or a private method that every heir calls | nothing | relies on discipline | declined |

Decided by the author on 26 December 2026 and done on the same day:

- `ValueObject<T>` has one constructor, which takes the value and its `Rules<T>`, refuses `null` and calls `rules.require(value)`. `Rule<T>` and `Rules<T>` are generic records, and the forms read the same lists. Every value has its own `RULES`, also an empty one, so that "no rules" is written down and not forgotten.
- `EntityId` is the ancestor of `UserId`, `NoteId` and `NoteCreatorId`. It stands in the declaration of `Entity` alone: a parameter that accepted every `EntityId` would let the identifiers be exchanged again. The parameter was called `I` until 27 December 2026, which told the author nothing; `ID` is its name in `CrudRepository<T, ID>` of Spring Data and in jMolecules. SonarQube expects a single letter by [S119](https://github.com/SonarSource/sonar-java/blob/master/sonar-java-plugin/src/main/resources/org/sonar/l10n/java/rules/java/S119.html), so `Entity` silences this rule.
- `Entity` was an abstract class as well until 27 December 2026, the ancestor of `Note` and `User`. Since then it is a final record that holds their attributes, `Entity<Note, NoteId>`, and nothing inherits from it; the way to this form, its checks and its price are in [How an entity holds its own fields](entity-attributes.md). Two entities are equal if the classes of their attributes and their identifiers are, so a note never equals a user, and a note with a changed text is still the same note.
- `value()`, `equals` and `hashCode` of a value are `final`, so that no heir can change them.

The behaviour is the same, with one exception: a value refuses `null` with one message for all, "value must not be null", in place of a message of its own; the class is named in the stack trace. Compared by one program over the old and the new `core`: texts, equality, broken rules and `null`.

What the structure still does not enforce: the attributes of an entity have to have a method `validate()`, which `Entity` calls, but the method can leave out a field, and a value can have a second field, as [How an entity holds its own fields](entity-attributes.md) describes, while the rules of another value are refused since 27 December 2026; and a constant of a value that is created in its class, such as `EntityVersion.INITIAL`, has to stand below `RULES`, or the class does not load. A negative version is not refused: the version is only compared with another one, so a negative number does no harm, and `NoteController` marks with `-1` a request that names no version, which is treated as outdated so that its text is kept. A rule against it was proposed on 27 December 2026 and dropped for this reason.

Observations of the assistant after the change:

- The two principles of the author pull in different directions here: a record is the shorter and plainer form, and only a class can be obliged. Where they meet, the guarantee decides, because a reader sees a longer class, while nobody sees a check that is missing.
- An ancestor is right for what has to happen **at the creation** of every heir. It is no place for what an heir can do: such code would be inherited unseen, which is why services and storages have none.
- The guarantee ends where a class passes something by its own choice. An empty `RULES` is allowed, but it has to be written down, so a reviewer sees the decision; this is the most that Java gives.

**A private main constructor of `Entity`.** Asked by the author on 27 December 2026, while `Entity` was an abstract class, and tried on a copy: it does not compile, because `Note` and `User` pass the four stored fields to it, and a class cannot reach a private constructor of its ancestor. `protected` already lets only the heirs in. A closed constructor would protect against wrong data, and the constructor refuses them itself; it would also be the private constructor that the project avoids.

**Other projects and the sources, compared for `common`.** Opened on 27 December 2026 at the wish of the author; the column "Here" describes the base before 1 January 2027, when [interfaces after jMolecules](entity-attributes.md#on-the-way-to-the-types-of-jmolecules) took its place:

| Question | What was found | Here |
|---|---|---|
| what an entity is | Eric Evans, [reference](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf): "Keep the class definition simple and focused on life cycle continuity and identity" | the identifier, the version, the dates and nothing else |
| equality | [eShop](https://github.com/dotnet/eShop), [CSharpFunctionalExtensions](https://github.com/vkhorikov/CSharpFunctionalExtensions) and `AbstractId` of [IDDD_Samples](https://github.com/VaughnVernon/IDDD_Samples) compare the class and the identifier | the same |
| a class or an interface | Vladimir Khorikov, [Entity Base Class](https://enterprisecraftsmanship.com/posts/entity-base-class/): an interface as the base is "a bad idea" in most cases, because it holds no logic | an abstract class for the values and a final record for the entities, which holds the attributes in place of being an ancestor |
| the version | in a class between `Entity` and its heirs, `ConcurrencySafeEntity` of IDDD_Samples; a possible part of the base for Khorikov | in `Entity`, because every table has it |
| the dates | in the base class of [domain-driven-hexagon](https://github.com/Sairyss/domain-driven-hexagon), and in [CleanArchitecture](https://github.com/jasontaylordev/CleanArchitecture) by Jason Taylor in `BaseAuditableEntity`, a class between the base and its heirs; in none of the others | in `Entity`, for the same reason |
| events of the domain in the base | eShop and [modular-monolith-with-ddd](https://github.com/kgrzybek/modular-monolith-with-ddd) | not before 09, which brings events |
| whether an entity changes | it does, by its methods, in all of them but [library](https://github.com/ddd-by-examples/library), where a change gives a new object | a change gives a new object |
| how much a value holds | several fields, compared one by one, in eShop, CleanArchitecture and modular-monolith-with-ddd; one field in `SimpleValueObject` of CSharpFunctionalExtensions; either in domain-driven-hexagon. Evans: "Treat the value object as immutable" | one field; a value of several fields, such as an amount with its currency, would need another ancestor or a record inside, which nothing in the application asks for |
| who checks a value | the ancestor calls a method that every heir has to write, `validate`, in domain-driven-hexagon; the heir calls `CheckRule` itself in modular-monolith-with-ddd; nobody in the ancestor of eShop and CleanArchitecture | the ancestor, by the list of rules that every heir has to hand over |
| what else the package holds | the root of an aggregate, events, an interface of a repository, commands and results, in different sets | nothing: a storage and a service stand in modules of their own, and the rest has no use yet |
| the text of a value | `SimpleValueObject` and `AbstractId` show it | hidden, a deliberate departure for the sake of secrets |
| the size | Khorikov: what "belongs to all domain classes only", or the base becomes a "God Object" | the rule of the module |

**What these projects can still teach.** Observations of the assistant from their code, of 27 December 2026; none of them is a decision:

| Idea | Where it is seen | Where it meets this application |
|---|---|---|
| a type for each state, so that a wrong action does not compile | library: `Patron.placeOnHold` takes an `AvailableBook`, `checkOut` a `BookOnHold`, and `FindBookOnHold` alone finds the second | the right to a note, open before step 8: a type that exists only after the right has been checked |
| a rule about several objects has a name and a class of its own | modular-monolith-with-ddd: `MeetingCommentCanBeEditedOnlyByAuthorRule`; library: `PlacingOnHoldPolicy`, whose rules stand in a list and answer with a refusal and its reason | the rules of access, once there are several, from 08 on; one comparison with the creator does not need it |
| an expected refusal is an answer and no exception | library: `Either<BookHoldFailed, BookPlacedOnHoldEvents>` | `UpdateNoteService` does so, because the caller goes on: it answers with the note that holds the text; where it stops, an exception is the rule since 1 January 2027 |
| an entity says to which aggregate it belongs | jMolecules: `Entity<Customer, AddressId>` | the first nested entity, perhaps a version of a note in 14 |
| an entity collects its events | eShop, modular-monolith-with-ddd, domain-driven-hexagon | 09, which brings events |

Not worth taking: setters of an entity, as in CleanArchitecture; one repository interface for all entities, which the interfaces for each operation replace; and a library for `Either`, such as Vavr, where an enum or a sealed interface of Java says the same.

The articles on [Ports and Adapters](https://alistair.cockburn.us/hexagonal-architecture) by Alistair Cockburn and on [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) by Robert C. Martin say nothing about base classes or a common module.

**Whether a value hides its content.** Raised by the author on 26 December 2026 and done on 27 December 2026, when the author asked for the ideal form of `common`. Until then `toString` of `ValueObject` showed the content, and `Password`, `PasswordHash` and `NoteContent` hid theirs, so a new secret was safe only if its author remembered it. No code of the application writes a value into a log today; the text appears in the messages of tests, and in a log if somebody passes an object to it.

| Option | If the author of a new value forgets | Price |
|---|---|---|
| the ancestor hides, and a value that may be shown says so; chosen | a log lacks a detail | the same method in `EntityId`, `EntityVersion`, `EntityCreatedAt` and `EntityUpdatedAt`, in place of the three that hide; a failed test shows less |
| each secret hides itself, as it was | **a secret stands in a log** | none in the code |
| an abstract method that every value has to answer | does not compile | a line in each of the eleven values, most of them alike |

The first is the principle that a mistake has to be harmless where it cannot be made impossible. The identifiers, the version and the dates are shown, because a log is of no use without them; a username is hidden as well, being personal data, and the identifier of the user stands beside it. A shown value gives its bare text, such as `version=0` in place of `version=EntityVersion[value=0]`, because the entity names the field already.

The core does not become easier to move by an ancestor. It is easy to move because no signature names a type of the JDK, and a record is a plain structure in every language; what the ancestor gives is clarity and likeness. It reverses the rule of `CLAUDE.md` that like parts have no common ancestor, which was meant for a universal entity with code of its own: at first nothing was inherited but the names of the fields, and since 26 December 2026 the common rules are inherited as well, which the rule now says.

The version and the dates mean the same in every entity, as the author remarked, so one type of each serves all of them, in place of a pair for each function; the identifier stays separate, because exchanging a note and a user is a real mistake and exchanging their versions is hardly one. The types and the ancestors stand in a module `core-model/common` in the package `common.model`; until 27 December 2026 it was divided into `entity`, `values` and `constants`. With them `core` has a few files more, and every new entity saves three types. The names `Version` and `CreatedAt` were tried first, and `Version` met the annotation `@Version` of Spring Data and Jakarta Persistence in all six mapped classes; `EntityVersion`, `EntityCreatedAt` and `EntityUpdatedAt` have no such trouble. When the functions become services, the module goes with each of them as `core-validation` does.

The module was first called `shared`, a name that the author did not like, and has been called `common` since 25 December 2026, at the word of the author. Known projects were compared before, their directories and some of their files opened:

| Where the ancestors stand | Project | What the name says |
|---|---|---|
| `domain.shared`, `shared/domain` | [dddsample](https://github.com/citerus/dddsample-core), [ddd-forum](https://github.com/stemmlerjs/ddd-forum) | who uses it |
| `common.domain.model`, `Domain/Common`, `commons` | [IDDD_Samples](https://github.com/VaughnVernon/IDDD_Samples), [CleanArchitecture](https://github.com/jasontaylordev/CleanArchitecture) by Jason Taylor, [library](https://github.com/ddd-by-examples/library), which has only a `Version` there | who uses it |
| `BuildingBlocks/Domain` | [modular-monolith-with-ddd](https://github.com/kgrzybek/modular-monolith-with-ddd) | what it is: the parts of which a model is built |
| `SeedWork` | [eShop](https://github.com/dotnet/eShop) | a metaphor, which the [guide of Microsoft](https://learn.microsoft.com/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/seedwork-domain-model-base-classes-interfaces) has to explain, naming Common and SharedKernel as alternatives |
| `ddd`, `ddd.types` | [domain-driven-hexagon](https://github.com/Sairyss/domain-driven-hexagon), [jMolecules](https://github.com/xmolecules/jmolecules) | the approach, as an abbreviation |
| `model`, `domain` | the Spring PetClinic, Spring Data | the layer |

`common` is one of the two most frequent names and a plain word that needs no explanation: the module holds what all entities and values have in common. Its known weakness is that anything could be put under it, so the rule of the module is that it holds only what every entity or every value has; a type that two functions happen to use does not belong there. `core-model/entity` was rejected because it misleads, the module holding values and constants as well, and none of the compared projects uses it. For the same reason the whole module was called `core-entity` only for some hours on 31 December 2026 and became `core-model` again: it holds values such as `NoteContent` and `Password` beside the entities, and its packages are named `model`, so one layer would have had two words. `core-model/building-blocks`, after the "Building Blocks of a Model-Driven Design" in the [reference of domain-driven design](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf) by Eric Evans, was recommended by the assistant and not taken: it has two words, and in the book services and repositories are building blocks too, which stand in other modules here.

The names follow one rule: the first word says whose the value is, `Note`, `User` or `Entity` for all, and it is left out only where the word can belong to nothing else, such as `Password`. `CreatorId` broke it, because a group or a comment will have a creator as well, and became `NoteCreatorId`; an owner will be a `NoteOwnerId`.

DRY, KISS, object-oriented programming and SOLID, which the author added to the list, can be followed as well, but not each to its limit at once. SOLID contradicts nothing here: one action for an interface, narrow ports and dependencies inwards are its principles. The others pull in different directions in three places:

| In dispute | Where | Recommended |
|---|---|---|
| DRY and clarity | `User` and `Note` repeat the identifier, the version and the dates | the repetition stayed until 26 December 2026, when `Entity` took the common fields with their checks; DRY forbids to repeat knowledge, such as the rule of a name, and not lines that look alike |
| KISS and a type for each field | more small files | a type for each field without an interface: more files, each clear at once |
| objects that act and a core that describes | who decides, the object or the service | a rule about the object itself stays with the object, as `Username.RULES`; the order of the steps stays in the service |

Where the principles disagree, the measure of the core decides.

**SOLID on every level.** Decided by the author on 25 December 2026: SOLID is applied radically, on every level of the application.

| Principle | What it means here | Where it is not met yet |
|---|---|---|
| single responsibility | a rule, a class, an interface and a module each have one reason to change | `UserConstants`, gone since 1 January 2027, held the name, the password and its hash. By the wording of Martin, which asks who wants a change, these are several reasons; the author counts by what is changed, so that a constant, the data and the behaviour are changed by different actions, and by this measure the file has one |
| open for extension, closed for change | a new storage is a new module and changes no other part | – |
| substitution | every storage keeps the same promises, stated once in `UserStorageTests` and `NoteStorageTests`, and names every expected refusal itself, `USERNAME_TAKEN` and `ID_TAKEN` | – |
| interface segregation | one action for an interface, and a caller receives only what it uses | `ReadUserStorage` has three methods for three callers: the page, sign-in and signing up |
| dependency inversion | the technologies depend on the description of the application, never the reverse | – |

The limit is the one of the atoms: a part with one reason to change is not divided further.

**A descriptive structure of the whole application.** Decided by the author on 25 December 2026 as a principle; the names follow from it.

| Name | What it did not say | Now |
|---|---|---|
| the module `core` | that entities and use cases are two layers | `core-model` and `core-service`; `core` is the common name of all that knows no technology |
| the module `core/common` | what is common; it held two things with two reasons to change, and a module of this name gathers whatever comes, which would tie the later services to each other | `core-validation`; the rest went where it belongs |
| the modules `spring-data/*` | their packages are named `storage.jpa` and their tests `spring-storage-tests`, so one thing had two names; their jars were also named like those of Spring Data | `spring-storage/*` |
| the package `record` | what a record is here; it read like the word of Java and belongs to the language of a storage | dissolved into `spring-service` and the constants of `User` and `Note` |
| `PasswordHasher` | that it is a port | kept is recommended: the name says what it does, and `HashPasswordPort` would bring back a word that is not clear to everybody |
| `UserCreation`, `NoteCreation`, `NoteUpdate`, while the service of a change answers `UpdateNoteOutcome` | that it is an outcome | not decided; goes with the step of the outcome |

The structure from 25 December 2026 until 1 January 2027; what came after it stands below:

```
core-validation/        what a rule is                              no technology
core-model/             what there is
    common/  user/  note/
core-service/           what can be done
    user/  note/
core-storage/           what is needed of a storage
    user/  note/
core-security/          that a password is hashed
spring-service/         how it is carried out, and in the test       Spring
                        fixtures what every storage promises
    user/  note/  configuration/
spring-web/             how it is shown, and in its test fixtures what a user does in a browser
    thymeleaf/
spring-security/        how a user is recognised
spring-storage/         how it is stored
    jpa/  jdbc/  mongodb/
spring-database/        where it is stored
    postgresql/  mysql/  mongodb/
spring-application/     what is started
    jpa/  jdbc/  mongodb/
```

The dependencies go one way, from the modules of Spring to those of `core`. There are 25 modules and no more than two levels. `user` and `note` share the language of the rules and `core-model/common`, which says what an entity and a value are and holds the version and the dates that every entity has. A module `core-model/record` for the dates alone had been rejected before, because nothing whole was left for it.

**The structure tried by functions.** Six changes were made after the division, on 25 December 2026, and git shows which modules each of them touched, the tests aside:

| Function | Modules |
|---|---|
| a note is saved from its page | the pages |
| a form sent twice makes one note | `core-service/note`, `core-storage/note`, `spring-service/note`, the three storages, the pages |
| a note has a page of its own | `core-service/note`, `spring-service/note`, the pages |
| the page of the note opens after its creation | the pages |
| a stored note is changed, without a page yet | `core-model/note`, `core-storage/note`, `core-service/note`, `spring-service/note`, the three storages |
| a note is edited on its page | the pages |

**The function first, then the layer.** On 1 January 2027 the modules without technologies were turned round at the word of the author, and `core-validation` was dissolved into the constructors of the values:

```
core/domain/            what an entity and a value are              no technology
user/                   domain/  service/  storage/  security/
note/                   domain/  service/  storage/
```

The blueprint of a modular hexagonal application, brought by the author on the same day and compared in [How an entity holds its own fields](entity-attributes.md#a-blueprint-compared-with-the-project), has the same order. This is how its parts are called here:

| Blueprint | Here | Difference |
|---|---|---|
| `kernel/ddd` | `core/domain` | none; the types of jMolecules take its place in 01 |
| `kernel/shared` | `core/exception` with `ValidationException` | only what both functions use already |
| `user/domain` with `UserRepository` and `PasswordHasher` | `user/domain`, `user/storage`, `user/security` | what is needed from outside stands apart, so a page cannot reach for it |
| `application/port/in` | `user/service` | a word that is clear without knowing the approach |
| `application/service` | `user/service/spring` | a class for each action; the core holds no list of steps |
| `application/dto` | none | a service takes and returns values of the domain |
| `adapter/out/persistence/jpa` | `user/storage/jpa` | the adapter stands under what it carries out, without the levels `adapter` and `out` |
| `adapter/out/security/springsecurity` | `user/security/spring` | the same |
| `adapter/in/springweb` of each function | `user/web/thymeleaf`, with the frame of the site in `core/web/thymeleaf` | the layout, the texts and the security of the site are shared |
| `bootstrap/spring` | `core/application/jpa`, `/jdbc`, `/mongodb` | one for each technology of storage |
| `jdkhttp`, `inmemory`, `simple`, `purejava` | none | first versions to be deleted later; those with Spring exist |
| a package that is deleted to change an adapter | a module of Gradle that a starting point does not name | the others stay and are tested |

**Three directories.** The shared modules kept the prefix `spring-` for a few hours, and their removal was proposed as `web`, `storage`, `database`, `service` and `application` beside `core`, `user` and `note`. The author went further: only `core`, `user` and `note`. What every function shares therefore stands in `core`, with the same layers as a function.

| Before | Now |
|---|---|
| `spring-service/configuration`, `service.configuration` | `core/service/spring`, `core.service.spring`, named like `user/service/spring` |
| `spring-storage/jpa` and its like, `storage.jpa` | `core/storage/jpa`, `core.storage.jpa` |
| `spring-database/mysql` and its like | `core/database/mysql` |
| `spring-application/jpa` and its like | `core/application/jpa`, whose class stays in `com.example.notes` |
| `spring-web/thymeleaf` | the frame in `core/web/thymeleaf`, the pages in `user/web/thymeleaf` and `note/web/thymeleaf` |

The pages had to be divided: they use the services of both functions, and as a whole in `core` they would have closed a circle, `core` to `user` and `user` to `core`. For the same reason `LayoutControllerAdvice` went to the user, and the names of the columns of a function left `JPAConstants` and its like. The tests of the pages of a note no longer need a stand-in for the service of users. The price: `core` holds modules without a technology and modules with one, as a function does, so "it lies in `core`" no longer means "it knows no framework"; the last word of the path says it. And the starting points lie in `core` while they depend on the functions; no class of `core` outside them does.

The path of a module is now its package, a function stands in one directory, and a later service takes this directory. The packages, the classes and the dependencies between the modules are the same as before, so only paths changed. The price is that a list sorted by name no longer shows at once which modules know no technology: it is every module without `spring` or a technology of storage in its path. On the same day the services followed, `spring-service/note` with the package `service.note` became `note/service/spring` with `note.service.spring`; of `spring-service` only `configuration` was left, because both functions use it. The storages came next, `spring-storage/jpa` with the package `storage.jpa.note` became `note/storage/jpa` with `note.storage.jpa`, and the same for JDBC, MongoDB and a user; `spring-storage` keeps what both functions share, the names of the columns, the converters of MySQL and the settings. The price is six small modules in place of a part of three. The last was `spring-security`, now `user/security/spring` with the package `user.security.spring`: all of its classes serve the user, and none knows a note. The table above names the modules as they were called then.

No function of a note touched a module of the user, and `core` changed only where the application learned something new. The price is seen as well: what the storage has to do is written three times, nearly alike. The first change of a stored record confirmed both: no module of the user and no setting changed, and the method `update` is nearly the same in the three storages.

**The packages `service` and `storage`** were named `port.in` and `port.out` until 25 December 2026, when the author noticed that these names pass the check of this section badly: "in" and "out" do not say of what, the package repeats what `...UseCase` and `...Port` already say, and `port` is a level that holds nothing else. They are in use, but there is no common word. Of the twelve Java repositories with the most stars that GitHub finds for "hexagonal architecture", looked through on that day, two have `port/in` and `port/out`, [buckpal](https://github.com/thombergs/buckpal), the example of a book, and the one of [Woltmann](https://github.com/SvenWoltmann/hexagonal-architecture-java); others say `ports/inbound`, `port/input` or `ports/driving`, and [one](https://github.com/AlicanAkkus/Modular-Architecture-Hexagonal-Demo-Project) has `usecase` and `port` side by side in each function. That pair was tried first, and `port` failed the same check: a developer who does not know the approach thinks of a network port, and the author asked at once how `usecase` differs from `port`. The package is therefore named after what the application needs, as the author proposed: `storage`, and a package of its own for `PasswordHasher`, which stores nothing, now `user.security`. A later need gets a package of its own name, so that the tree lists the needs.

**One rule for the names**, taken on the same day on the questions of the author. A layer has one word, which stands in the module, the package and the ending of the interface, and the implementation puts its technology in front:

| Promised in `core` | Carried out with Spring |
|---|---|
| `note/service`, `note.service`, `CreateNoteService` | `note/service/spring`, `note.service.spring`, `SpringCreateNoteService` |
| `note/storage`, `note.storage`, `CreateNoteStorage` | `note/storage/jpa`, `note.storage.jpa`, `JPANoteStorage` |
| `user/security`, `user.security`, `PasswordHasher` | `user/security/spring`, `user.security.spring`, `SpringSecurityPasswordHasher` |

`PasswordHasher` is the one interface without the word of its layer: the name says exactly what it does, and `Security` at its end would add nothing. A package begins with the function, in `core` and, decided on 31 December 2026, in the services and the storages of Spring as well: `note.service.spring`, `note.storage.jpa`. Until then a module of Spring began with its subject, `service.note` and `storage.jpa.note`; both were renamed on 1 January 2027; the reason for the change is in [spring-modulith.md](spring-modulith.md#the-names-of-the-packages). The names before were `core-use-case`, `CreateNoteUseCase` and `CreateNotePort`, the usual words of clean and hexagonal architecture: a service of `core` is a use case, or an entry port, and an interface of the storage an exit port. The price is that these words are lost in the code, that "use case" says more exactly what the module holds, and that from 53 on a service is also a separate application.

A list of all the classes with their modules and packages was compared with the rule on 25 December 2026. `PasswordHasher` is the only interface that departs from it. Two unevennesses are left in the content and not in the names: the outcome of a creation in the storage is an enum for both, `UserCreation` and `NoteCreation`, the second since the same day, while a service answers a taken username with `UsernameTakenException`, and a creation of a note cannot be refused; and `CurrentTime` stood twice until it was removed on the same day. The first has a step of its own in the [README of 01](../../01-monolith/README.md#open-questions). A service has a class for each action, while a storage has one class for all the operations of an entity, because they share the mapping of one technology.

**Why both `service` and `storage`**, as the author asked on 25 December 2026, although `ReadNotesService` and `ReadNotesStorage` have the same method today. A use case is called by a page and carried out by a service; an interface of the storage is called by the service and carried out by JPA, JDBC or MongoDB. At a creation the difference is seen: the use case takes a text and a creator and makes the note, with its identifier, date and version, while the storage writes a note that is made already; with one interface every storage would have to make it. The two do not weigh the same. Without the interfaces of the storage the service would depend on one technology, so they are needed. The interfaces of the use cases have one implementation each and could be left out, as many applications with Spring do; they stay so that `core` itself says what the application can do.

**How a division is decided.** The structure of the modules was changed several times on 25 December 2026, each time because one question had not been asked. The questions, in their order:

1. What is it? A part that can only be named "common" or "the rest" is divided further by what it holds.
2. Does it have one reason to change? Two reasons are two parts: what a note is, and what can be done with it.
3. What does a later microservice take? Its function whole, without a function that it does not serve.
4. Does a planned technology change it? In the part without technologies the answer has to be no.
5. Is it readable from the tree alone, with established names and without needless nesting?
6. Is it an atom or a splinter? What always changes together stays together.
7. Who uses it? If one part of a module is used by some and the other part by others, the boundary exists already, and the build can guard it. The list of the imports shows this without an opinion.

The seventh question was added on 25 December 2026 by the case of `service` and `storage`, then `usecase` and `storage`. By the sixth one they had been left in one module, because a new action mostly changes both. The imports say otherwise: the pages use only `service`, JPA, JDBC and MongoDB only `storage`, and the services both. `core-storage` became a module on the same day, on the proposal of the author.

**What is needed beside how it is done.** With that division the modules stand in pairs, `note/storage` and `note/storage/jpa`, `user/security` and `user/security/spring`, `note/service` and `note/service/spring`: the first says what is promised, the second carries it out. An observation that follows from it: a new technology adds a module on the right side only, and a new function adds to both.

**The application as a construction set.** The view of the author of 25 December 2026: the more the application is divided into atoms, from classes and packages to modules and later microservices, the closer it is to the ideal architecture. The assistant adds a limit that agrees with the rule of atomicity in [conventions.md](../conventions.md#java): an atom can be named without "and", understood by itself and changed by itself, and a part that is always changed together with another one is a splinter. The price of dividing grows with the level: a class costs a file, a module a build file and dependencies, a microservice the network, its failures and the loss of a common transaction. A service is therefore not a cleaner module but a module that has to live separately, and good atoms make it easy to take out in 53 and 57.

MVC, MVP and MVVM, added to the list as well, are patterns of an interface and not of the core: they say how a screen is divided, and stand in an adapter in front of `service`. The pages here follow MVC, the way of Spring MVC with Thymeleaf; a client in React or on a mobile device may follow MVVM later, with a view model of its own. The core does not know which of them is used, and this is one more trial of its measure: a change from one to another changes no file of it.

One limit is known: Spring WebFlux of 76 needs signatures that do not block, and so ports of its own, unless that stage finds another way.

JSpecify, `@Nullable` and `@NullMarked`, is a library too, but its names say what they mean, and it has no behaviour. Whether it stays is to be considered.

### The structure checked by lists

The modules, their dependencies, the packages, the names and the visibility of every class were listed from the code on 25 December 2026 and compared with the rules. What holds:

- `core` imports nothing but the JDK and the annotations of JSpecify;
- every dependency points to `core`, no module knows a function that it does not serve, except the pages, the storages and the tests, which serve both;
- no package lies in two modules, apart from the root package of the three starting points, of which only one is started;
- module, package and ending of an interface have one word in every layer, with `PasswordHasher` as the known exception.

The first row of the list, the creator of a note as a plain UUID in JPA and JDBC as well, was taken by the author on the same day and is done, and so are the time and the new identifiers. Two breaches were corrected on that day: the packages `web.thymeleaf` and `web.thymeleaf.user` knew each other, so `FormRules`, which is `FieldRules` now, moved to a package of its own, `web.thymeleaf.form`; and `spring-storage-tests` declared `spring-tx`, which none of its classes imports.

What is uneven, in the order in which the assistant recommends to take it; none of it is decided:

| Place | What is uneven | Recommended |
|---|---|---|
| refusals of the services | a change of a note answers with a value, the note in which the text stands, a taken username with an exception, `UsernameTakenException` | settled on 1 January 2027: both stay, and the question whether the caller goes on decides |
| names of the outcomes | `NoteCreation`, `NoteUpdate`, `UserCreation` and `UserUpdate` in the storage do not say that they are outcomes; `UpdateNoteOutcome` of the service is gone since 1 January 2027 | one ending |
| the parameter `creatorId` of the actions | it means the one who asks, and not the creator of the note | a type of its own, together with one place for the signed-in user, described below |
| visibility | the services and the classes of `user/security/spring` were `public`, although no other package uses them | done on 1 January 2027: they are hidden as the storages are; the form objects, the validators and the configuration of the pages stay `public`, as in the Spring PetClinic |
| `UserStorageTests` and `NoteStorageTests` | they also test the rules of the services | the tests of the services in classes of their own |
| `ReadUserStorage` | three methods for three callers | divided when a user is changed, in step 9 |

**`NoteCreatorId` and `UserId`**, asked by the author on 25 December 2026: are they compatible, and can they come apart? For the compiler they are two types, and neither is accepted in place of the other. They agree only by the value: both hold the UUID of the user. No class of the application turns one into the other; both are read from `Principal.getName()`, `UserId` in `LayoutControllerAdvice` and `NoteCreatorId` in five methods of `NoteController`. What follows:

| What may happen | What the user would see | What guards against it |
|---|---|---|
| one type is mistaken for the other in the code | nothing, it does not compile | the types |
| one of them gets another representation, such as a text | an error of every page of notes | the page tests, which sign in and create a note |
| the name of the principal becomes the subject of an identity provider, in 39 or 43, and this is a UUID as well | **no error: the text is read as a `NoteCreatorId`, no note has it, and the list is empty** | nothing yet |
| a user is deleted and the notes stay | notes without a user | nothing since 1 January 2027, when the foreign key went; decided with step 9.4 |
| a note is handed over, in 16 | the creator is no longer the one who may change it | an owner of its own beside the creator, as planned; what this asks of the present code is described below |

The third row is the only silent one. Its remedy is one place that finds the user of the application from the signed-in principal, in place of the six that read the name now. Recommended and not decided: before the REST API, which would add more such places, and in any case before 39. One common type for both was rejected again: the notes would need the model of the users.

**The creator, the owner and the one who asks.** The author reminded on 25 December 2026 that an `NoteOwnerId` will be needed as well. Until 16 the note has one field, as decided, and nothing is added in advance. The question showed something else: `NoteCreatorId` stands for two things now. In `Note` it says who created the note. In the parameters of the four actions, `create`, `readById`, `readByCreatorId` and `update`, it says who is asking, and the two are equal only as long as nobody but the creator may do anything with a note. In 08 a user with a role asks, who is neither the creator nor the owner; in 12 somebody without an account does.

| Way | What it gives | What has to be given up |
|---|---|---|
| `NoteCreatorId` stays the parameter, and 16 puts `NoteOwnerId` in its place | nothing to do now | the signatures of the actions change in 08 and again in 16, with every page and the REST API that call them |
| one type for a user of the notes, and the role only in the name of the field | the fewest types, and an equality without a conversion | the creator and the owner can be exchanged in a constructor without an error of the compiler, and the wrong user gets the rights |
| `NoteCreatorId` and later `NoteOwnerId` for the fields of the note, and a type of its own for the one who asks | every name says what it means; 08 and 16 change the rule of access and the storage, and leave the signatures of the actions | one more small type, and a comparison of two types by their value, kept in the one place that decides about access |

The third way is recommended and not decided; `RequesterId` is proposed as the name of the type. The separate types for the roles have an example in the samples of Vaughn Vernon's book on Domain-Driven Design, whose [context of collaboration](https://github.com/VaughnVernon/IDDD_Samples/tree/master/iddd_collaboration/src/main/java/com/saasovation/collaboration/domain/model/collaborator) has `Creator`, `Owner`, `Author`, `Moderator` and `Participant`, none of which equals another one with the same data, and obtains all of them from the user of another context through one interface, `CollaboratorService`. The type for the one who asks is not taken from there.

It belongs to the step that finds the signed-in user in one place: this place then returns the one who asks, and not a `NoteCreatorId` as the recommendation above assumed. With the REST API built before it, the change would concern twice as many callers.

**What comes from outside: who, when and which identifier.** Thought through on 25 December 2026 at the command of the author. The questions about another generator, about the present time and about `NoteCreatorId` had one cause: a value that the application receives from its surroundings was fetched wherever it was needed, the identifier in three places, the time in two and the signed-in user in six. Each should enter through one place. The time and the identifier do so since the same day; the signed-in user is a recommendation and not a decision.

For the time and the identifier no interface of the project is needed, contrary to what was recommended before:

| Need | Ready means | Checked |
|---|---|---|
| the present time, in whole milliseconds | `java.time.InstantSource`, which `Clock` implements; `Clock.tickMillis` gives whole milliseconds, so the class `CurrentTime` is gone, and `InstantSource.fixed` gives a test its time | on Java 25: 200,000 values without a fraction of a millisecond |
| a new identifier | `org.springframework.util.IdGenerator` of Spring, with `JdkIdGenerator`, which gives a UUID of version 4 | in Spring Framework 7.1.0; `AlternativeJdkIdGenerator` is not suitable, because its values carry no right version and variant |

`core` declares neither. Since the steps of an action moved into `spring-service`, nothing in `core` asks for the time or for an identifier, so `random()` simply left `NoteId` and `UserId`, and a service in another language takes the means of that language. The price is two beans declared by hand, because no factory method for either was found in Spring Boot, and a place for them that both functions share: `core/service/spring`, with `TimeConfiguration` and `IdentifierConfiguration`, rather than a copy in every starting point. The name of the module was chosen by the assistant and may be reconsidered; `common` would not say what it holds.

Tried on copies: with a finer time than milliseconds `timeOfTheServiceIsStoredWithoutLossOfPrecision` fails, a test added with this step, because until then `StorageTests` gave every date itself and no test noticed the precision that the services use; and a generator of version 7, put into `IdentifierConfiguration` alone, reached the services, with all the tests of JDBC on MySQL passing. A generator in the class of configuration is therefore the only change for another one.

For the signed-in user the PetClinic shows the way: a method with `@ModelAttribute`, as its `findOwner`, called before every handler of the controller. To be tried on a copy before it is taken: a model attribute can also be filled from the parameters of a request, and a foreign identifier must never enter in this way; an argument resolver of Spring MVC is the alternative without this risk.

Recommended next: the signed-in user. The form of a refusal was settled on 1 January 2027.

### How strict the project is

The author wants the strictest rules of architecture, patterns and structure that are possible, on every level, and asked on 1 January 2027 how far the project has come. A rule is as strict as what happens when it is broken, so each level is judged by who notices it. Checked on a copy with Error Prone 2.54.0, NullAway 0.14.4, `-Xlint:all`, fourteen rules of ArchUnit and Spring Modulith 2.2.0 in the starting point for JPA.

| Level | Rule | Who notices a breach now | Found |
|---|---|---|---|
| modules | `core` knows no function, `user` and `note` do not know each other, a page reaches no storage | the compiler | no breach |
| dependencies | a module declares what it imports, and passes nothing on | the compiler, since the change below | 22 uses of `api`, 2 of them needed; corrected |
| visibility | public is only what another package uses | nobody | 9 classes of Spring were open; corrected |
| layers inside the core of the application | no library, no clock, `domain` knows no other layer | the compiler for libraries; nobody for `Instant.now()` | no breach |
| values and entities | records, checked in the constructor | the compiler for a wrong type; nobody for a forgotten check | no breach; two values accept too much, see below |
| `null` | every package is `@NullMarked` | the editor only | one place, `FieldValidator`; corrected |
| schema | `not null`, `unique`, the lengths | PostgreSQL and MySQL, and Hibernate at the start; in MongoDB only the unique index and the model | as known |
| functions | they meet through `domain` and `service` | nobody | one breach, in the tests |

**`api`.** With no `api` at all the code does not compile: `cannot access AggregateRoot`, in every module that uses a `Note`. With `api` for `core/domain` in the two domains everything compiles and all 217 tests pass. The [documentation of Gradle](https://docs.gradle.org/current/userguide/java_library_plugin.html) says "Prefer the implementation configuration over api when possible" and lists the types of public methods as `api`; where every module names its imports by itself, this second advice only hides a missing line.

**What is left,** none of it decided, the most useful first:

1. `NoteCreatorId` stands for the creator and for the one who asks, and the signed-in user is read from `Principal` in several places; described below as `RequesterId`.
2. `NoteVersion` and `UserVersion` accept every number, and `NoteController` uses this: `-1` stands for "no version was sent". `PasswordHash` accepts an empty text. A value that means "nothing" is no value of its type.
3. Corrected on the same day: `NoteStorageTests` created its user through the storage of users; `TestNoteCreators` did it through `CreateUserService` for some hours, until the tests of the notes needed no user at all, and `TwiceAtOnce`, which both functions use, stands in the test fixtures of `core/service/spring`.
4. `UserStorageTests` and `NoteStorageTests` also test the rules of the services.
5. Settled on the same day: a public implementation, `Instant.now()` in the core, a private method, a `null` and a circle stop the build now. What nobody notices still is a value without its checks and a `switch`.

**What notices a breach since 1 January 2027.** Each was seen failing on a copy with a planted mistake, except the rules marked with a star, which were not tried:

| Tool | Where | Notices |
|---|---|---|
| NullAway | every compilation | a `null` where none is allowed |
| ArchUnit, `core/archunit` | `ArchitectureRules`, run by a test of each starting point, such as `JPAArchitectureTests` | a clock or a random identifier in the core of the application, a model that is no record, a public implementation, a private method; a library in the core\*, `domain` that knows another layer\*, a page that reaches a storage\*, `user` and `note` that know each other\*, a field that is injected\*, a private constructor\*, a circle of packages\* |
| jMolecules, its rules for ArchUnit | the same | a value that refers to an entity, seen on an earlier copy |
| Spring Modulith, `core/modulith` | `ModularityTests` of each starting point | a function that reaches past `domain` and `service` of another one, also in the tests |

The rule about private constructors leaves out the enums, because the compiler writes such a constructor for each. The rules read the code of the application and not the tests, which have private methods.

### The strict project: the review of the rules

On 1 January 2027 the author decided that the project is strict, as if the word stood on it: it follows every known convention, standard and specification in all of its parts, with abbreviations in capitals as a departure of its own, `JPANoteStorage` where Spring writes `JpaRepository`. Everything else was reviewed. The rules of `CLAUDE.md` were compared with their sources and the code was measured on that day.

**What contradicts a source and was recommended to change.** The answers of the author stand below the table; none of it changes the code now.

| | Now | The source says | Extent | What is given up |
|---|---|---|---|---|
| 1 | no comments and no Javadoc | the [style of Google](https://google.github.io/styleguide/javaguide.html#s7.3-javadoc-where-required): Javadoc "for every visible class, member, or record component", optional for self-explanatory members; the PetClinic describes its classes | 58 public types of the main code | the rule of 25 December 2026; comments inside a method stay out, and a Javadoc says what the name cannot |
| 2 | constants in an interface | "Effective Java" and S1214 of SonarQube: a class that cannot be created, `final` with a private constructor | 15 files, each with a warning switched off | the ban on private constructors |
| 3 | `api` in two places | the [documentation of Gradle](https://docs.gradle.org/current/userguide/java_library_plugin.html): a type in a public method, a superclass or a public annotation is `api`, everything else `implementation`; [JSpecify](https://jspecify.dev/docs/using/) asks for `api` as well | about 20 lines, removed on the same day | the strictest possible hiding; that every module declares what it imports stays beside it |
| 4 | Gradle projects without code, such as `user` | [Gradle](https://docs.gradle.org/current/userguide/best_practices_structuring_builds.html) advises to avoid them | 10 projects | one line for a module in `settings.gradle` becomes two |
| 5 | no limit for the length of a line, the longest has 194 characters | the style of Google: 100 | 89 lines | – |
| 6 | the pages name no language, all have one title, and the fields of the sign-in say nothing of their purpose | [WCAG 2.2](https://www.w3.org/TR/WCAG22/): 3.1.1 and 2.4.2 at level A, 1.3.5 at level AA | the layout and two forms | the likeness to the PetClinic in this place, because a standard stands above it |
| 7 | the compiler warns of nothing | strictness is what stops the build: `-Xlint:all` with `-Werror`, NullAway as an error | two exceptions without `serialVersionUID` | a few lines in the root `build.gradle` |

**What the author decided on the same day:**

1. Javadoc: not now. Ideally the code and the structure document themselves; to be thought over at the publication.
2. Constants: settled later on the same day, see [Where a constant belongs](#where-a-constant-belongs). At first the recommended form was allowed and the question asked more deeply: where does each constant belong, and is a file of constants needed then? An observation for it: of the 29 constants of `UserConstants` and `NoteConstants` 13 are messages about `null`, which only a mistake in the code can cause and NullAway will find before the start, and 5 are the texts of a hidden value. Without them the rules of a username, a password and a text are left, each used by one value.
3. `api`: as little as possible. The advice of Gradle is made for a library whose users are unknown: whoever calls a method has to get its types without knowing where they come from. Here every user is a module of the same build, declares what it imports and is compiled at once, so a missing line is noticed immediately.
4. The empty projects: removed on the same day, as described below.
5. Lines: never wrapped; the cause of a long line is looked for.
6. The language and the titles of the pages: as in the PetClinic for now, to be thought over before the publication.
7. Warnings as errors: when the time has come, with NullAway.

**Where the long lines come from.** 39 lines have more than 120 characters, 23 of them in the main code:

| Cause | Lines | What it says |
|---|---|---|
| a record with five or six fields, and its conversion for JDBC and MongoDB | 8 | `Note` and `User` carry the version and both dates; a type for these three would shorten all eight, and was considered before as common attributes |
| a constructor with three to five dependencies | 4 | `NoteController` has four services and the generator of identifiers, because it serves four actions |
| a method of a controller with four to six parameters | 3 | the way of Spring MVC |
| `@Column` with its attributes | 4 | the mapping repeats the schema on purpose |
| an exception with its message | 4 | the message is a constant of a file |

The second row led to a breach of a rule: `NoteController` decides what happens to an outdated edit and creates the separate note itself, while the rules of the application belong to the services. The REST API would have had to repeat this decision. Corrected on the same day: `UpdateNoteService` saves the text as a note of its own and answers with the note in which the text stands, or with nothing if there is no such note, as reading does; `UpdateNoteOutcome` is gone. The price is five dependencies of the service in place of three, and one more reading after a change, which gives the new version that an API needs. The constructor of the controller stays as long as it was, because the page of a new note needs the same services.

**The empty projects.** `include 'note:web:thymeleaf'` names a path, and Gradle makes a project of every part of it, also of `note` and `note:web`, which are only directories. There were ten: `core`, `core:application`, `core:database`, `core:service`, `core:storage`, `core:web`, `note`, `note:web`, `user` and `user:web`, beside the 31 modules. Each built an empty jar and stood in the list of the editor. Since the same day every module has a flat name, `note-web-thymeleaf`, and its directory stands beside it in `settings.gradle`. The price is two lines for a module in place of one. A loop over the directories would need one line, but it would be logic of the project's own in the build, so the form of the documentation was taken.

**What is stricter than the conventions and stays:** no field injection, no wildcard imports, records for the model, `this.` before a field, an interface for each action, no `switch`, no private methods and no nested classes, no library in the core of the application, the smallest visibility. No source asks for the bans on `switch`, private methods and nested classes, and none forbids them; they are preferences of the project and are not called violations elsewhere.

**What already agrees:** the class with `main` above all packages, as [Spring Boot](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html) recommends, packages by function and a `Validator` for a form as in the PetClinic, the standard directories, `Tests` at the end of a test class, Conventional Commits, `.editorconfig`.

**What is known and put off, each with its date:** the credentials in the files of the modules of the DBMS, against factor III of The Twelve-Factor App, until 24; the password in the API and the rest of ASVS, until the minimum viable product is done; the `LICENSE` and the placeholder `com.example`, until the publication.

### How one function hears of another

A deleted user leaves notes behind, and `user` does not know that there are notes. Solved on 1 January 2027 by an event: `SpringDeleteUserService` announces `UserDeletionStarted`, and `UserDeletionListener` in `note/listener/spring` deletes the notes before the user is deleted. It is the one module that knows both functions; `ArchitectureRules` names it as the exception, and Spring Modulith allows it, because it uses only what `user` opens.

The listener runs in the same thread, so a failure stops the deletion and the user stays. With a broker in 53 the same event leaves the process, and then a lost message has to be taken care of. A note that another open session creates in the same moment would be left without a user; ending the other sessions, which ASVS asks for, closes this gap and is put off with the other questions of security.

### The schema divided by function

`core` depends on no function in its code, but `schema-mysql.sql` and `schema-postgresql.sql` in `core/database` created the tables of both until 1 January 2027, the last place where `core` knew what its functions store. Each function has its own file since that day, at the word of the author: `user/database/mysql` and `note/database/mysql` and the same for PostgreSQL. No setting was needed, because Spring Boot looks for `schema-mysql.sql` in every module on the class path. All tests pass.

The foreign key from a note to its user had to go, because the files are run in the order of their names, the one of `note` first. On MySQL the key had brought an index for `creator_uuid` with it, so the file names this index now, as the one for PostgreSQL did before. A database that exists already keeps its old key until its tables are dropped. What speaks for giving the key up: MongoDB never had it, so all five combinations would behave alike; the notes and the users can then stand in two databases, which 57 needs; and a note refers to its creator by an identifier alone in the code already. What is given up: PostgreSQL and MySQL no longer refuse a note whose user does not exist, and they no longer stop the deletion of a user who still has notes, which the service now has to take care of by itself, when the deletion of an account is built.

### Where a constant belongs

Asked by the author on 1 January 2027 as a question about the ideal structure, and decided on the same day: a constant stands in the class that uses it and is private.

The constants were counted first. There were 72 in 15 files, and 54 of them were used by one class. So the files did not share anything; they kept the values away from the only place that needs them. What the constants were, and who owns each kind:

| Kind | Example | Owner | Form now |
|---|---|---|---|
| a rule of a value | 32 characters, the pattern of a username | the value | `private static final` in `Username` |
| the same rule, needed by another class for the same reason | the length of the column for a username | the value still | the one public constant, `Username.MAX_CHARACTERS`; `INITIAL` of the two versions is a value of its type and is public too |
| a limit of a technology | 500 characters for a hash, three digits of a second | the mapped class | private in `JPAUser` and `JPANote` |
| the name of a table or a column | `created_at` | the mapped class | in the annotation, as in the Spring PetClinic |
| the name of an argument that is `null` | `id` | the check | `Objects.requireNonNull(id, "id")`, as the JDK writes it in `LocalDate` |
| the text of a hidden value | `Username[hidden]` | `toString` | in its place |
| the text of an exception | `Username %s is already taken` | the exception | in its place, or private if it is used twice |

Three measures stood against each other. That all constants of a function are read in one file was the reason for the files; but nobody reads the limit of a password together with the name of a column. That no text may stand in the code without a name was the second; but a name helps only where the value does not explain itself, and `CREATED_AT = "created_at"` says nothing that the text does not say. What is used once and stands where it is used has one reason to change and is found without a search: this is cohesion, and it decided.

Tried on a copy and then taken over: all 217 tests pass, 17 files and about 180 lines are gone, the lines with more than 120 characters fell from 39 to 33, and fifteen switched off warnings with them. `core/storage/jpa` and `core/storage/mongodb` hold only settings now. The question whether a class of constants needs a private constructor has gone with the classes.

The price: `created_at` and `MILLISECOND_PRECISION` are written in two mapped classes. They are equal by agreement and not by necessity, each table could change its own, and the schema, which Hibernate validates, and the tests would notice a difference.

### The functional paradigm

A part of the direction since 24 December 2026, when the author required that the core is declarative and documents itself, so that it can be moved to another language with ease, and the shell around it is imperative. The extent below is recommended. The paradigm answers a question that the other approaches do not answer directly: how a mistake is made impossible to express. Its place is the centre, the model, while the DBMS, HTTP and Spring stay outside, an arrangement known as a functional core with an imperative shell.

- To be taken: objects that do not change, so that a change of a note returns a new `Note`; types instead of texts; the outcome of an operation as a type that has to be answered, as `UserCreation` is; and the time and a random UUID given to the model from outside, as the services do now.
- Not to be taken: monads, an `Either` in place of every exception and libraries such as Vavr. They are foreign to the style of Spring and make the code harder for a beginner, for a small gain.
- Its collision with object-oriented programming, where the behaviour stands in the object, is settled by methods that stay in the object and return a new one. Its collision with JPA, whose entities change, is settled already: the mapped classes stay inside the adapter.

The rules of a username are declarative already, a list of what a username is. Signing up is not: `SpringCreateUserService.create` looks for the name, hashes, makes the identifier, asks the time and stores, so the rule has to be read out of the steps. The direction is a function of the core without side effects, which receives the identifier, the time, the username and the hash and returns the user, and an outcome described by a type, such as registered or username taken, which has to be answered. The shell obtains the arguments and stores the result. Whether a username is free at the moment of writing only the store knows, so the core describes both outcomes and the port reports which one happened, as `UserCreation` does now.

What the move to another language asks of `core`, recommended:

- a port takes and gives only texts, moments, numbers and sets of them, so that a small module can pass a call on to a program in any language;
- an expected refusal is a value and not an exception of Java; since 1 January 2027 only where the caller goes on;
- a port does not count on a common transaction with the core;
- Jakarta Validation leaves the core, because another language does not have it;
- a rule does not lean on a habit of Java: `length()` counts most emoji as two, while Python counts one, so a limit of length would differ, and since 25 December 2026 the rules count the code points of Unicode with `codePoints().count()`; the regular expressions with a lookahead do not work in the standard library of Go;
- examples of valid and invalid values stand in a plain file that a program in any language can read, so that a moved core proves that it behaves alike.

The other half of the requirement concerns the adapters: the core is poor in means, and an adapter is rich. Inside its boundary it uses everything that its technology offers, such as the check of the version by Hibernate or an index of MongoDB, and neither gives it up for the sake of likeness nor lets it out. A means that ties two functions together is given up all the same, as the `@ManyToOne` from a note to its user was: the boundary between the functions weighs more than the convenience of one technology. Recommended, so that both hold at once:

- a port is worded by the need of the application and not by the means of a technology: "find the notes that contain these words" lets Elasticsearch use its full-text index and PostgreSQL its own, while "run this query" would tie the core to one of them, and "return all the notes" would waste the power of both;
- what every implementation must guarantee is stated at the port and confirmed by common tests, as `UserStorageTests` and `NoteStorageTests` do for the storages; an adapter in another language passes the same tests through the module that connects it;
- a means that no other technology has stays inside its adapter as a gain in speed or simplicity; when the application itself needs it, the need becomes a part of the port, and every other adapter has to meet it in its own way.

A contract in a neutral language, such as Protocol Buffers, with generated ports was weighed as well and is left to `67-grpc`: it opens the adapters to every language at once, at the price of generated code and a core that is harder to read. A core in Kotlin Multiplatform would run on several platforms without being rewritten, but the project shows Java.

Recommended as the wording of the whole direction, because a list of names does not say what to do:

1. The dependencies point inwards, and the technologies can be replaced.
2. The model keeps its own rules, does not change, and cannot be created in a wrong state.
3. Everything else is as simple as possible.

### Models and fields as interfaces

The wish of the author of 24 December 2026: the core depends on frameworks as little as possible, and its models follow the principle of ports and adapters, so that a field, a rule or a whole model can change its implementation in one place or have another one chosen. Whether large systems do so was checked in their sources on the same day:

| System | What is an interface | Implementations | What its code shows |
|---|---|---|---|
| [Keycloak](https://github.com/keycloak/keycloak/blob/main/server-spi/src/main/java/org/keycloak/models/UserModel.java) | the model `UserModel` | a `UserAdapter` for JPA and another for the cache | the fields are plain types, such as `String getUsername()` |
| [Apache Syncope](https://github.com/apache/syncope/tree/master/core) | the entity `User` | `JPAUser`, `Neo4jUser` | the fields are plain types; the methods that set the password and keep its history are written the same in both classes |
| [Broadleaf Commerce](https://github.com/BroadleafCommerce/BroadleafCommerce) | the entity `Product` | `ProductImpl`, which a customer extends or replaces | the fields are plain types; the interface has setters |
| [Spring Session](https://github.com/spring-projects/spring-session/blob/main/spring-session-core/src/main/java/org/springframework/session/Session.java) | the model `Session` | `MapSession` and those of the stores | `String getId()`, `Instant getCreationTime()` |

So a model as an interface is used in production, mostly where others extend a product or where the storage gives the object itself. The value of one field as an interface exists in production as well, for identifiers. In [Apache James](https://github.com/apache/james-project/tree/master/mailbox/api/src/main/java/org/apache/james/mailbox/model), a mail server, `MailboxId` and `MessageId` are interfaces with a `Factory` that makes a new one or reads it from a text, and the stores have implementations of their own, such as `JPAId` over a `long` and `CassandraId`; [Eclipse Ditto](https://github.com/eclipse-ditto/ditto) has an interface `EntityId`. A value with rules stays a class even there: `Username` of James checks its rules in plain Java.

The samples of domain-driven design hide the representation in another way, with a class that holds an opaque text and a port that gives the next one:

| Sample | Identifier | Port |
|---|---|---|
| [dddsample-core](https://github.com/citerus/dddsample-core), the cargo example of the book of Eric Evans | `TrackingId` over a `String` | `CargoRepository.nextTrackingId()` |
| [IDDD_Samples](https://github.com/VaughnVernon/IDDD_Samples) of Vaughn Vernon | `ProductId` over a `String`, from `AbstractId` | `ProductRepository.nextIdentity()` |
| [library](https://github.com/ddd-by-examples/library) of ddd-by-examples | `PatronId` over a `UUID` | none looked at |

The JDK has an interface for a value too, `ChronoLocalDate`, whose [documentation](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/chrono/ChronoLocalDate.html) advises against it: "abstracting the calendar system is usually the wrong approach, resulting in logic errors and hard to find bugs", because nothing makes the implementations immutable and the code does not know which rules hold.

The author also states the measure of the core on 24 December 2026: it describes the domain and is not responsible for its implementation; nothing is solved in part, so what holds for one field holds for all; and a change of the framework, or a move of a part to another language, is to stay possible. Of each line of `core` it is therefore asked whether it is a fact of the domain or a way to carry it out.

For this application, recommended and not decided:

- An identifier holds a UUID, and the services give a new one, so that a library that makes identifiers stays outside `core`. An opaque text, as in the cargo example, was recommended first and withdrawn on 25 December 2026, as [record-keys.md](record-keys.md#another-generator-or-a-store-without-uuids) explains. The interface of James suits stores with keys of different kinds, while here every store keeps the same key.
- `User` and `Note` stay one class each. With an implementation for each store the rules would stand in each of them, as in Syncope, against the requirement that every store behaves alike.
- A field has a type of its own, which hides its representation. Done for every field on 25 December 2026.
- What makes a value can have another implementation chosen: the hashing of a password through a port of the project, the time and the identifiers, since 25 December 2026, through `InstantSource` of the JDK and `IdGenerator` of Spring, which the services take and the core does not know. The rules that check a value stand in the core, as a list in plain Java.
- Spring Security has left `core`: the hashing stands behind the port `PasswordHasher`, and the package `security` is a module, `user/security/spring`, an adapter like the storages. The implementations of the services, with `@Service`, stand in the modules `service/spring`, and Jakarta Validation has left as well. The steps are listed in the [README of 01](../../01-monolith/README.md#open-questions).

### Weighing the approach

The direction is chosen by the author: `core` describes the domain, and everything else carries it out. This section records how it was weighed on 24 December 2026. The judgements are those of the assistant and not a measurement.

**What it resembles.** The nearest relatives are the specifications of Java, such as JDBC and Jakarta Persistence, where a description has several implementations, and the common tests of the storages play the part of their compatibility tests. There is one difference in favour of `core`: a specification of interfaces states the behaviour mostly in words, while the rules here are code that no implementation repeats. To describe therefore means to hold the rules as well, and not only the names; a core of interfaces alone would say that a user exists and not what a user is. The measure is that `core` holds what stays true with any technology.

| Gained | Paid |
|---|---|
| a mistake cannot be written: an invalid username cannot be made, a password is not a hash | more code: a new field is a type, its rules, three storages and two schemas |
| a rule changes in one place for every interface and store | a conversion at every boundary, where a mistake is possible too |
| a technology can be replaced, as the three storages show | a longer way from a page to a table |
| the rules are read and tried without Spring and a DBMS | some work of the framework is done by hand |

The price is paid at once and with every field, while the gain comes later, when a rule changes, an interface is added or a technology is replaced. It suits an application that lives long, as this one does through its stages, and not a small one made for a single use.

**Where the criticism holds:**

- A port does not hide everything. Transactions, uniqueness and simultaneous changes differ between the stores, and the deletion of a user with their notes will not become equal through a port alone. This is the weakest place, and the approach is proved only when the change of a note from an outdated page and this deletion are described once and behave alike in every store.
- A second way to make an identifier or to tell the time may never be needed. The reason for those ports is a core without technology and not a present use.
- A core without `@Service` seemed to contradict the first priority of the project, auto-configuration. The contradiction disappears once the steps leave the core altogether: the implementations of the services move to a module of their own, where `@Service` is in its place. Done on 25 December 2026.
- The move to another language takes along the rules, the schemas, the REST API and the acceptance tests, but no code.
- The core can be polished without end while the application still cannot create a note on a page.

**How an experienced developer is likely to take it.** The structure is known and will be understood; the question will be what each part is for. Types that prevent a mistake, a domain without a store and common tests are likely to be approved; a text in place of a UUID inside `UserId`, a type for the version and interfaces of values are likely to be disputed. Each departure from the usual therefore needs an answer in one sentence, usual names and one scenario that can be followed from the form to the table. A check is to give `core` to a developer for ten minutes and to ask what the application does and by which rules.

**Whose thought it is.** The approach was reached from the requirements of the application, and others reached it before:

| Approach | What it shares with the one chosen here |
|---|---|
| domain-driven design, Eric Evans, 2003 | the model describes the domain in its own language; it is [particularly suited to complex domains](https://martinfowler.com/bliki/DomainDrivenDesign.html), in the words of Martin Fowler |
| [ports and adapters](https://alistair.cockburn.us/hexagonal-architecture/), Alistair Cockburn, 2005 | the application is developed "in isolation from its eventual run-time devices and databases" |
| [onion architecture](https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/), Jeffrey Palermo, 2008 | "all coupling is toward the center" |
| [clean architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), Robert C. Martin, 2012 | joins the earlier ones under one rule of dependencies |
| [functional core, imperative shell](https://www.destroyallsoftware.com/screencasts/catalog/functional-core-imperative-shell), Gary Bernhardt | a core of values, surrounded by a shell that acts |
| [Domain Modeling Made Functional](https://pragprog.com/titles/swdddf/domain-modeling-made-functional/), Scott Wlaschin, 2018 | the nearest: the business rules stand in the types, "making illegal states unrepresentable" |

No common name for the whole combination is known to the assistant; "ports and adapters with a functional core" says it to a developer at once. The steps of a scenario leave the core here. The approaches differ on this: Evans separates the model even from "application logic that is not business logic", while the hexagonal architecture of Hombergs keeps the use cases inside.

It is a choice among these approaches rather than the true form of all of them, because they do not want the same: object-oriented programming keeps the behaviour in the object, the functional paradigm often apart from the data. The strongest thing to say of it is that it takes what they agree on, that the important does not depend on the replaceable, and brings it to working code that can be opened and checked.

Mature books exist, although none is known to the assistant that joins the whole combination for Java and Spring. The books themselves are sold and were not read for this note; what their authors have published openly was, as the next section describes:

- Scott Wlaschin, "Domain Modeling Made Functional", with examples in F#, the nearest in thought and recommended first;
- Tom Hombergs, "Get Your Hands Dirty on Clean Architecture", ports and adapters with Java and Spring, whose code is [buckpal](https://github.com/thombergs/buckpal);
- Vaughn Vernon, "Implementing Domain-Driven Design", whose code is [IDDD_Samples](https://github.com/VaughnVernon/IDDD_Samples);
- Alistair Cockburn and Juan Manuel Garrido de Paz, "Hexagonal Architecture Explained", 2024.

The impression that the approach is exotic comes, in the judgement of the assistant, from the combination: each part is usual, and all of them together and without an exception are rare.

**Why it is not used everywhere,** in the judgement of the assistant:

- the price is seen at once and the gain later, while an annotation gives a table in a minute;
- many applications mostly show and store records and have few rules to describe;
- frameworks and their guides begin with an entity and a repository, and code is written like the code beside it;
- a store is seldom replaced, so that argument often stays on paper; here three stores make it real;
- the boundary has to be kept by a whole team, and one hurried change blurs it;
- the approach was often applied as a ritual, with layers and conversions but no rules inside;
- before records, sealed types and `switch` over types a value object in Java took a screen of code.

That the approach is natural answers what is right and not when it pays off; an answer to an employer needs both.

**Reflections of the assistant.**

- The requirements of the author turned out to be one thought seen from several sides. Reliability by the structure, value objects, ports, independence of a framework, a declarative core and the move to another language all follow from one question asked of each line: is it a fact of the domain or a way to carry it out?
- The approach is natural, since a need is named before the means also outside programming. What takes effort is to keep to it: writing `UUID` or an annotation of a framework into the core is easier every single day.
- The move to another language is worth more as a measure than as a plan. It may never happen, but whatever would hinder it, such as a hidden dependency, a rule leaning on a habit of Java or a refusal by an exception, is a weakness of the core today.
- "Radically declarative", the decision of the author of the same evening, is a sharper measure than the earlier ones, because it can be checked by looking: a list of steps in `core` is a mistake of place. It moved the services out of the core in one thought, where the earlier discussion had weighed annotations. A strict rule that is easy to check serves better here than a mild one that needs a judgement each time.
- What the core then holds are five kinds of statements: what there is, what holds, what can be done, how it can end and what is needed from outside. A file of `core` that fits none of them does not belong there. The present time was an example, because it carries out rather than describes; it has left `core`.
- The rules belong to the core and are composed of small parts, so that they are changed at will by changing a list. To connect them from outside would give more freedom and take away the description, and the description is the purpose.
- The scenario of signing up stands in two places afterwards, its meaning in the core and its steps in the shell. Whether this reads well is the open risk of the decision, and the first scenario moved will show it.
- The present code meets the measure in part. The rules of the values are declarative; `SpringCreateUserService` is still a list of steps, the identifiers know of a UUID, and the values check themselves through Jakarta Validation, the simplest form that was found and one that has to change again. The hardest step is therefore the last one: rules in plain Java that are as easy to read as `@Size` and `@Pattern`.

**Conclusion.** The approach is supported by the assistant, with one exception, the interfaces of values and models, which would move the rules out of the core. Recommended as the order of work: after Spring Security has left `core`, the creation of a note is brought to its page, so that the structure is tried by a working function, and the remaining steps follow with what it has shown.

### What the literature gives

Read on 24 December 2026, all of it open publications, since the books themselves are sold:

- on the domain: the [reference of domain-driven design](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf) by Eric Evans; "Effective Aggregate Design" by Vaughn Vernon, parts [I](https://www.dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_1.pdf), [II](https://www.dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf) and III; Vladimir Khorikov on the [purity and completeness of a model](https://enterprisecraftsmanship.com/posts/domain-model-purity-completeness/), with its two sequels; Martin Fowler on the [anemic model](https://martinfowler.com/bliki/AnemicDomainModel.html);
- on the structure: the articles of Cockburn, of Palermo in four parts and of Robert C. Martin, linked above; Herberto Graça, ["How I put it all together"](https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/); the [article](https://reflectoring.io/spring-hexagonal/) and a part of the code of Tom Hombergs; parts of the free book ["Architecture Patterns with Python"](https://www.cosmicpython.com/) by Harry Percival and Bob Gregory;
- on the functional core: Mark Seemann, the four texts from dependency injection to [dependency rejection](https://blog.ploeh.dk/2017/02/02/dependency-rejection/) and the later ones on [ports and adapters](https://blog.ploeh.dk/2016/03/18/functional-architecture-is-ports-and-adapters/), a [definition](https://blog.ploeh.dk/2018/11/19/functional-architecture-a-definition/), the [sandwich](https://blog.ploeh.dk/2020/03/02/impureim-sandwich/) and [Recawr](https://blog.ploeh.dk/2025/01/13/recawr-sandwich/); Ben Moseley and Peter Marks, ["Out of the Tar Pit"](https://curtclifton.net/papers/MoseleyMarks06a.pdf), 2006;
- on types: Scott Wlaschin, the series on [types](https://fsharpforfunandprofit.com/posts/designing-with-types-intro/) and on [dependencies](https://fsharpforfunandprofit.com/posts/dependencies/), results as values and [their limits](https://fsharpforfunandprofit.com/posts/against-railway-oriented-programming/), with a part of the [code of his book](https://github.com/swlaschin/DomainModelingMadeFunctional); Alexis King, ["Parse, don't validate"](https://lexi-lambda.github.io/blog/2019/11/05/parse-don-t-validate/) and ["Names are not type safety"](https://lexi-lambda.github.io/blog/2020/11/01/names-are-not-type-safety/); Brian Goetz on [data-oriented programming in Java](https://www.infoq.com/articles/data-oriented-programming-java/) and Nicolai Parlog on its [version 1.1](https://inside.java/2024/05/23/dop-v1-1-introduction/);
- on commands, queries and events: Martin Fowler on [CQS](https://martinfowler.com/bliki/CommandQuerySeparation.html) and [CQRS](https://martinfowler.com/bliki/CQRS.html), Mark Seemann on [CQS and new identifiers](https://blog.ploeh.dk/2014/08/11/cqs-versus-server-generated-ids/); in part Udi Dahan, ["Clarified CQRS"](https://udidahan.com/2009/12/09/clarified-cqrs/), Jérémie Chassaing on the [decider](https://thinkbeforecoding.com/post/2021/12/17/functional-event-sourcing-decider) and Microsoft on [event sourcing](https://learn.microsoft.com/en-us/azure/architecture/patterns/event-sourcing); the blog event-driven.io on [uniqueness](https://event-driven.io/en/uniqueness-in-event-sourcing/) in it;
- on interfaces and calls: Sam Newman, ["Backends For Frontends"](https://samnewman.io/patterns/architectural/bff/); GraphQL on [authorization](https://graphql.org/learn/authorization/); gRPC on [errors](https://grpc.io/docs/guides/error/); Stripe on [repeated requests](https://stripe.com/blog/idempotency); Chris Richardson on the [transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html); a part of the reference of Spring Security on [WebSocket](https://docs.spring.io/spring-security/reference/servlet/integrations/websocket.html);
- on an interface in code: the introduction to the [architecture of Elm](https://guide.elm-lang.org/architecture/) and a part of the page of React on [pure components](https://react.dev/learn/keeping-components-pure);
- the readers: the comments under the texts of Seemann, Palermo and Graça, and discussions on Hacker News, in full or for the greater part, of the functional core in [2018](https://news.ycombinator.com/item?id=18043058), [2023](https://news.ycombinator.com/item?id=34860164) and [2025](https://news.ycombinator.com/item?id=45701901), of ["Out of the Tar Pit"](https://news.ycombinator.com/item?id=34954126), of the [hexagonal](https://news.ycombinator.com/item?id=30999322) and the [clean](https://news.ycombinator.com/item?id=14218490) architecture and of [names and types](https://news.ycombinator.com/item?id=24963821), and in part of ["Parse, don't validate"](https://news.ycombinator.com/item?id=21476261). The comments under the texts of Wlaschin and Khorikov are loaded by a script and were not available.

**The nearest text is "Out of the Tar Pit".** It calls "the very essence of declarative programming" that "you need only specify what you require, not how it must be achieved", which is the thought of the author of this project. It finds the causes of complexity in state, in the order of steps and in the amount of code, and divides a system into what the problem itself requires and what only the computer needs; the first never refers to the second. It also says that being able to reason about a system prevents mistakes, while tests only find them, which agrees with the requirement of reliability by the structure. Its limits are named by the authors and the readers: their own system was not proved in practice, and deciding what is essential remains a judgement.

**The direction has a name in the reference of Evans.** "Declarative Design" is there a program written "as a kind of executable specification". "Pluggable Component Framework" is an abstract core of interfaces that "allows diverse implementations of those interfaces to be freely substituted", and a service is "a standalone interface" with a contract. Evans adds two warnings: such a framework usually comes only after several applications in the same domain, and an ill-fitting structure is worse than none.

What is worth taking, recommended and not decided:

| Finding | Source | Consequence here | Step of the scheme |
|---|---|---|---|
| a pure function receives data and not a port: what is read is passed in, a decision comes out, and the shell acts on it | Seemann, Wlaschin, Khorikov | the function of signing up receives the identifier, the time and the hash as values and knows no port | 5 |
| a pure function never calls an impure one, so whether the core is functional can be checked and not only felt | Seemann | no function of `core` calls a port, the clock or a random generator; Java does not enforce it, while the boundary of the module does it in part, because a library that is not among the dependencies cannot be called | 5 |
| a scenario reads, calculates and writes, and the answer of the writing is translated at the end | Seemann | the module of steps has this one form for every scenario of a user and of a note | 5 |
| only what is impure or has several implementations needs an abstraction; a single pure function is called directly | Wlaschin | ports for the hash, the identifier and the time; none for the rules, which are pure | 1, 2, 3, 6 |
| an expected refusal is a value, a mistake of a programmer or a failure of a DBMS stays an exception | Wlaschin | not followed for a taken username since 1 January 2027: `UsernameTakenException` is easier to read than a type with two forms | 5 |
| an outcome is a `sealed` interface with records, and a `switch` over it does not compile while a case is missing | Goetz, Parlog | the outcome of signing up carries the user or the taken username, which the enum `UserCreation` cannot; the `switch` gives way to a pattern with the same check by the compiler, if the option recommended in [Patterns in place of `switch` and private methods](#patterns-in-place-of-switch-and-private-methods) is chosen | 5 |
| the type of an argument is made stricter rather than the check repeated | King, Wlaschin | `ReadUserStorage` takes a `NormalizedUsername`, whose constructor makes the lowercase form, so a name that was not normalized cannot be passed | done on 25 December 2026 |
| a type that only wraps a value is a name; it protects when its constructor is the only way in and checks, or when it keeps two values from being mixed up | King | `Username`, `UserId` and `NoteId` pass this test. The types of the two dates pass it as well, because they keep the creation and the last change from being mixed up in a constructor; the version is a name, wanted so that the model speaks one language | done on 25 December 2026 |
| a check that returns nothing can be left out unnoticed | King | a record can forget to call `ValueValidator.validate`; the new form of the rules should make the value impossible without the check, if a simple way is found | 6 |
| the mechanism of the check is written once, and each value passes its limits to it | code of Wlaschin | confirms the list of rules; his check stops at the first broken rule, while the form here shows all of them | 6 |
| ports follow a purpose and not a technology, and are few, two to four in his examples | Cockburn | one port for new identifiers of users and notes instead of two | 2 |
| a change concerns one aggregate in one transaction; what spans two is asked: whose job is the consistency? | Vernon | the deletion of a user with their notes, below | none, a later function |

**A core cannot be pure, complete and fast at once.** Khorikov shows it with the case of this project, a name that is already taken. The rule needs all the users: a core that asks a storage is no longer pure, a core that receives every user is slow, and a check outside leaves the core incomplete. He advises purity, and so does the assistant. What remains whole here is the description: `core` states that a username is unique, declares "taken" as an outcome and requires of the port that a second one is refused, while the DBMS carries it out. The same holds for every rule about several records, such as one user and all of their notes, and the filtering and sorting of notes, which the contract of the port names and the DBMS performs.

**What the readers object,** and what answers it here:

| Objection | Answer |
|---|---|
| the logic leaks to the boundary, and a second application has to repeat the steps (John Dailey to Seemann) | the reason for one module of steps, common to the pages and the REST API; the steps never stand in a controller |
| the result can be harder to follow than the code before it (Christer van der Meeren to Seemann, about his own example) | holds. A scenario is not forced into the form; signing up is written both ways on a copy and read by the author |
| the examples are too small to prove anything, and large programs are mostly shell | holds for signing up today, which has hardly a decision to make; the first real test is the access to a note |
| databases are never exchanged, and when they are, the application is rewritten all the same | does not hold for a set of stores known from the first day, as here; it does hold for the belief that any other store could be added without a change of the port |
| the approach multiplies the code and becomes a ritual, and an interface with one implementation only hides it | a port only where something is impure or has several implementations, and no layer without a content of its own |
| types for values bring most of the gain even when used simply (against King) | both sides agree about a constructor that checks, and a record of Java cannot be created past its constructor |

**A tension that remains.** Fowler calls a model without behaviour anemic, because all of its logic lies in services; Parlog advises to keep operations out of the data. The two meet if the rule of a value stays with the value, a decision about several values is a pure function of `core`, and only the order of the steps leaves. A core left with records alone would be the anemic model that Fowler describes.

The single responsibility does not decide between the two. Robert C. Martin words it in [his article](https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html) as gathering what changes for the same reasons and separating what changes for different ones; it speaks of reasons and not of data and behaviour. A value and its rules change for one reason, so they stand together in `Username`; saving, hashing and showing a user change for other reasons, so they stand apart from `User`. [Data-oriented programming](https://www.infoq.com/articles/data-oriented-programming-java/), as Brian Goetz describes it for Java, models data as immutable data and keeps the business logic apart, which is the way of the records and the services of `core`.

**The author's ideal of 25 December 2026** is functional: every method is static and only turns data into other data, with side effects where they are needed. Two halves of it are to be told apart. A decision is a pure function, static or a method of a value, and is called directly; this is the planned way of `core`. A side effect in a static method, such as saving a note, is procedural and not functional: the caller is tied to one storage, so that JPA, JDBC and MongoDB could no longer be exchanged. An effect therefore stays behind an interface with one method, which is a function that can be replaced, and Spring supplies it. The place where the two are still mixed is `SpringUpdateNoteService`, which reads, compares the versions and the texts, and writes. Recommended, not decided: the comparison becomes a pure function of `core`, as in the fifth step.

**The deletion of a user with their notes**, the greatest risk of the approach, looks smaller after Vernon. A user and a note are two aggregates, and he accepts consistency that comes after a delay as well as several aggregates in one transaction for a good reason. A possible contract for every store, derived here and not taken from him: the notes are deleted first and the user last, and the operation may be repeated. An interruption then leaves a user with fewer notes, who can delete the account again, and never notes without a user. A note created during the deletion remains to be considered, and so does whether a partly finished deletion is acceptable at all.

What is not taken:

- instructions as data with an interpreter, the most declarative form of all: Wlaschin needed about 100 additional lines for five instructions and calls it too much effort for most situations;
- a general type for every result: Wlaschin himself warns against its use everywhere;
- `LocalDateTime.now()` inside the domain and `@Component` and `@Transactional` in the core, as in the code of Hombergs. The former `ValueValidator` was built as his `Validation` is.

**Reflections of the assistant.** The reading confirms the direction and changes details of the steps, not their order.

- The thought is old and has been reached from several sides: from complexity by Moseley and Marks, from the domain by Evans, from replaceable devices by Cockburn, from pure functions by Seemann. That they meet is a stronger argument than any one of them.
- Seemann uses the move to a stricter language, Haskell, as a test of whether code is functional enough, which is the same measure as the move to another language here.
- The comments were worth as much as the articles. The authors show why the approach is right, the readers where it hurts: the steps that nobody owns, the ritual, examples without real rules. None of them disputes the separation itself; they dispute the amount of code around it. The danger for this project is therefore not a wrong direction but too much of it at once.
- "Declarative" cannot mean that the core carries out every rule. It can state every rule, and uniqueness shows the difference: stated in the core, kept by the DBMS. This is the most precise wording of the direction found so far.
- Hombergs, Evans and Palermo name the price: for an application that only stores data such an architecture is too much. Signing up and the content of a note have few rules, so the approach will earn its price with sharing, roles and links.

**Conclusion.** The first step stays as recommended: hashing is impure, since every call gives another hash, and has to be a port. For the third step a reason is named for each type; for the fifth, the form "read, calculate, write" and an outcome that carries its data are tried on signing up, with the options of [Patterns in place of `switch` and private methods](#patterns-in-place-of-switch-and-private-methods).

### All the approaches in one picture

The author asked on 25 December 2026 what else can be said of anti-patterns, smells, patterns, object-oriented programming, SOLID, DRY, KISS, GRASP, the declarative and the functional way, clean, onion, layered and hexagonal architecture with its ports and adapters, and how it applies here. An observation of the assistant; what is recommended is named so, and no code was changed.

**The words are of different kinds**, so most of them do not compete:

| Kind | What it gives | Examples |
|---|---|---|
| paradigm | the material of which a program is made | object-oriented, functional, declarative |
| principle | a reason to prefer one division to another | SOLID, GRASP, DRY, KISS |
| pattern | a known solution of a known problem | strategy, visitor, port and adapter |
| architecture | the same principles between modules | layered, onion, clean, hexagonal |
| smell | a sign that a principle may be broken | [code-smells.md](code-smells.md) |
| anti-pattern | what "looks superficially like a solution but isn't one", in the words of Andrew Koenig, [quoted by Fowler](https://martinfowler.com/bliki/AntiPattern.html) | the anaemic model |

**One question stands behind them:** what is likely to change, and who has to know of it? David Parnas asked it in [1972](https://wstomv.win.tue.nl/edu/2ip30/references/criteria_for_modularization.pdf): a module hides a design decision that is difficult or likely to change. Craig Larman, the author of GRASP, [shows](https://martinfowler.com/ieeeSoftware/protectedVariation.pdf) that this hiding of information, the open-closed principle and his Protected Variations are one principle. The ports, the types of the values and the direction of the dependencies here are three answers to it.

**GRASP** says which class gets a task. It was not weighed before; the nine names are taken from [Wikipedia](https://en.wikipedia.org/wiki/GRASP_(object-oriented_design)), because the book is sold:

| Principle | Here |
|---|---|
| Information Expert: who has the data does the work | `Username` checks and normalizes itself; **not met** by the right to a note, below |
| Creator: who has the data creates the object | the services create `Note` and `User` |
| Controller: the first object behind the interface that takes a request | `CreateNoteService` and the other actions, and not `NoteController`, which belongs to the interface; the word means two things |
| Low Coupling, High Cohesion | measured by the lists of imports |
| Polymorphism | the three storages |
| Pure Fabrication: a class that the domain does not know | the services and the storages |
| Indirection | the interfaces of `user/storage` and `note/storage` |
| Protected Variations | `user/storage`, `note/storage`, `user/security`, `InstantSource`, `IdGenerator` |

**What the comparison has shown in the code:**

1. **The only rule of access stands outside `core`.** That a note is read and changed by its creator alone is the line `note.creatorId().equals(creatorId)` in `SpringReadNoteService`, a class of Spring. Information Expert, the anaemic model of Fowler and the measure of the core all object: the rule is a fact of the domain, and another implementation of the service could forget it. Recommended: a method of `Note` that answers whether somebody may read it, made together with the type `RequesterId`, and before 08, which changes this rule.
2. **Equal lines are not always a repetition.** The same comparison stands in `SpringCreateNoteService`, where it asks whether this user has sent this form before. In 08 the first one changes and the second does not, so the two are not to be joined. The authors of DRY call such a case ["a coincidence, not a duplication"](https://media.pragprog.com/titles/tpp20/dry.pdf); what may stand only once is knowledge.
3. **What two parts have to agree on** is a measure that was missing. [Connascence](https://connascence.io/) weighs an agreement by its strength, by the number of its parties and by the distance between them. The compiler guards names and types; dangerous is what is agreed on far away and unseen:

    | Agreement | Between | Who notices a breach |
    |---|---|---|
    | the names of the columns | the schemas and the mapped classes | Hibernate at the start, `ddl-auto=validate`; for JDBC the tests |
    | the name of the profile `database-mysql` | `core/storage/jdbc` and `core/database/mysql` | the tests of JDBC with MySQL; a remedy is recommended in [one-application-several-stores.md](one-application-several-stores.md) |
    | the name of a rule, such as `password.too-short`, and the key of its text | `core-model/user` and the messages of `core/web/thymeleaf` | nobody: with the key renamed on a copy in both languages the 38 tests of `core/web/thymeleaf` pass, and `PageTests` only counts the errors of a refused form; the user would see the key in place of the text |

    Recommended as an eighth question to [a division](#a-core-that-is-read-without-knowing-a-technology): what do the two parts have to agree on, and who notices when one of them changes?
4. **Objects or functions** is decided by what will be added. Philip Wadler named it the [expression problem](https://homepages.inf.ed.ac.uk/wadler/papers/expression/expression.txt): objects make a new kind easy and a new operation hard, functions over a closed set of kinds the reverse. New storages are new kinds, so a port is right for them. The outcomes of an action are few, while the interfaces that answer them grow, so a closed set is right there: a visitor and a `sealed` type with a `switch` both give it, and with both nothing compiles while an answer is missing. They differ in what a reader has to know, and not in what they guarantee; the visitor follows the rule of the author against `switch` and costs one more notion.
5. **Seven of the fourteen interfaces of `core` have three implementations**, those of the storage, and seven have one, the six actions and `PasswordHasher`. Larman separates a variation that exists from one that is only expected, and warns that protection against the second can cost more than a later change. The seven with one implementation are kept as a description of the application, by the decision recorded above, and not as a protection.

**The strongest objections**, which an employer may raise:

| Objection | How far it holds here |
|---|---|
| too many small parts: John Ousterhout, in his [discussion with Robert C. Martin](https://github.com/johnousterhout/aposd-vs-clean-code), read in part, calls a part shallow if its interface is hardly simpler than its content | holds for `ReadNotesService`, which only passes a call on, and is a danger for `core` with its 8 lines for a file; both agree that one can divide too far |
| [YAGNI](https://martinfowler.com/bliki/Yagni.html): nothing is built for an expected need | Fowler excepts the "effort to make the software easier to modify", which covers the boundaries; but he also calls an abstraction that makes the present code harder to understand "presumed guilty" |
| [vertical slices](https://www.jimmybogard.com/vertical-slice-architecture/): Jimmy Bogard gave up the onion, because a function touches every layer | holds, a function of a note touched up to seven modules; the three storages need the boundary, and the modules for each function keep the slice visible |
| simple is not easy: Rich Hickey, ["Simple Made Easy"](https://github.com/matthiasn/talk-transcripts/blob/master/Hickey_Rich/SimpleMadeEasy.md), read in part, calls simple what is not intertwined, which can be checked, and easy what is familiar, which depends on the reader | explains the open risk of the project: the parts are simple, and whether the whole is easy for a beginner only a reader can show |
| a private method, a private constructor and a `switch` are called anti-patterns here | none of the sources read for this section says so: Martin even divides a class into private methods in that discussion. The rule is a choice of the author, and is to be named so |

**Opinion of the assistant.** Object-oriented and functional programming do not exclude each other: Martin calls them [orthogonal](https://blog.cleancoder.com/uncle-bob/2018/04/13/FPvsOO.html), the first giving calls that do not depend on what is called, the second functions that always give the same answer, and the project uses the first at its boundaries and the second in its centre. The strongest part of the project is what the compiler guards, the types and the direction of the dependencies; the weakest is the number of parts and of documents beside few functions. A further principle would add little now. The rules of access in 08 will be the first real load for all of them, so the best trial of the architecture is the next function, and not the next principle.

### Every approach in its extreme form, the tests included

The author asked on 1 January 2027 which approaches, principles and patterns can still be applied, the tests included, and named the measure: the project is an experiment with their most radical interpretations. Most of the known approaches are in the code already. This section takes each of them to its end and names what is still missing. These are observations and recommendations of the assistant; nothing is decided and no code was changed.

**The whole list.** Each approach is given in its most extreme form, so that it can be seen how far the code is from it.

| Approach, principle or pattern | What it means at its extreme | In 01 |
|---|---|---|
| ports and adapters | the whole application runs without a page and without a DBMS | in part: the services of the notes are tested without a server since step 2, the application needs one |
| functional core, imperative shell | every rule is a function of `domain`; a service only reads, asks and stores | in part; step 3 |
| readiness for microservices | the notes are built, tested and started with the directory `user` deleted | in part: the frame of the site names the pages of both functions; the tests of the notes know no user since step 1 |
| events between functions | a function never calls another one and only hears what has happened there | yes: `UserDeletionStarted` is the only link |
| command-query separation | an action that changes something returns nothing | no; 07 |
| separate models of reading and writing, event sourcing | a note is not stored at all, only the events from which it follows | no; 73 and 74 |
| wrong states cannot be written | whatever is forbidden does not compile, the rights included | the values yes, the right to a note no; step 3 |
| SOLID | an interface has one method, and a class one reason to change | the interfaces yes; the services also repeat an action after a conflict, which is a second task |
| DRY | every piece of knowledge stands in one place, in the tests as well | no: what a refused record means is written in each of the three storages, and one behaviour in four tests; step 4 |
| object calisthenics, nine rules of Jeff Bay, read in the [summary of William Durand](https://williamdurand.fr/2013/06/03/object-calisthenics/) | no `else`, no bare text or number, a type for every list, two fields in a class, no getters | the first two in the model; the services return `List<Note>`, and nine services and controllers have three to five fields. A `record` always offers its fields, so the rule against getters cannot be met together with records |
| value object, aggregate, adapter | every field has a type of its own | yes |
| decorator, a class that wraps another one with the same interface and adds one thing | the repetition after a conflict leaves the services and stands in a wrapper | no: four services call themselves again |
| strategy, a part of an algorithm given from outside | the three storages share the decision about a refused record and give only their own call | no |
| specification, a rule as an object with a name | who may do what with a note is an object that can be combined with others | no; useful at the latest with the roles of 08 |
| one contract for every implementation | the same tests for each storage | yes: `NoteStorageTests`, `UserStorageTests` |
| one scenario for every interface | the same tests for the services, the pages and the API | no; step 4 |
| comparison with a model | random actions are carried out on a real storage and on one in memory, and every answer has to be equal | no; tried on a copy, below |
| mutation testing | a spoiled line that no test notices breaks the build | no; step 5 |
| rules of the architecture as tests | the rules hold for the tests too, and each has an example that breaks it | the rules yes, the two additions no |

Five steps lead from here to the extreme form. Each is described in the same way: the idea, what the code does now, and what would change.

**1. The tests of the notes do not need the users.** The foundation says that `user` and `note` do not know each other. In the tests they do: before each test of a storage of notes, `TestNoteCreators` signs up a real user through `CreateUserService`, only to get an identifier for the creator of the note. The database demanded this while the table of the notes had a foreign key to the users. The key was removed on 1 January 2027, and the sign-up was left behind. A random identifier is enough. ArchUnit did not report it, because `ApplicationCode` excludes the tests and their fixtures from the check; the rule that notes do not know users could hold for them as well. Done on the same day, and without a rule of ArchUnit: the test fixtures of `note/service/spring` no longer declare the modules of the users, so a class of a user does not compile there. The text above describes the state before.

**2. A storage in memory.** In the article that introduced ports and adapters [Cockburn](https://alistair.cockburn.us/hexagonal-architecture/) wants an application to work "without either a UI or a database", and calls a database "that sits in memory" the most important of the further adapters. 01 has three storages, and each needs a server in Docker. To test a service without a server, `SpringUpdateNoteServiceTests` uses Mockito: the test itself says what the storage will answer, so a wrong assumption about a storage stays unnoticed. A storage in memory is a small class that keeps the notes in a `Map` and implements the same interfaces as the other three. It has to pass the same `NoteStorageTests`, so it is known to behave as they do. At the extreme it is a fourth storage with a starting point of its own, so that the application starts with one command and without Docker. This departs from the rule that the application always runs against a real DBMS, so the author has to decide it; it would also answer the open question about H2, whose main advantage is the same. Done on the same day as far as no rule stands against it: `InMemoryNoteStorage` stands in the tests of `note/service/spring`, passes the 15 tests, and `SpringUpdateNoteServiceTests` uses it in place of Mockito. Of four mistakes planted on a copy the three in the service were found; the missing `synchronized` in the storage itself was not. The starting point without a DBMS and the comparison with random actions remain open.

**3. The rules of a note stand in `Note`.** At the extreme no service holds a rule at all. Two rules of a note stand in services of Spring today, and whoever writes another implementation of a service has to know and repeat them:

| Rule | Where it stands now | What would change |
|---|---|---|
| an edit of an older version does not replace the newer text but becomes a note of its own, unless the text is the same | two of the four `if` in `SpringUpdateNoteService`; the other two ask whether the note exists and whether the storage accepted the change, and are no rules of a note | `Note` decides what becomes of the edit, and the service only reads the note, asks it and stores the result. This division is known as a functional core with an imperative shell |
| only its creator may read, change or delete a note | one line in `SpringReadNoteService`. `UpdateNoteStorage` accepts any note, so a new service that forgets to check compiles and lets a stranger change it | the check returns an object of a type of its own, and the storage accepts only this type. Without the check there is no such object, so a service that forgets it does not compile |

The second row was recommended on 26 December 2026 already, in [A core that is read without knowing a technology](#a-core-that-is-read-without-knowing-a-technology).

**4. A behaviour is described once and tried through every interface.** The rule about the edit of an older version is tested four times, each time in other words: in `SpringUpdateNoteServiceTests`, `NoteStorageTests`, `APITests` and `PageTests`. If one of them is changed and the others are not, nobody notices that the interfaces are no longer held to the same behaviour. Dave Farley [divides such tests](https://continuous-delivery.co.uk/downloads/ATDD%20Guide%2026-03-21.pdf) into a scenario and a driver:

- the scenario says what the user does, in the words of the application: "Bob opens a note twice, saves the first text, then the second; now there are two notes";
- a driver knows how this is done in one interface: the one of the pages fills in a form and presses a button, the one of the API sends `PUT`, the one of the services calls a method.

The scenario is then written once and run with each driver. What only one interface has stays in tests of its own, such as the text kept in a refused form or the fields of JSON. This departs from the rule that the tests of the web are written as in the Spring PetClinic, so the author has to decide it.

**5. A check of the tests themselves.** Mutation testing spoils the code on purpose, for example by turning a condition round, and runs the tests. If they still pass, they do not guard this place. The usual tool for Java is PIT. At the extreme every unnoticed place breaks the build.

**What was tried on a copy on 1 January 2027.** The third and the fourth were not tried.

| Trial | Result |
|---|---|
| 1, the tests of the notes with a random creator and without a dependency on the users | all 15 tests of `NoteStorageTests` pass in all five combinations of a technology and a DBMS |
| 2, a storage in memory of about 50 lines | passes the same 15 tests, two changes at the same moment included, in one second and without Docker |
| 5, PIT 1.31.1 with its plugin for JUnit 5 1.2.3 and the Gradle plugin 1.19.0 | works with JUnit 6 and took 12 seconds for `note/service/spring`. Of 25 spoiled places the tests noticed 16; 7 were not reached by any test that took part, and 2 were reached and not noticed: `SpringUpdateNoteService` and `SpringDeleteNoteService` could return nothing in place of the note. Only two classes of tests took part, the one in memory and `SpringUpdateNoteServiceTests`, so this shows that the tool works and says nothing about the tests as a whole |
| comparison with a model: 40 sequences of 25 random actions with notes, each carried out on the real storage and on the one in memory | found a difference between the storages, below; apart from it all five combinations answer alike. A mistake planted in the storage with JDBC, a deletion that does nothing, was found in the third sequence |

**The difference that was found.** A note is saved with the same text and the same date as the stored one. JDBC and MongoDB raise its version, while Hibernate sees no change, writes nothing and keeps the version. None of the 15 common tests shows this. That the libraries differ here was known, and [Versions and timestamps](versions-and-timestamps.md) and [One application, several stores](one-application-several-stores.md) say that the service therefore does not save a text that has not changed. The code does not do so: `SpringUpdateNoteService` compares the texts only when the version is outdated. Otherwise it saves the same text with a new date, which every storage counts as a change, so a user meets the difference only if both saves fall into the same millisecond or the clock goes back. Saving without a change nevertheless moves the date of the last change, against what is written. Recommended: an unchanged text is no change, as a rule of `Note`, so it belongs to the third step; it can also be corrected before, by one condition in the service.

**The recommended order** is the order above. The first is a correction, because the foundation is broken there, and the others are experiments. The second opens them, because the run without a DBMS and the comparison with a model both need the storage in memory. The third gives the most, because a forgotten check of the right to a note becomes an error of the compiler. Before each experiment it is written down what is expected of it, and afterwards what it has cost. Two risks are seen only in code: whether a beginner still understands the way of an edit after the third, and whether the common scenarios of the fourth hide too much of what happens on a page.

**Also considered:**

- [jqwik](https://github.com/jqwik-team/jqwik), a library that tests a rule with many generated values. Not recommended: it is in "pure maintenance mode", and since 1.10 it has an "Anti-AI Usage Clause", while the assistant writes a part of this project. The parameterized tests of JUnit stay.
- The modules of the Java platform, `module-info.java`. Not tried; the modules of Gradle already keep a wrong dependency from compiling.

### What the core gives to later technologies

Weighed on 24 December 2026 by the assistant against the technologies of the plan; recommendations, not tried in code. The common gain is one: a new interface translates the same operations and the same outcomes and brings no rules of its own. With an outcome that the compiler requires to be answered, whether by a method for each case or by a `switch` without a `default` branch, a new outcome stops the compilation of every interface that does not answer it yet, so no interface forgets it.

| Technology | What the core gives | What it does not give, and what has to be watched |
|---|---|---|
| REST, 01 | an outcome becomes a status and a `ProblemDetail`; the broken rules become a list of errors; the version of a note can become an `ETag`, with which `If-Match` prevents a [lost update](https://www.rfc-editor.org/rfc/rfc9110.html#name-if-match) | the shape of the answers, the addresses and the pages of a list |
| Server-Sent Events and WebSocket, 17 and 18 | an outcome says what has happened and can be announced after the change is stored; the right to read is a function, asked at the subscription and again before each message, because access may be withdrawn meanwhile | connections and who has a note open: a state of the moment, which belongs to the adapter |
| separated commands and queries, 07 | the core already says what is a decision and what is a reading: a command goes through the rules and has an outcome, a query changes nothing | a rule for what a command returns, described below |
| an interface in code, such as Compose HTML, Vaadin or React in 47 | a screen is a function of data, and the core gives it data that do not change and outcomes that each have to be drawn; Kotlin and Java on the server use the types of the core directly, React only through the API | the state of the screen, the arrangement and the texts; described below |
| messages, 53 and 54 | the same facts, sent outside in a form of their own | a message may arrive twice or late, and the change and its message are stored together or not at all, the task of the event publication registry of 10 |
| GraphQL, 66 | an outcome becomes a union of types; the rules of access hold for every field | many small reads: Spring for GraphQL loads in batches with [`@BatchMapping`](https://docs.spring.io/spring-graphql/reference/controllers.html), so a port needs a reading of several records at once |
| gRPC and calls between services, 57 to 67 | the generated classes stay in the adapter; an outcome becomes a variant of the answer | a call may be repeated after a lost answer: creating a note twice makes two notes, unless the client sends an identifier of the request |
| separate models of reading and writing, 73 | the rules guard the writing side alone, so a model for reading may be plain data in any form and store | a model for reading lags behind: the user may not see a change just made, and the right to read has to be applied there too |
| a gateway, 45, 46 and 65 | nothing directly, and that is the point: it knows addresses, tokens and limits, and no rule of a note | the right to a note is never checked in the gateway alone, because a call between services does not pass it |
| a backend for one frontend (BFF) | a second client gets data fitted to it, while the rules stay in one place | described below; not a stage of the plan |
| event sourcing, 74 | the nearest relative of the direction, described below | the storage port, old formats of events, the deletion of personal data |
| collaborative and offline editing, 48 and 49 | the right to edit and the limits of the content | the merging itself, which the library does; the content is then no longer one text that is replaced |
| Spring WebFlux, 76 | the values, the rules and the pure functions stay as they are | the services and the ports, whose blocking signatures are written anew |

**A backend for one frontend.** Newman describes a part of the server that belongs to one user interface, gathers what its screens need from several services and is tightly coupled to it on purpose. He recommends it once a mobile client or a third party needs something of its own, and doubts it for an application with a web interface alone, unless much has to be gathered. Here the pages with Thymeleaf already play this part inside the monolith, and [model-driven-ui.md](model-driven-ui.md) keeps a model of its own for every client. A separate process has a reason at the earliest with React in 47 and the mobile client in 51, where GraphQL in 66 is the alternative for the same need. A BFF decides what is shown and in which shape, never what is allowed. Whether it gets a stage is open.

**Access in every interface.** The documentation of GraphQL gives the same advice as the author of this project: the rule of access belongs to the business logic, because otherwise it is repeated at each entry and "users could see different data depending on which API they use". It also advises passing the user and not a token. For WebSocket, Spring Security checks the messages that come in and the subscription, and not those that go out, so the second check before sending, named in the table, is work of this application.

**An interface in code.** It rests on the same thought as the core: what is to be seen is described, and the tool carries it out. React assumes that every component is a pure function, and Elm divides a program into a state, a view of it and a function that gives the next state, the same shape as the two functions of event sourcing below. The two still stay apart. The core does not describe screens, because a screen changes for other reasons than a rule and every client has its own. What differs between the tools is the distance to the core: a page of Compose HTML is called by a controller and replaces only the template; a view of Vaadin calls the services directly, without a controller, which is safe only while the rules of access stand in the services and the core; React knows nothing but the API, so a check in the browser is a convenience and never a protection. The core therefore keeps the choice open and does not make it: the choice stays an open question of [ADR 0001](../adr/0001-evolution-in-stages.md), and the tools are compared in [model-driven-ui.md](model-driven-ui.md).

**Commands and queries.** In the strict form of Bertrand Meyer a command returns nothing. Fowler follows the rule where he can and breaks it for a good reason, and Seemann adds that it does not concern the answers of a REST API. Two values are usually wanted from a command:

- the identifier of the new record, which needs no exception here: a UUID is made before the record is stored, so whoever makes it knows it already, which is the solution of Seemann;
- a refusal, such as a taken username, which is known only at the moment of writing. Asking for it afterwards would be a second reading with an answer that may have changed. Recommended for 07: a command returns its outcome and nothing else, and the data of a page are read by a query.

The three steps of the plan follow from one another without needing one another: 07 separates the methods, 73 the models, 74 changes what is stored. For the later two the sources themselves advise caution: Fowler writes that "for most systems CQRS adds risky complexity" and that it belongs to a part of a system, and Microsoft that for most systems "traditional data management is sufficient". Both stages therefore show a technique on the notes alone and say so, unless a measurement gives a better reason.

**Two kinds of refusal.** Dahan separates what is wrong with a command by itself from what is refused because of the state at that moment. The first are the rules of `Username`, checked without a store and shown at the field; the second is a taken username or an outdated version of a note, known only when writing. This is the border between an exception of a value and an outcome of an operation, and it is the same for every interface.

**Event sourcing.** Jérémie Chassaing [describes it](https://thinkbeforecoding.com/post/2021/12/17/functional-event-sourcing-decider) with two pure functions: one takes a command and the state and decides what has happened, the other takes the state and what has happened and gives the new state. The first is the function planned for the fifth step, if its outcome names a fact, such as "the note was changed", rather than only a success. Then 74 adds the second function and another storage, while the decisions stay. The limits are plain: a port that stores the state of a note is not a port that adds events, so it changes or gets a second one; the uniqueness of a username still belongs to a store with a unique key, because asking whether a name is free guarantees nothing; and a history that is never changed collides with the deletion of an account. The plan applies it to notes only, which avoids the last two for the username but not for the author and the content of a note.

**Any other technology** is weighed by one question: does it bring the application a request, store its data, carry its facts away or stand in front of it? The first is an interface that calls the services, the second and the third are adapters behind a port, and the fourth, such as a gateway or a cache of a proxy, does not know the core at all. A technology that fits none of the four, or that needs a rule changed for its own sake, is the case to stop at.

**What to keep to now,** so that nothing of this is made harder; none of it adds code for a later technology:

1. an outcome is worded as a fact of the domain with its data, never as a status, a text or an address;
2. a service receives the user of the application and never a session, a request or a token;
3. the right to read or change a note is one function of the core, not a condition inside a query alone, because a message and a field of GraphQL ask it without that query; a query may narrow a list by the same rule for speed;
4. a broken rule is reported by a code and its data, and the interface makes the text;
5. the core and its ports name no class of a protocol, a broker or a reactive library.

Events, reading in batches, an identifier of a request and a port for events are written in the stage that needs them. The price does not disappear: every interface has its own representations and conversions, so the core makes a new interface safer rather than shorter. Reflections of the assistant: going through the technologies one after another gave nearly the same line each time, which speaks for the boundary. What the core does not solve was also the same each time and is the difficult half: a repeated request, a late message, a reading that lags behind and a right withdrawn meanwhile. These belong to the shell, and the core helps there only by naming the outcome, so "the core is ready" must not be read as "the integration is easy". **The nearest proof is the REST API of 01**: if the second interface is added without a change of `core`, the approach holds; what it forces to change shows where `core` still knew about the pages.

### Data transfer object, command and value object

Three kinds of objects are easily confused, because each of them may be a `record`:

| Object | Purpose | Two arguments of one type can be swapped |
|---|---|---|
| data transfer object, such as a form or a JSON body | carries data across a boundary | yes |
| command, or parameter object | gathers the arguments of one operation | yes, in its constructor |
| value object | gives a value its type and its rules | no, the compiler refuses it |

`new CreateUser(password, username)` compiles as readily as `create(password, username)` when both are a `String`; only different types prevent the mistake. A method with one argument is not a functional interface either: that is an interface with one abstract method, whatever the number of its arguments. Recommended: no command objects for operations of two arguments; their natural place is `07-command-query-separation`, or an operation that has to be passed on as a whole.

The value object follows a principle known from functional programming as "parse, don't validate": a text is not checked again in every layer but turned once, at the boundary, into a type whose existence proves that it was checked. What protects there is not the functional style by itself but strict types, objects that do not change and functions without hidden state, all of which Java offers: `User` and `Note` do not change, and the `switch` over `UserCreation` does not compile while an outcome is unanswered. Types do not replace tests altogether: they prove that a value was checked, not that the rule is the right one or how a DBMS stores the value.

The departures 1, 2 and 4 above are the present distance from the target. The rules of a value stand as a list in its value object, such as `Username.RULES`, as the [README of 01](../../01-monolith/README.md#tools) describes.

**`User` and `Note` were records for one day**, by the decision of the author of 25 December 2026. Since 26 December 2026 they are final classes again, with the ancestor `Entity`, because a record extends no class and so cannot be obliged to keep the common rules ([the reasons](#a-core-that-is-read-without-knowing-a-technology)). What was compared:

| | A class without an ancestor | A `record` |
|---|---|---|
| Length | a getter and an assignment for each field | about half, and no annotation |
| Equality | written, by the identifier | written as well, by the identifier, which the contract of `java.lang.Record` allows; without the two methods a record compares all its fields |
| Text of the object | none of the data | all the fields; the ancestor `ValueObject` therefore hides the content of every value that does not show itself, so that no message of a log shows a note |
| An entity beside a value | seen from the form | seen from the package and from the written `equals` |

With the ancestor the checks and the equality are written once, so a class is longer than a record only by its own fields and their methods. An entity is a record again since 27 December 2026, a final one that holds its attributes; the comparison above concerns the values.

## Consequences

- **The core changes, and the modules around it stay.** The evaluation of 19 December 2026 recommended no change of the structure. The author decided otherwise for `core` on 24 December 2026: it becomes radically declarative and free of frameworks, step by step. The marks above describe the state before it and are reviewed after the steps. A model of its own for the input and the output of every use case was not recommended, because of the size of the application; that reason no longer holds, and the question is open again.
- **The plan is affected.** Hexagonal architecture and MongoDB had stages of their own, 80 and 81. Both steps were made in 01, and the stages were removed on 1 January 2027.
- **The greatest risk lay in what was not built** on the day of the evaluation: the change of a note with the expected version and the deletion of a user together with their notes, above all on MongoDB, whose standalone server supports no transactions.
