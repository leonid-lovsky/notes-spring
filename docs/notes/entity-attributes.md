# How an entity holds its own fields

Every entity has two parts: what every record has, the identifier, the version and the two dates, and what belongs to it alone, such as the content and the creator of a note. Both are held by one final record, `Entity<T extends Record & Validatable, ID extends EntityId>`; the second part is `T`, the record `Note` or `User`. A note that has an identity is an `Entity<Note, NoteId>`.

This note keeps the whole way to this form on 27 December 2026: the options, the trials, what was read and why each thought led to the next one, so that none of it has to be found again. How `common` compares with other projects is in [Architectural approaches](architectural-approaches.md), "Other projects and the sources, compared for `common`".

## On the way to the types of jMolecules

Since 31 December 2026 the author prepares `core` for the migration to jMolecules, whose library comes in 01. The rest of this note describes the form before it, whose last commit is `09ad4768`.

`core/domain`, `core-model/common` until 1 January 2027, holds interfaces with the names and the form of jMolecules, and the circle between `Entity` and `AggregateRoot` is taken over with them. One difference is left: `Entity` and `Identifiable` accept only an `Identifier`. On 1 January 2027 the other modules followed, without a change of `common` and of the behaviour, and the 213 tests pass with every storage. An interface names and does not check, so what the former classes guaranteed went into each record:

| What the former base guaranteed | Where it is now | What has to be given up |
|---|---|---|
| a value keeps its rules and is not `null` | the constructor of each value | a new value compiles without its checks |
| an entity equals another one by its identifier | `equals` and `hashCode` of `Note` and of `User` | written twice; a new entity that forgets them is compared by all its fields |
| the content of a value is hidden in `toString` | `Username`, `NormalizedUsername`, `Password`, `PasswordHash` and `NoteContent` | a new value shows its content unless it hides it |
| the version, the two dates and their order | `NoteVersion`, `NoteCreatedAt`, `NoteUpdatedAt`, the same three for a user, and the constructors of `Note` and `User` | the same three types and the same checks stand twice |
| a change keeps the identifier, the creator, the version and the date of creation | `Note.withContent(content, updatedAt)` | each later change writes it again |

What was gained: a note is a `Note` and not an `Entity<Note, NoteId>`, its fields are read without `attributes()`, and 01 changes the imports only. `getId()` of jMolecules stands beside `id()` of the record. `Validatable` is gone, because a record checks itself in its constructor, and `common` depends on `core-validation` no more.

These repetitions have one cause: the interfaces took the place of the classes that hold the checks, although jMolecules asks for no such exchange. An interface of jMolecules says what a class is, and a class can say it and check itself as well. Tried on 31 December 2026 on a copy of `09ad4768` with `jmolecules-ddd` 2.1.0:

```java
public abstract class ValueObject<T> implements org.jmolecules.ddd.types.ValueObject
public abstract class EntityId extends ValueObject<UUID> implements org.jmolecules.ddd.types.Identifier
public record Entity<T extends Record & Validatable, ID extends EntityId>(...) implements org.jmolecules.ddd.types.AggregateRoot<Entity<T, ID>, ID>
```

`Entity` also gets `getId()`, which returns `id`. Nothing else changes, neither in a note and a user nor in the storages and the pages: everything compiles, and the 108 tests of `core/web/thymeleaf` and of the starting point for JPA pass. Not tried: the tests of the other two starting points and the rules of jMolecules for ArchUnit.

| Option | Gain | Price |
|---|---|---|
| interfaces in place of the classes, as begun; in the code since 1 January 2027 | `common` is short and reads like jMolecules | every guarantee of the list above needs a new place, and a record has to remember to call its rules, which the project does not rely on |
| the former classes, which implement the interfaces of jMolecules when the library comes; recommended before the change, not chosen | all guarantees stay, three declarations and one method are the whole migration, and nothing has to be prepared now | the simple names are the same, so the interfaces are written with their package; `core` gets a second library beside JSpecify |
| the former classes, which implement interfaces of the project's own until then | the words of jMolecules are in the code before the library | four empty files that say nothing new, and other names for them or for the classes |

**Whether `core/domain` can go altogether,** asked by the author on 1 January 2027. Tried on a copy: the six interfaces were deleted, their imports changed to `org.jmolecules.ddd.types`, and everything compiled; the 108 tests of `core/web/thymeleaf` and of the starting point for JPA passed. Only `ValidationException` was left, because jMolecules checks nothing and has no such class. Its place then:

