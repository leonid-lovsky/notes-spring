# How an entity holds its own fields

Every entity of `core-model` has two parts: what every record has, the identifier, the version and the two dates, and what belongs to it alone, such as the content and the creator of a note. `Entity<T, ID extends EntityId>` holds both: the first as fields of its own, the second as `T`, a record such as `NoteAttributes`. This note keeps the options that were considered on 27 December 2026, the trials and the reasons, so that none of it has to be found again.

The form was built on the same day at the command of the author. How `common` compares with other projects is in [Architectural approaches](architectural-approaches.md), "What Java can enforce when an heir is created" and "Other projects and the sources, compared for `common`".

## Open questions

State at the end of 27 December 2026. Each is a step of its own and waits for a word of the author; the reasons stand in "Other remarks on `common`".

| Question | Recommendation of the assistant | Trial |
|---|---|---|
| does `Entity` check the attributes itself, `Entity<T extends Validatable, ID extends EntityId>` | yes | the whole application, 213 tests |
| do the attributes stand right after the identifier in every constructor | yes | none; the third constructor has this order already |
| can a value pass the rules of another one | leave it | the whole application, 213 tests |
| `Identifiable` | no, until a second kind of object has an identifier | none needed |
| one constructor in `Entity` and the rest through `with()` | no | none; weighed by its code |

The last three are recommended to stay as they are and need no step.

## The problem

A note comes into being in three ways, read from a store, new and changed, and has a constructor for each. The check of `content` for `null` stood in all three, that of `creatorId` in two; `User` checked its `username` in two. A fourth constructor could forget them. The mistake would have been loud and rare, because the column is `not null` as well, so this was a question of the ideal form and not a defect that a user meets.

## The options, in the order in which they were considered

