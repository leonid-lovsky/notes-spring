# Code smells and their remedies

A code smell is a sign that something in the structure may be wrong, not a proof of it. This note lists the known smells with their remedies, says where the code of `01-monolith` shows them, and names what is recommended. It is an observation of the code on 24 December 2026. Decided by the author on that day is the aim, to avoid smells radically; the remedies are recommendations, and no code was changed for them.

The names are those of the second edition of "Refactoring" by Martin Fowler and Kent Beck, whose list and first section are [open at the publisher](https://www.informit.com/articles/article.aspx?p=2952392); the signs, the remedies and the cases to ignore come from the catalogue of [Refactoring.Guru](https://refactoring.guru/refactoring/smells). The authors of the book give no exact limits on purpose: "no set of metrics rivals informed human intuition".

## The aim and its limit

Smells are avoided radically, even where most developers accept them and use them in production: that something is usual is no argument for it here. A smell is therefore removed unless a reason against it is named, and not the other way round. Three reasons count:

1. **The remedy makes another smell.** Smells come in pairs: a chain of calls and a class that only passes calls on; one class with several reasons to change and one change scattered over many classes; a value without a type and a class without a content. Then the smaller harm is chosen and written down.
2. **A framework requires it**, and it does not leave the adapter.
3. **The result would be less clear to a beginner**, which is the measure of the project, as [architectural-approaches.md](architectural-approaches.md#the-search-for-the-ideal-architecture) describes.

What stays is listed below with its reason, and is asked about again when the code around it changes.

## What the code shows

### With a remedy

| Smell | Where | Harm | Remedy |
|---|---|---|---|
| Duplicated Code | `JPAUserStorage`, `JDBCUserStorage` and `MongoDBUserStorage` are the same text except for the names of the technology and one call: `saveAndFlush`, `save` or `insert`. The decision "the store refused the record, so is the name taken?" is written three times | a change in one of them makes the storages behave differently; only the common tests would notice | the options below |
| Data Clumps, Long Parameter List | `id`, `version`, `createdAt` and `updatedAt` always go together in `User` and in `Note`, with the same checks for `null`; for this reason their constructors have six parameters | the fields and the checks stand once, in the abstract class `Entity`, since 26 December 2026, and since 27 December 2026 `Entity` is a final record, so a note and a user pass nothing on; two dates that stand side by side could be swapped unnoticed, until each got a type of its own on 25 December 2026 | done with a base class by the decision of the author, because it obliges every heir, and then with composition, [which leaves no heir](entity-attributes.md); a value for the four, held by the entity, was declined ([the reasons](architectural-approaches.md#a-core-that-is-read-without-knowing-a-technology)). Back since 1 January 2027, while `common` holds only interfaces for jMolecules: the four fields and their checks stand in `Note` and in `User` again, with constructors of six and five parameters |
| Primitive Obsession | `ReadUserStorage` took the normalized username as a `String`; the version and the dates of the models were a `long` and an `Instant` | a name that was not normalized could be passed, and the two dates could be exchanged | removed on 25 December 2026: every field has a type of its own |
| Global Data | `CurrentTime.now()`, `UserId.random()`, `NoteId.random()` were reached from anywhere | what a scenario needs was not visible in its signature | removed on 25 December 2026: the constructor of a service names `InstantSource` and `IdGenerator` |
| Long Function | `SpringCreateUserService.create` asks, hashes, creates, stores and answers | the rule has to be read out of the steps | the fifth step of the scheme |
| Repeated Switches, in part | one `switch` over `UserCreation`; it is not repeated yet, but the REST API would answer the same outcome a second time, next to the `catch` of `SignUpController` | a new outcome has to be answered in several places | the options in [architectural-approaches.md](architectural-approaches.md#patterns-in-place-of-switch-and-private-methods) |
| Private methods, which the author counts among the smells, as private constructors, of which none is left since 25 December 2026 | the suites of tests | small: lines that say nothing, or a second responsibility without a name | [The places that remain](architectural-approaches.md#patterns-in-place-of-switch-and-private-methods) |
| Divergent Change | `UserConstants` changes for the username, for the password and for its hash | small: the reader of one value reads the constants of the others | constants for each value, such as those of a username alone. This would change the rule of `CLAUDE.md` about a constants file for each function, so it is to be considered |

The decision that is written three times can be written once in these ways, none of which is tried:

| Option | Gain | Price |
|---|---|---|
| a class shared by the three adapters, which receives the insert as a strategy, catches the refusal and asks whether the name is taken; recommended | the decision stands once, the exception of Spring stays outside `core`, and each adapter keeps only its own call | a module that the three adapters share |
| the adapters let `DataIntegrityViolationException` pass, and the service interprets it | the least code; `UserCreation` and its `switch` disappear | an exception of Spring passes through the port, against the direction of the core |
| it stays as it is | every adapter can be read by itself | three copies kept alike by hand and by the tests |

### Harder to remove

None of the ways is tried yet.

| Smell | Where | Way to remove it | What stands against it |
|---|---|---|---|
| Temporary Field | `version` of the mapped classes is `null` until the insert | the adapter says "insert" itself, so that Spring Data need not recognise a new record by the `null`; MongoDB calls `insert` already | whether JPA and JDBC then accept a version that is present from the start is to be tried |
| Duplicated Code | the names of the columns stand in `JPAConstants` and in `JDBCConstants` | one place for both, next to the schema that they name | the two adapters then share a part and can no longer be taken out by themselves |
| Message Chains | `note.id().value()` and, longer since 27 December 2026, `note.attributes().content().value()` in the adapters, `note.attributes.content.value` in the page | the value says its own text, as `UserId.asText()` does, or one place of conversions in each adapter, the fourth step of the scheme | a second getter in the entity for each field would make a Middle Man |
| Shotgun Surgery | a new field changes `core`, three adapters and two schemas | cannot be removed while the storages can be replaced; the conversions in one place for each adapter make it smaller | the price is accepted in [one-application-several-stores.md](one-application-several-stores.md); what remains to be asked is whether the compiler names every place |
| Feature Envy | `from` and `toUser` of the mapped classes read every field of `User` | none without another smell | moved into `User`, the conversion would make the domain know its storages |
| Middle Man | `readById` and `readByCreatorId` of the services only pass the call on; `ReadNotesService` and `ReadNotesStorage` even have the same method, as the author noticed on 25 December 2026 | disappears with the rules of access, which belong there; to be considered before: the method of the use case in the words of the user, "my notes", because `readByCreatorId` is the question of a storage and stops being right when a note can be shared, in 10 | without the services the pages would call the storage directly and pass by those rules |
| Data Class | `User` and `Note` have hardly any behaviour | the changes as methods that return a new object, as `Note.withContent` does since 25 December 2026 | nothing for a note; the changes of a user come with step 9. Forms and mapped classes are plain data by their purpose |
| Speculative Generality | `version` and `updatedAt` of a user are stored, and no function changes a user yet | the change of a note uses both since 25 December 2026, that of a user comes with step 9 | the user has the same set of fields as the note; if step 9 were dropped, they would go |

Comments are not on the list: the few in the production code say why and not what, which the catalogue names as the case to keep.

### Not found

Large Class, Refused Bequest, Parallel Inheritance Hierarchies and Insider Trading, called Inappropriate Intimacy in the catalogue: the classes are short, and the production code inherits only from the types of the frameworks. Loops: there are none. Alternative Classes with Different Interfaces: the services and the storages use the same names for the same operations. Mutable Data is limited to the forms and the classes of JPA, which their frameworks fill. Mysterious Name and Lazy Element were not found by reading, which is a judgement and not a proof, and unused code was not searched for with a tool.

## Smells that seem to forbid every form

Constants alone, data alone, static methods alone and private constructors are all called smells, and taken literally these judgements leave no form at all. The author asked on 25 December 2026 what then remains. The answer is an observation and changes neither a rule nor the code: each judgement concerns a harm, and where the harm is absent, the form is no fault. The harms are worded by the assistant, except where a source is named.

| Form | The harm | Without the harm | Here |
|---|---|---|---|
| a file of constants | a class implements the interface and takes the constants into what it offers, which the documentation of Java calls the [Constant Interface Antipattern](https://docs.oracle.com/javase/8/docs/technotes/guides/language/static-import.html); or one file gathers constants without a common meaning | a file for each function, which no class implements | `UserConstants`, `NoteConstants`. SonarQube objects to the interface and not to a file of constants: for constants that several classes use equally, [S1214](https://github.com/SonarSource/sonar-java/blob/master/sonar-java-plugin/src/main/resources/org/sonar/l10n/java/rules/java/S1214.html) itself recommends a final class with a private constructor |
| a class of data, an anaemic model | the rules stand outside, in the services, so the model has the costs of a domain model and none of its benefits, in the words of [Martin Fowler](https://martinfowler.com/bliki/AnemicDomainModel.html); he does not speak of whether the data change | "validations, calculations, business rules" stand in the model, and the services stay thin | `Username` holds its rules and its normalized form; `Note` and `User` have little behaviour because the application has few rules about them yet. The rules of access are to be watched: in the services they would be the harm that he describes |
| a static method | it hides a dependency or a state, such as the present time or a store, and cannot be replaced | a pure function, whose result depends only on its arguments | `Rule.longest`, `UserId.parse`; `CurrentTime.now()` had the harm and was removed. The author called every static method a bad sign, like a private one, on 26 December 2026; whether this becomes a rule is open: `src/main` has 20 of them besides `main`, and it would reverse the [ideal of pure static functions](architectural-approaches.md) of the day before |
| a private constructor | for the author, a line that says nothing, or a hidden second way of creation | a constructor that checks, open to everyone | the constructors of the values; the rule that there are no private constructors stays |

**Constants without duplication.** Two questions are kept apart: how many times a constant is written, and where. It is written once, in the place of its owner, and everyone else refers to it, whether the owner is a type or a file; a constant beside the data is therefore not repeated either. `USERNAME_MAX_CHARACTERS` stands in `UserConstants`, and both `Username` and the mapping of `JPAUser` refer to it. The project keeps the file for each function, because the author wants to find the constants in one place; only `Entity` and `ValueObject`, which belong to no function, hold their own.

- Equal values are not yet a duplication. It is one when both have to change together: the names of the columns in `JPAConstants` and `JDBCConstants` name the same schema and are a duplication, listed above with its reason, while a minimum of a password and a precision of a date that happened to be equal would not be.
- A constant that is a value of a type stands in this type, as `EntityVersion.INITIAL` and `Username.RULES` do. In `NoteConstants` or `UserConstants` it would close a circle between two classes, because the constants would refer to the values, which refer to them.

**A constant in the type of which it speaks.** The author asked on 26 December 2026 whether the constants should move into the classes that use them, and remarked that the entities and the values have a common ancestor each. Counted at that time: of the 17 constants of the files in `core`, 12 are used by one class. Decided by the author on 27 December 2026 and done for `CommonConstants`, whose constants stand in `Entity` and `ValueObject` now; for `UserConstants` and `NoteConstants` it is recommended and not decided, because it would reverse the decision of the author of 25 December 2026 for a file of each function, recorded in [architectural-approaches.md](architectural-approaches.md), and the rule in `CLAUDE.md`:

| Constant | Place |
|---|---|
| used by one class, such as `PASSWORD_MIN_CHARACTERS` | this class: `Password.MIN_CHARACTERS` |
| used by several, one of which it describes | that class, and the others refer to it: `Username.MAX_CHARACTERS`, also for `JPAUser` |
| the four messages about a missing field that every entity has, such as `ID_NULL_MESSAGE` | `Entity`, which holds these four fields and alone uses the messages; done |
| the message of a missing value and the form of its text, `VALUE_NULL_MESSAGE` and `VALUE_AS_TEXT` | `ValueObject`, which alone uses them; done |
| the names of the columns | stay in the file of each storage, which describes one schema |

Since 1 January 2027 `core-model/common` holds interfaces without constants, and the messages stand in `NoteConstants` and `UserConstants` again; what follows is the state before. `Entity` and `ValueObject` are abstract classes since 26 December 2026, so a constant in them is an ordinary field, and all six are private, because no other class needs them; `common` has no interface of constants with its `@SuppressWarnings` any more, and no package `constants`. The price for `UserConstants` and `NoteConstants` would be that the constants of a function are no longer found in one place.

**Two sources that disagree.** Fowler calls the separation of data and behaviour contrary to the basic idea of object-oriented design. Brian Goetz, the architect of the language Java, recommends it for simple data in ["Data Oriented Programming in Java"](https://www.infoq.com/articles/data-oriented-programming-java/): data as records that do not change, checked at the boundary, with "illegal states unrepresentable", and in a record only the behaviour that derives something from its data. He does not call one of the two wrong: object-oriented programming "is at its best when it is defining and defending boundaries", and both "are different tools for different granularities and situations". Both want the rules of a value inside it, so `Username` satisfies the two. Goetz also prefers a `sealed` type with a `switch` to a visitor, which speaks against the recommendation for [the outcome of an operation](architectural-approaches.md#patterns-in-place-of-switch-and-private-methods); this is to be considered when that choice is made.

**Object-oriented and functional programming.** They answer different questions, so the project takes both: objects draw the boundaries, the ports and the adapters that can be replaced, and the functional paradigm fills the centre with data that do not change, as [The functional paradigm](architectural-approaches.md#the-functional-paradigm) describes. Errors between threads come from a shared state that changes and not from objects as such: a record can be shared by threads without a lock if its fields do not change either. Hiding is no property of objects alone: a module of Haskell hides a constructor and offers a function that checks, for the same purpose as the constructor of `Username`. Some patterns make up for a language without functions as values and not for objects: Peter Norvig found in 1996 that [16 of the 23 classic patterns](https://norvig.com/design-patterns/design-patterns.pdf) are invisible or simpler in Lisp or Dylan than in C++, for at least some uses of each, and both languages have objects.

## Smells and their usual remedies

| Smell | Sign | Usual remedy |
|---|---|---|
| Mysterious Name | one has to guess what it does | rename; if no name fits, the content is mixed |
| Duplicated Code | the same structure in several places | a common method, class or strategy |
| Long Function | it needs comments to be followed | divide it; a command object |
| Long Parameter List | more than three or four | pass the whole object; a parameter object |
| Global Data, Mutable Data | it can be changed or reached from anywhere | pass it in; objects that do not change |
| Divergent Change | one class changes for several reasons | a class for each reason |
| Shotgun Surgery | one change touches many classes | gather what changes together |
| Feature Envy | a method uses the data of another object more than its own | move it to the data |
| Data Clumps | the same values always go together | a value object |
| Primitive Obsession | a text or a number stands for a notion of the domain | a value object |
| Repeated Switches | the same choice in several places | polymorphism, state or strategy |
| Loops | a loop hides what is chosen and what is made | a stream, where it is clearer |
| Lazy Element, Speculative Generality | a part that does nothing yet | remove it |
| Temporary Field | a field that is filled only at times | a class of its own; a null object |
| Message Chains | `a.b().c().d()` | ask the first object for what is needed |
| Middle Man | a class only passes calls on | remove it, unless it guards a boundary |
| Insider Trading | two classes know each other too well | move the common part; one direction of dependency |
| Large Class | many fields and methods | divide by responsibility |
| Alternative Classes with Different Interfaces | the same task under different names | one interface |
| Data Class | data without behaviour | move the behaviour to it |
| Refused Bequest | a subclass does not want what it inherits | delegation in place of inheritance |
| Comments | they explain unclear code | make the code clear; keep those that say why |

## Conclusions

- The separation of the core from the technologies is itself the cause of the smells that cannot be removed: Shotgun Surgery and Feature Envy are its price. Everything else on the lists has a way out, which either is a step of the plan or has to be tried.
- Five of the seven places with a remedy are met by steps that are planned already, which confirms the scheme of the core from another side. New are the decision written three times in the storages and the constants of the user.
- The most useful smell here is Duplicated Code across the adapters, because it touches the main requirement, identical behaviour: a decision that stands once cannot differ between the storages.
- Avoiding smells radically does not mean none at all: two of them can only be exchanged for others. The aim is that every remaining one is known and has a reason.