| Option | Gain | Price |
|---|---|---|
| `core/domain` stays with `ValidationException` alone; recommended first, withdrawn on the same day | one type for every function, and a form catches one | a module with one class |
| an exception for each function, such as one of a user and one of a note | `core/domain` is gone, and a later service takes its function whole | the same class twice, and a form has to know both |
| `IllegalArgumentException` of the JDK | no class at all | a mistake in the code looks like an error of the input and would be shown to the user |

The author then set the condition that `core/domain` is deleted whole, so nothing that has to stay may stand in it. The exception therefore stands in `core/exception` since the same day, as explained in [Errors, validation and exceptions](errors-and-exceptions.md#the-place-and-the-name-of-validationexception).

The price of the whole step is that `core` depends on a library for its words. Its types are empty but for `getId()`, so the way back is the same change of the imports.

### Where domain-driven design puts the check

Asked by the author on 1 January 2027: whether the check belongs in the constructor. What is asked for is the outcome, an object that breaks its own rules does not exist; the constructor is the plainest way, because nobody can pass it by.

- The [reference of Eric Evans](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf) wants the invariants of an aggregate defined as a whole and gives their enforcement to "the root or some designated framework mechanism"; of factories it says "Create an entire aggregate as a piece, enforcing its invariants". It does not name the constructor there.
- Vladimir Khorikov, [Always-Valid Domain Model](https://enterprisecraftsmanship.com/posts/always-valid-domain-model/): the invariants define the class, so the class itself checks them and nobody has to remember it; the same rules are seen as invariants by the domain and as validation of the input by the application.

| Rule | Place |
|---|---|
| of one value | the constructor of the value |
| of several fields of one entity | the constructor of the entity, through which every change goes as well |
| of other records, such as a taken username | the service and the schema, because a constructor does not see the store |
| of what a person typed | the form, by the same `RULES`, so that all broken rules are shown |

**Decided by the author on 1 January 2027 and done on the same day:** the model protects itself, an entity and a value alike, and the check stands in the constructor and nowhere else. The lists `RULES` go, and with them `Rule`, `Rules`, `RuleConstants`, `Characters` and the package `validation`. The last row of the table changed with them: a form tries to create the value and shows the error that the constructor reports. The way there:

| Option | Outcome |
|---|---|
| the rules move as they are into the module of the base | withdrawn: the form would still check past the constructor |
| a private list `RULES`, whose constructor reports all broken rules in one exception | rejected by the author: no `RULES` at all |
| plain conditions in the constructor, each of which throws an exception with the key of its message | taken: `ValidationException`, now in `core/exception`, holds the key alone, never the typed text. It held the limits for the texts as well until the author asked on the same day for the simplest form; the numbers stand in the texts now, and a limit is therefore written twice; `FieldValidator` takes the constructor of the value, such as `Username::new`. Compared with the former rules on 60,000 texts for each of the three values: the constructor reports the rule that stood first in the list of the broken ones, without a difference |

**To be considered later:** a constructor stops at the first broken rule, so a field of a form shows one error at a time, while it showed all of them before; the errors of two different fields still appear together. The author accepts this for the beginning and wants it looked at again. One possible way without lists is a constructor that collects its broken rules before it throws; `ValidationException` becomes richer then and not before, and may take the limits for the texts back. The thoughts about errors and exceptions are gathered in [Errors, validation and exceptions](errors-and-exceptions.md).

### A blueprint compared with the project

On 1 January 2027 the author brought a blueprint of a modular hexagonal application in pure Java, with the same interfaces after jMolecules and with records as aggregates. Its base was compiled, and after the change of the imports with jMolecules 2.1.0 as well. It was not taken as a whole.

| Part of the blueprint | Outcome |
|---|---|
| a record that is an aggregate root itself, values that check themselves in their constructors | the form of the code since the same day |
| `AuditableAggregateRoot`, an interface between the base and the entities, whose `getId()` returns `id()` | not taken: it saves two short methods and adds a type that jMolecules does not have; to be considered by the author |
| a core without frameworks, functions that do not know each other, an identifier of the author of a note of its own | in the project already; the boundaries are modules of Gradle and not only packages |
| the version only in the adapter of the storage | not taken: a save from an outdated page would silently replace a newer text |
| values and entities as plain records | not taken as they are: the hash of a password stands in `toString`, and a note with another text is another note; both tried |
| `trim()` and a limit of 10,000 characters for a note, a username stored in lower case | not taken: they change what the user typed, and a note has no limit |
| a raw password as a `String` | not taken: no rule of a password would stand in the core |
| `DomainAssertions`, which throw at the first mistake | not taken: a form shows every broken rule, and the class has a private constructor |
| one service for all actions of a function | not taken: an action is an interface and a class of its own |

## What the form is for

The author named the purpose on 27 December 2026: `common` with `core-validation` is a framework, for this application and for all later projects that are built on it. It is an exercise in the extreme form of an approach and no product for a client, and it has to hold by its own construction and not by tests. A framework is therefore judged by two questions: how much has the author of a new entity to write, and what can this author break?

## The form

```java
public record Entity<T extends Record & Validatable, ID extends EntityId>(ID id, T attributes, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt)

public record Note(NoteContent content, NoteCreatorId creatorId) implements Validatable
public record User(Username username) implements Validatable

new Entity<>(id, attributes, version, createdAt, updatedAt)   // read from a store
new Entity<>(id, attributes, createdAt)                       // new
note.with(newAttributes, changedAt)                           // changed
```

- Java leads every constructor of a record through the canonical one, so its checks cannot be passed by: nothing is `null`, the attributes are valid, and the last change is not before the creation.
- `with` belongs to `Entity`, which can now create itself. It keeps the later date if the clock is behind.
- Two entities are equal if their attributes are of one class and their identifiers are equal; the text is that of the record, and a value hides its content by itself.
- `T extends Record` admits only records, whose fields cannot be assigned again; `Validatable` obliges the record to have `validate()`, which `Entity` calls.

A new kind of entity is one record and one identifier. `Entity` went from 64 lines to 38, a note from 33 in two classes to 10, a user from 22 in two to 9, counted without imports and blank lines.

## How the thought went

| Step | What it showed |
|---|---|
| three constructors of `Note` repeat a check for `null` | the framework leaves a duty to its heirs |
| `EntityState`, the common fields as one object | right in its aim, but it had to be explained; withdrawn |
| the author: `T` can be the content of the entity | the own fields get one place; first `NoteAttributes` beside `Note`, which passed every call on |
| the author: one constructor and the rest through `with()`; weighed against, because `Entity` could not create a `Note` | the objection held only as long as `Note` was an heir |
| the author: the content can be `Validatable`, and `Entity` starts the check | the ancestor asks, and the content answers; no call can be forgotten |
| the author: look with fresh eyes, it has to be bulletproof and carry later projects | if `Entity` holds the whole content and the whole check, nothing is left for inheritance: `Note` is the content, and `Entity` is final |

Every thought of the author was a part of the last form. The assistant weighed each of them against the form of that moment and not against the one to which they led together.

The form is not an invention of the project. The library [Persistent](https://github.com/yesodweb/persistent/blob/master/persistent/Database/Persist/Class/PersistEntity.hs) of Haskell has the same division, `data Entity record = Entity { entityKey :: Key record, entityVal :: record }`, "a datatype that represents an entity, with both its Key and its Haskell record representation". "Favor composition over inheritance" is an item of *Effective Java* by Joshua Bloch, named here from memory. domain-driven-hexagon, which was read, passes `props` to its `Entity` but keeps the inheritance.

## What it refuses

The same mistakes were written against the form with inheritance and against the composed one, on 27 December 2026:

| Mistake of the author of an entity or a value | Inheritance | Composition |
|---|---|---|
| an entity with a field that can change | compiles | does not compile, `Entity` is final |
| a field beside the attributes, which nobody checks | compiles | does not compile |
| attributes in a class whose fields can change | compiles | does not compile, they have to be a record |
| attributes without `validate()` | does not compile | does not compile |
| an entity of a note with the identifier of a user, where a note is expected | does not compile | does not compile |
| a value that takes the rules of another one | is created | refused at every creation, `Foreign must not take the rules of Username` |
| a list of rules changed after its creation | possible | not possible, `Rules` and `Rule` copy their lists |

`Rules` holds the class to which it belongs, `Rules.of(Password.class, …)`, and `ValueObject` compares it with the class that is being created. This is better than the types that know themselves, `ValueObject<Password, String>`, which were weighed first: no value names itself in its type, and the check has no gap. It works at the creation and not at the compilation, but a wrong value can never come into being. `EntityId` holds the empty list for all identifiers, which have no rules by their nature.

**What is still possible,** and only on purpose or by an unusual choice:

- `validate()` that is empty or leaves out a field;
- a value with a second field beside its content, which neither the rules nor the equality see: a class can always add a field, and a record has no ancestor that could check it;
- content that can change inside, such as a value or a component of a record that holds a `List`: Java has no type for "cannot change". A copy, `List.copyOf`, belongs into the constructor of such a class;
- reflection, which can do anything.

## What it costs

- The signatures are longer: `Optional<Entity<Note, NoteId>>` in place of `Optional<Note>`, and `note.attributes().content()` in place of `note.content()`. This is the price in clarity, and the first point to look at if the form is reconsidered.
- `Entity` has the name of the annotation of Jakarta Persistence, so `JPANote` and `JPAUser` write `@jakarta.persistence.Entity` in full.
- The name of an object in the model of a page can no longer be derived from its class, so `NoteController` writes `addObject("note", note)`, where the PetClinic writes `addObject(owner)`.
- 38 classes outside the model changed at once. A later entity has no such price.
- The editor did not see `isBlank()` through the generic types in the templates; `NoteContent.isBlank()` answers the question now, which belongs to the content anyway.

## The problem at the beginning

A note came into being in three ways, read from a store, new and changed, and had a constructor for each. The check of `content` for `null` stood in all three, that of `creatorId` in two; `User` checked its `username` in two. A fourth constructor could forget them. The mistake would have been loud and rare, because the column is `not null` as well, so this was a question of the ideal form and not a defect that a user meets.

## The options, in the order in which they were considered

| Option | What it gives | Why it was left or kept |
|---|---|---|
| three constructors with their checks, as it was | the three ways can be read from the signatures | the checks are repeated |
| `EntityState`, a record of the four common fields that `Note` takes in its one constructor | the own fields are checked once | recommended by the assistant and withdrawn: the author did not understand it, and `core` has to be clear from its names; every caller in the adapters and services would change as well |
| static factories over one private constructor, as in [buckpal](https://github.com/thombergs/buckpal) | one constructor, named ways of creation | the project avoids private constructors and static methods in this role |
| an interface `Entity` with the four methods, implemented by records, after jMolecules | shorter classes; a record leads every constructor through the main one, so the own fields are checked once | this was the state on 25 December 2026: the check of the version and of the order of the dates and the equality by the identifier are repeated in every entity, and a record that forgets the latter silently compares all fields |
| `Entity<T, ID>`, `T` the aggregate to which the entity belongs, as in jMolecules | an entity inside an aggregate cannot be used for another one | both entities are roots of their own, so `T` would repeat the name of the class; to be considered with the first nested entity, perhaps a version of a note in 14. In jMolecules it also makes a circle, as the author noticed on 31 December 2026: `AggregateRoot` extends `Entity`, and `Entity` names `AggregateRoot` in the bound of `T`. Java allows it, because only a circle of inheritance is refused, but the rule of the project does not. A common ancestor removes it, `Entity<T extends Aggregate, ID>` and `AggregateRoot<…> extends Entity<T, ID>, Aggregate`, at the price of one more empty interface (compiled on a copy) |
| `Entity<T, ID>`, `T` the own fields of the entity, the idea of the author | the own fields are checked once, where they are held; `Entity` is built like `ValueObject<T>`; callers do not change | the ground of the following options |
| the same with `T extends ValueObject`, the idea of the author as well | `Entity<String, UserId>` does not compile | see the next section |
| the same with `T extends EntityAttributes`, an interface without methods | the same, without its costs | recommended by the assistant and withdrawn: the author asked what it is, and it forbids next to nothing |
| `T` without a limit, a record of the own fields for every entity, `NoteAttributes` and `UserAttributes` | the simplest form of the idea of the author, built like `ValueObject<T>` | built first; `Note` and `User` themselves are these records now |
| `Entity` as a final record that holds the attributes | see above | chosen |

## `T` as a value

An entity is defined by its identity, and its attributes together are a value: this fits Evans, who classifies as a value object what matters only by its "attributes and logic". The difficulty is technical. `ValueObject<T>` holds exactly one field, and a note has two. Three ways were tried:

| Way | Result |
|---|---|
| `T` of a note is `NoteContent`, and `creatorId` stays a field of `Note` | compiles; the check of the creator is still repeated, and the common `toString` loses the creator |
| `ValueObject` becomes an interface without methods, the present class gets another name, such as `SingleValueObject`, and the record `NoteFields` implements the interface | all tests pass; all eleven values change their ancestor; a user holds a `Username` directly and a note a record, so like parts look different; the message about a missing username speaks of `fields` |
| an interface of its own, `EntityAttributes`, beside `EntityId`, `EntityVersion`, `EntityCreatedAt` and `EntityUpdatedAt` | all tests pass; no value changes; both entities look alike; the message still speaks of `username` |

The word *attributes* is that of Evans, who uses it for entities and for values: "distinguished by its identity, rather than its attributes". domain-driven-hexagon calls the same thing `props`.

## Findings beside the question

- **jMolecules** names and does not check. Its `Entity`, `Identifier` and `ValueObject` are interfaces, all but `Identifiable.getId()` empty; it has no version and no dates, and its example `Customer` checks its argument itself and defines no equality. It answers "what is this class", and `common` answers "what can this class not violate", so neither replaces the other. Its annotations can be added to the classes of `core` later without a change of their structure.
- **How others create an entity.** domain-driven-hexagon has one constructor in the base, which takes the own fields as one object and calls `validate` of the heir; it is the nearest to the form with inheritance. In library the common data of a book are one value, `BookInformation`, passed from one state to the next. IDDD_Samples and modular-monolith-with-ddd repeat their checks in the constructor and in the methods of change. Evans asks to create an aggregate "as a piece, enforcing its invariants"; the article of Martin and that of Cockburn do not speak of it.

## Other remarks on `common`

- **A value can pass the rules of another one**: closed, see "What it refuses". Two ways were tried. With types that know themselves, `Password extends ValueObject<Password, String>`, the mistake does not compile, but `Password extends ValueObject<Username, String>` with `Username.RULES` does again, and all eleven values are harder to read. With rules that know their class the types stay as they are, and no gap is left.
- **The dates speak for themselves**, done on 27 December 2026. `Entity` reached into both dates, `updatedAt.value().isBefore(createdAt.value())` and `new EntityUpdatedAt(createdAt.value())`. `EntityUpdatedAt` now has the method `isBefore(EntityCreatedAt)` and a constructor that takes an `EntityCreatedAt`, beside `laterOf`, so `Entity` no longer knows what a date is made of. A common ancestor of both dates would save a few lines more, but the author declined an ancestor for a kind of data on 26 December 2026.
- **`Identifiable` and `Validatable`**, asked by the author on 27 December 2026. The second is done for the attributes of an entity, after the assistant had first advised against it; the first is not recommended, and nothing is decided about it.
    - `Identifiable<ID>`, an interface with `id()`, is that of jMolecules, where `Entity` and `Association` share it. Here only entities have an identifier of their own, so only `Entity` would implement it, and no code asks for "anything with an identifier". A second kind of such objects would be the reason for it.
    - `Validatable`, an interface with `validate()`, says by itself only that a check exists. In the form of the author the constructor of `Entity` calls `attributes.validate()`, so the call cannot be forgotten. All 213 tests pass; a record of attributes without the method does not compile, and one without the interface does not either. Before, nothing reminded the author of a new record of its check.
    - The method can be left empty, but it has to be written down, as an empty `RULES` has; this is the measure that was accepted for the values. A `Note` that is not checked yet can exist between its creation and the constructor of `Entity`; no service and no storage takes it, because they ask for an `Entity<Note, NoteId>`.
    - A value cannot do the same with its content: `String`, `UUID`, `Instant` and `Long` belong to the JDK and cannot implement an interface of the project. There the list `RULES` has this part, and `ValueObject` runs it at the creation in the same way; the forms need the list as well, to name every broken rule.
- **One constructor in `Entity` and the rest through `with()`**, asked by the author on 27 December 2026. While `Note` was an heir, the assistant advised against it: `Entity` cannot create its heirs, so each of them would have to keep the later date itself, and a forgotten call would be silent. In the composed form the reason is gone, and `with` stands in `Entity`. A second constructor remains for a new entity, because there is nothing before it that could be copied; `LocalDate.withYear` of the JDK is a changed copy in the same sense.
- **The attributes checked in the constructor of `Entity`**, asked by the author on 27 December 2026 and done in the first of these ways. `Entity` refuses `null` in place of the attributes already, and their fields are values, which have checked their content themselves, so all that is left is whether a field is there. `Entity` knows only `T` and not what is in it, so it needs one of these ways:
    - `validate()` of the attributes: done, see `Validatable` above;
    - a list of rules handed over as in `ValueObject`, `super(id, …, attributes, RULES)`: it cannot be forgotten, but a field can be missing from the list, and a wrong record could exist until it reaches its entity. It is the first candidate once a rule concerns several attributes at a time;
    - reflection over the components of a record, `T extends Record`: a new field is checked by itself. Tried while the record was visible in its package alone: it worked only with `setAccessible(true)`. It hides from the reader what is checked, and would need care for the native images of 71.
- **The order of the parameters**, asked by the author on 27 December 2026 and changed on the same day: the attributes stand right after the identifier in every constructor, among the fields, the methods and in the text of an entity. Before, they stood last in two constructors and second in the third.

    | Order | For | Against |
    |---|---|---|
    | the attributes last | the common part of all entities stands together | the bookkeeping stands before the content |
    | the attributes after the identifier; chosen | who, what, when: all three constructors read alike; `create(id, content, creatorId)` and `withContent(newContent, changedAt)` have this order as well, and so has domain-driven-hexagon with `id`, `props`, `createdAt`, `updatedAt` | the storages, the services and the tests, twelve places, had to follow |

    A wrong order does not compile, because every parameter has a type of its own. The tables and the mapped classes keep their order, which is a matter of the storages. In the declaration `Entity<T, ID>` the attributes stay first, as the entity does in `CrudRepository<T, ID>` of Spring Data; the compiler refuses an exchange, because `ID` has to be an `EntityId`.

## What `core` is for, and what is common to the operations

The author said on 27 December 2026 that the whole of `core` exists in order to single out what a note and a user, and the operations on them, have in common. `Entity` does this for the data. For the operations the composed form makes it possible for the first time, because `Entity<T, ID>` can stand in the signature of a common operation. Compared on that day, nothing decided:

| Operation of a storage | Note | User | Common |
|---|---|---|---|
| read by the identifier | `Optional<Entity<Note, NoteId>> readById(NoteId id)` | `Optional<Entity<User, UserId>> readById(UserId id)` | the same but for the types |
| create | `NoteCreation create(note)`, `CREATED` or `ID_TAKEN` | `UserCreation create(user, passwordHash)`, `CREATED` or `USERNAME_TAKEN` | the name; the parameters and the outcomes differ |
| change | `NoteUpdate update(note)` | not yet, step 9 | to be seen when a user can be changed |
| read by another field | by the creator, a list | by the normalized username, one | nothing |

- For a common operation, such as `ReadStorage<T, ID>`: a later project gets it with the framework, and like parts are alike by their type and not only by their names.
- Against it now: only one operation is really the same, Spring injects the interfaces by their type and would have to tell two generic ones apart, and `CLAUDE.md` says that a service or a storage has no ancestor, a decision that this thought may reopen.
- Beside what is common, `core` holds what belongs to one function alone, such as the characters of a username. This part does not go into the framework; the border between both is the one between `common` with `core-validation` and the modules `note` and `user`.

## Where to go on

Observations of the assistant at the end of 27 December 2026. The base is not finished, and none of these points is decided; the first is the next one to think through.

1. **The place and the name of the framework.** Its packages are `com.example.notes.common.model` and `com.example.notes.validation`, inside the application of the notes, so a later project would have to rename them or carry the name of this one. To be weighed: a package and a name of its own, whether `common` and `core-validation` stay two modules, and whether they stay in the build of the stage, which has to be a standalone application. The weakness of the name `common`, that anything can be put under it, is described in [Architectural approaches](architectural-approaches.md).
2. **Common operations**, `ReadStorage<T, ID>`, described above. Not recommended while only the reading by the identifier is the same for a note and a user.
3. **The mistakes that are still possible**, listed in "What it refuses": an incomplete `validate()`, a second field of a value, and content that can change inside. No way was found to forbid them by the types of Java alone. ArchUnit, which is planned, could check the last two.
4. **The length of `note.attributes().content()`**, the price of the form in clarity, to be judged after the author has read the code.