| Option | What it gives | Why it was left or kept |
|---|---|---|
| three constructors with their checks, as it was | the three ways can be read from the signatures | the checks are repeated |
| `EntityState`, a record of the four common fields that `Note` takes in its one constructor | the own fields are checked once | recommended by the assistant and withdrawn: the author did not understand it, and `core` has to be clear from its names; every caller in the adapters and services would change as well |
| static factories over one private constructor, as in [buckpal](https://github.com/thombergs/buckpal) | one constructor, named ways of creation | the project avoids private constructors and static methods in this role |
| an interface `Entity` with the four methods, implemented by records, after jMolecules | shorter classes; a record leads every constructor through the main one, so the own fields are checked once | this was the state on 25 December 2026: the check of the version and of the order of the dates and the equality by the identifier are repeated in every entity, and a record that forgets the latter silently compares all fields |
| `Entity<T, ID>`, `T` the aggregate to which the entity belongs, as in jMolecules | an entity inside an aggregate cannot be used for another one | both entities are roots of their own, so `T` would repeat the name of the class; to be considered with the first nested entity, perhaps a version of a note in 10 |
| `Entity<T, ID>`, `T` the own fields of the entity, the idea of the author | the own fields are checked once, where they are held; `Entity` is built like `ValueObject<T>`; callers do not change | the ground of the following options |
| the same with `T extends ValueObject`, the idea of the author as well | `Entity<String, UserId>` does not compile | see the next section |
| the same with `T extends EntityAttributes`, an interface without methods | the same, without its costs | recommended by the assistant and withdrawn: the author asked what it is, and it forbids next to nothing |
| `T` without a limit, a record of the own fields for every entity, `NoteAttributes` and `UserAttributes` | the simplest form of the idea of the author, built like `ValueObject<T>` | chosen |

## `T` as a value

An entity is defined by its identity, and its attributes together are a value: this fits Evans, who classifies as a value object what matters only by its "attributes and logic". The difficulty is technical. `ValueObject<T>` holds exactly one field, and a note has two. Three ways were tried:

| Way | Result |
|---|---|
| `T` of a note is `NoteContent`, and `creatorId` stays a field of `Note` | compiles; the check of the creator is still repeated, and the common `toString` loses the creator |
| `ValueObject` becomes an interface without methods, the present class gets another name, such as `SingleValueObject`, and the record `NoteFields` implements the interface | all tests pass; all eleven values change their ancestor; a user holds a `Username` directly and a note a record, so like parts look different; the message about a missing username speaks of `fields` |
| an interface of its own, `EntityAttributes`, beside `EntityId`, `EntityVersion`, `EntityCreatedAt` and `EntityUpdatedAt` | all tests pass; no value changes; both entities look alike; the message still speaks of `username` |

The word *attributes* is that of Evans, who uses it for entities and for values: "distinguished by its identity, rather than its attributes". domain-driven-hexagon calls the same thing `props`.

## The chosen form

- `Entity` holds the attributes beside the common fields and refuses `null` in their place. Only the heirs reach them, through `attributes()`, and `toString` stands in `Entity` for all.
- `NoteAttributes` and `UserAttributes` are records, visible only in the package of their entity, with the checks of the own fields. Services, pages and storages do not know them: `new Note(…)`, `note.content()` and `note.withContent(…)` are as before.
- Both entities have such a record, although a user has one field, so that like parts look alike and the message about a missing username still names it.

An interface `EntityAttributes` above both records was tried as well and left out: it only forbade an `Entity<String, UserId>`, which nobody writes by mistake, and a record that implements it could hold a `String` all the same.

`NoteAttributes.withContent` is a second improvement: one constructor serves every change of a note. A new owner in 13 adds a field and a method to `NoteAttributes` and a method to `Note`, and no constructor for the change.

What it costs and what it does not enforce:

- Two small types more, and one more step for the reader from `Note` to `NoteAttributes`. They stand beside the entity although each is a value in the sense of Evans, because in `model.values` they would have to be public.
- Nothing obliges a record of attributes to check its fields; a check can be forgotten, though in one place rather than in several. An abstract class could not be the ancestor of a record, but the interface `Validatable`, which `Entity` calls, would oblige it; this is the first open question.
- The text of a note changes from `content=…, creatorId=…` to `attributes=NoteAttributes[…]`; the content stays hidden because `NoteContent` hides itself.

## Findings beside the question

- **jMolecules** names and does not check. Its `Entity`, `Identifier` and `ValueObject` are interfaces, all but `Identifiable.getId()` empty; it has no version and no dates, and its example `Customer` checks its argument itself and defines no equality. It answers "what is this class", and `common` answers "what can this class not violate", so neither replaces the other. Its annotations can be added to the classes of `core` later without a change of their structure.
- **How others create an entity.** domain-driven-hexagon has one constructor in the base, which takes the own fields as one object and calls `validate` of the heir; it is the nearest to the chosen form. In library the common data of a book are one value, `BookInformation`, passed from one state to the next. IDDD_Samples and modular-monolith-with-ddd repeat their checks in the constructor and in the methods of change. Evans asks to create an aggregate "as a piece, enforcing its invariants"; the article of Martin and that of Cockburn do not speak of it.

## Other remarks on `common`

- **A value can pass the rules of another one**: `Password` with `Username.RULES` compiles today. If the rules know their value, `Password extends ValueObject<Password, String>` with `Rules<Password, String>`, it does not. Tried on a copy of the whole application together with the attributes and the dates: all 213 tests pass, and `FieldRules` in `spring-web` needs `Rules<?, String>`. The assistant recommended it first and no longer does, for three reasons: the guarantee is not complete, because `Password extends ValueObject<Username, String>` with `Username.RULES` compiles again; every one of the eleven values has to name itself twice, which a beginner would have to have explained; and the mistake is unlikely and mostly loud, because the form accepts by `Password.RULES` what the constructor then refuses. Not decided.
- **The dates speak for themselves**, done on 27 December 2026. `Entity` reached into both dates, `updatedAt.value().isBefore(createdAt.value())` and `new EntityUpdatedAt(createdAt.value())`. `EntityUpdatedAt` now has the method `isBefore(EntityCreatedAt)` and a constructor that takes an `EntityCreatedAt`, beside `laterOf`, so `Entity` no longer knows what a date is made of. A common ancestor of both dates would save a few lines more, but the author declined an ancestor for a kind of data on 26 December 2026.
- **`Identifiable` and `Validatable`**, asked by the author on 27 December 2026. The assistant recommends the second for the attributes of an entity, after it had advised against it, and not the first; nothing is decided.
    - `Identifiable<ID>`, an interface with `id()`, is that of jMolecules, where `Entity` and `Association` share it. Here only entities have an identifier of their own, so it would have one heir, `Entity`, and no code asks for "anything with an identifier". A second kind of such objects would be the reason for it.
    - `Validatable`, an interface with `validate()`, says by itself only that a check exists. In the form of the author, `Entity<T extends Validatable, ID extends EntityId>`, the constructor of `Entity` calls `attributes.validate()`, so the call cannot be forgotten. Tried on a copy: all 213 tests pass; a record of attributes without the method does not compile, and one without the interface does not either. Today nothing reminds the author of a new record of its check.
    - The method can be left empty, but it has to be written down, as an empty `RULES` has; this is the measure that was accepted for the values. A record of attributes that is not checked yet can exist between its creation and the constructor of `Entity`, which is one line, because only the entity sees the record.
    - A value cannot do the same with its content: `String`, `UUID`, `Instant` and `Long` belong to the JDK and cannot implement an interface of the project. There the list `RULES` has this part, and `ValueObject` runs it at the creation in the same way; the forms need the list as well, to name every broken rule.
- **One constructor in `Entity` and the rest through `with()`**, asked by the author on 27 December 2026; the assistant recommends the three constructors as they are, and nothing is decided.
    - `with()` makes a changed copy of an object that exists, as `LocalDate.withYear` of the JDK does. It suits a change, and `Note.withContent` is such a method. A new entity has no object before it, so it needs a constructor or a static factory in any case; an empty entity to begin with would be an invalid one.
    - `Entity` cannot create a `Note` or a `User`, so a common `with()` would need an abstract method that every heir writes. Without it each heir would give the first version and equal dates to a new entity, and call `laterOf` at every change. The first two are demanded by the parameters and cannot be left out; a forgotten `laterOf` would be silent, and the date of the last change could go back if the clock is behind.
    - The constructors of `Entity` therefore are the three ways into being, read, new and changed, each with its rule in one place.
- **The attributes checked in the constructor of `Entity`**, asked by the author on 27 December 2026; with `Validatable` as the way that is recommended now; nothing is decided. `Entity` refuses `null` in place of the attributes already, and their fields are values, which have checked their content themselves, so all that is left is whether a field is there. `Entity` knows only `T` and not what is in it, so it would need one of these ways:
    - `validate()` of the attributes: recommended, see `Validatable` above;
    - a list of rules handed over as in `ValueObject`, `super(id, …, attributes, RULES)`: it cannot be forgotten, but a field can be missing from the list, and a wrong record could exist until it reaches its entity. It is the first candidate once a rule concerns several attributes at a time;
    - reflection over the components of a record, `T extends Record`: a new field is checked by itself. Tried: it works only with `setAccessible(true)`, because the record is visible in its package alone. It hides from the reader what is checked, and would need care for the native images of 74.
- **The order of the parameters**, asked by the author on 27 December 2026. The attributes stand last in the constructors for a read and a new entity, because `Note` had its common fields first and its own after them, and second in the constructor for a changed one, which was an oversight of the assistant.

    | Order | For | Against |
    |---|---|---|
    | the attributes last | nothing but `Entity` and `Note` changes | the bookkeeping stands before the content |
    | the attributes after the identifier, the idea of the author; recommended | who, what, when: all three constructors read alike; `create(id, content, creatorId)` and `withContent(newContent, changedAt)` have this order already, and so has domain-driven-hexagon with `id`, `props`, `createdAt`, `updatedAt` | `Note` and `User` follow, `new Note(id, content, creatorId, version, createdAt, updatedAt)`, with the twelve places outside the model that create them, six in the storages, two in the services and four in the tests |

    A wrong order does not compile, because every parameter has a type of its own. The tables and the mapped classes keep their order, which is a matter of the storages. In the declaration `Entity<T, ID>` the attributes stay first, as the entity does in `CrudRepository<T, ID>` of Spring Data; the compiler refuses an exchange, because `ID` has to be an `EntityId`.
