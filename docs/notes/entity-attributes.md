# How an entity holds its own fields

Every entity of `core-model` has two parts: what every record has, the identifier, the version and the two dates, and what belongs to it alone, such as the content and the creator of a note. The first part is checked once, in the abstract class `Entity`. The second is checked again in each constructor of `Note` and `User`, which the structure does not enforce. This note keeps the options that were considered for the second part on 27 December 2026, the trials and the reasons, so that none of it has to be found again.

**State: nothing is decided and the code is unchanged.** The recommendation of the assistant is the last option, `Entity<T, ID extends EntityId>`, where `T` is a record of the own fields, such as `NoteAttributes`. What `common` is today and how it compares with other projects is in [Architectural approaches](architectural-approaches.md), "What Java can enforce when an heir is created" and "Other projects and the sources, compared for `common`".

## The problem

A note comes into being in three ways, read from a store, new and changed, and has a constructor for each. The check of `content` for `null` stands in all three, that of `creatorId` in two; `User` checks its `username` in two. A fourth constructor can forget them. The mistake would be loud and rare, because the column is `not null` as well, so this is a question of the ideal form and not a defect that a user meets.

## The options, in the order in which they were considered

| Option | What it gives | Why it was left or kept |
|---|---|---|
| three constructors, as it is | the three ways can be read from the signatures | the checks are repeated |
| `EntityState`, a record of the four common fields that `Note` takes in its one constructor | the own fields are checked once | recommended by the assistant and withdrawn: the author did not understand it, and `core` has to be clear from its names; every caller in the adapters and services would change as well |
| static factories over one private constructor, as in [buckpal](https://github.com/thombergs/buckpal) | one constructor, named ways of creation | the project avoids private constructors and static methods in this role |
| an interface `Entity` with the four methods, implemented by records, after jMolecules | shorter classes; a record leads every constructor through the main one, so the own fields are checked once | this was the state on 25 December 2026: the check of the version and of the order of the dates and the equality by the identifier are repeated in every entity, and a record that forgets the latter silently compares all fields |
| `Entity<T, ID>`, `T` the aggregate to which the entity belongs, as in jMolecules | an entity inside an aggregate cannot be used for another one | both entities are roots of their own, so `T` would repeat the name of the class; to be considered with the first nested entity, perhaps a version of a note in 10 |
| `Entity<T, ID>`, `T` the own fields of the entity, the idea of the author | the own fields are checked once, where they are held; `Entity` is built like `ValueObject<T>`; callers do not change | the ground of the following options |
| the same with `T extends ValueObject`, the idea of the author as well | `Entity<String, UserId>` does not compile | see the next section |
| the same with `T extends EntityAttributes`, an interface without methods | the same, without its costs | recommended by the assistant and withdrawn: the author asked what it is, and it forbids next to nothing |
| `T` without a limit, a record of the own fields for every entity, `NoteAttributes` and `UserAttributes` | the simplest form of the idea of the author, built like `ValueObject<T>` | recommended |

## `T` as a value

An entity is defined by its identity, and its attributes together are a value: this fits Evans, who classifies as a value object what matters only by its "attributes and logic". The difficulty is technical. `ValueObject<T>` holds exactly one field, and a note has two. Three ways were tried:

| Way | Result |
|---|---|
| `T` of a note is `NoteContent`, and `creatorId` stays a field of `Note` | compiles; the check of the creator is still repeated, and the common `toString` loses the creator |
| `ValueObject` becomes an interface without methods, the present class gets another name, such as `SingleValueObject`, and the record `NoteFields` implements the interface | all tests pass; all eleven values change their ancestor; a user holds a `Username` directly and a note a record, so like parts look different; the message about a missing username speaks of `fields` |
| an interface of its own, `EntityAttributes`, beside `EntityId`, `EntityVersion`, `EntityCreatedAt` and `EntityUpdatedAt` | all tests pass; no value changes; both entities look alike; the message still speaks of `username` |

The word *attributes* is that of Evans, who uses it for entities and for values: "distinguished by its identity, rather than its attributes". domain-driven-hexagon calls the same thing `props`.

## The recommended form

As tried on a copy of the whole application: the build passes with all 213 tests, and only `core-model` changes, because `Note` and `User` are created from outside as before. An interface `EntityAttributes` above both records was tried as well and left out: it only forbade an `Entity<String, UserId>`, which nobody writes by mistake, and a record that implements it could hold a `String` all the same.

```java
public abstract class Entity<T, ID extends EntityId> {

    private static final String ID_NULL_MESSAGE = "id must not be null";
    private static final String VERSION_NULL_MESSAGE = "version must not be null";
    private static final String CREATED_AT_NULL_MESSAGE = "createdAt must not be null";
    private static final String UPDATED_AT_NULL_MESSAGE = "updatedAt must not be null";
    private static final String ATTRIBUTES_NULL_MESSAGE = "attributes must not be null";
    private static final String ENTITY_AS_TEXT = "%s[id=%s, version=%s, createdAt=%s, updatedAt=%s, attributes=%s]";
    private static final String UPDATED_BEFORE_CREATED_MESSAGE = "updatedAt %s must not be before createdAt %s";

    private final ID id;
    private final EntityVersion version;
    private final EntityCreatedAt createdAt;
    private final EntityUpdatedAt updatedAt;
    private final T attributes;

    protected Entity(ID id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, T attributes) {
        this.id = Objects.requireNonNull(id, ID_NULL_MESSAGE);
        this.version = Objects.requireNonNull(version, VERSION_NULL_MESSAGE);
        this.createdAt = Objects.requireNonNull(createdAt, CREATED_AT_NULL_MESSAGE);
        this.updatedAt = Objects.requireNonNull(updatedAt, UPDATED_AT_NULL_MESSAGE);
        this.attributes = Objects.requireNonNull(attributes, ATTRIBUTES_NULL_MESSAGE);
        if (updatedAt.value().isBefore(createdAt.value())) {
            throw new IllegalArgumentException(UPDATED_BEFORE_CREATED_MESSAGE.formatted(updatedAt, createdAt));
        }
    }

    protected Entity(ID id, EntityCreatedAt createdAt, T attributes) {
        EntityUpdatedAt initialUpdatedAt = new EntityUpdatedAt(createdAt.value());
        this(id, EntityVersion.INITIAL, createdAt, initialUpdatedAt, attributes);
    }

    protected Entity(Entity<T, ID> previous, T attributes, EntityUpdatedAt changedAt) {
        EntityUpdatedAt latestUpdatedAt = changedAt.laterOf(previous.updatedAt);
        this(previous.id, previous.version, previous.createdAt, latestUpdatedAt, attributes);
    }

    public final ID id() {
        return this.id;
    }

    public final EntityVersion version() {
        return this.version;
    }

    public final EntityCreatedAt createdAt() {
        return this.createdAt;
    }

    public final EntityUpdatedAt updatedAt() {
        return this.updatedAt;
    }

    protected final T attributes() {
        return this.attributes;
    }

    @Override
    public final boolean equals(@Nullable Object other) {
        return other instanceof Entity<?, ?> otherEntity
            && this.getClass() == otherEntity.getClass()
            && this.id.equals(otherEntity.id);
    }

    @Override
    public final int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public final String toString() {
        String typeName = this.getClass().getSimpleName();
        return ENTITY_AS_TEXT.formatted(typeName, this.id, this.version, this.createdAt, this.updatedAt, this.attributes);
    }
}
```

```java
record NoteAttributes(NoteContent content, NoteCreatorId creatorId) {

    NoteAttributes {
        Objects.requireNonNull(content, NoteConstants.CONTENT_NULL_MESSAGE);
        Objects.requireNonNull(creatorId, NoteConstants.CREATOR_NULL_MESSAGE);
    }

    NoteAttributes withContent(NoteContent newContent) {
        return new NoteAttributes(newContent, this.creatorId);
    }
}
```

```java
public final class Note extends Entity<NoteAttributes, NoteId> {

    public Note(NoteId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, NoteContent content, NoteCreatorId creatorId) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, version, createdAt, updatedAt, attributes);
    }

    public Note(NoteId id, EntityCreatedAt createdAt, NoteContent content, NoteCreatorId creatorId) {
        NoteAttributes attributes = new NoteAttributes(content, creatorId);
        super(id, createdAt, attributes);
    }

    Note(Note previous, NoteAttributes newAttributes, EntityUpdatedAt changedAt) {
        super(previous, newAttributes, changedAt);
    }

    public NoteContent content() {
        return this.attributes().content();
    }

    public NoteCreatorId creatorId() {
        return this.attributes().creatorId();
    }

    public Note withContent(NoteContent newContent, EntityUpdatedAt changedAt) {
        NoteAttributes newAttributes = this.attributes().withContent(newContent);
        return new Note(this, newAttributes, changedAt);
    }
}
```

```java
record UserAttributes(Username username) {

    UserAttributes {
        Objects.requireNonNull(username, UserConstants.USERNAME_NULL_MESSAGE);
    }
}
```

```java
public final class User extends Entity<UserAttributes, UserId> {

    public User(UserId id, EntityVersion version, EntityCreatedAt createdAt, EntityUpdatedAt updatedAt, Username username) {
        UserAttributes attributes = new UserAttributes(username);
        super(id, version, createdAt, updatedAt, attributes);
    }

    public User(UserId id, EntityCreatedAt createdAt, Username username) {
        UserAttributes attributes = new UserAttributes(username);
        super(id, createdAt, attributes);
    }

    public Username username() {
        return this.attributes().username();
    }

    public NormalizedUsername normalizedUsername() {
        return this.username().normalized();
    }
}
```

`NoteAttributes.withContent` is a second improvement: one constructor serves every change of a note. A new owner in 13 adds a field and a method to `NoteAttributes` and a method to `Note`, and no constructor for the change.

What it costs and what it does not enforce:

- Two small types more, and one more step for the reader from `Note` to `NoteAttributes`.
- Nothing obliges a record of attributes to check its fields; a check can be forgotten, though in one place rather than in several. An abstract class could not be the ancestor of a record.
- The text of a note changes from `content=…, creatorId=…` to `attributes=NoteAttributes[…]`; the content stays hidden because `NoteContent` hides itself.

To be settled before the code is changed:

- whether the attributes stand beside their entity and are visible only there, as tried, or in `model.values`, where they would have to be public;
- whether the editor shows a warning about a public class that names a type visible only in its package; the compiler shows none.

## Findings beside the question

- **jMolecules** names and does not check. Its `Entity`, `Identifier` and `ValueObject` are interfaces, all but `Identifiable.getId()` empty; it has no version and no dates, and its example `Customer` checks its argument itself and defines no equality. It answers "what is this class", and `common` answers "what can this class not violate", so neither replaces the other. Its annotations can be added to the classes of `core` later without a change of their structure.
- **How others create an entity.** domain-driven-hexagon has one constructor in the base, which takes the own fields as one object and calls `validate` of the heir; it is the nearest to the recommended form. In library the common data of a book are one value, `BookInformation`, passed from one state to the next. IDDD_Samples and modular-monolith-with-ddd repeat their checks in the constructor and in the methods of change. Evans asks to create an aggregate "as a piece, enforcing its invariants"; the article of Martin and that of Cockburn do not speak of it.

## Other open remarks on `common`

- **A value can pass the rules of another one**: `Password` with `Username.RULES` compiles today. If the rules know their value, `Password extends ValueObject<Password, String>` with `Rules<Password, String>`, it does not. Tried on a copy of the whole application together with the attributes and the dates: all 213 tests pass, and `FieldRules` in `spring-web` needs `Rules<?, String>`. The assistant recommended it first and no longer does, for three reasons: the guarantee is not complete, because `Password extends ValueObject<Username, String>` with `Username.RULES` compiles again; every one of the eleven values has to name itself twice, which a beginner would have to have explained; and the mistake is unlikely and mostly loud, because the form accepts by `Password.RULES` what the constructor then refuses. Not decided.
- **The dates speak for themselves.** `Entity` reaches into both dates, `updatedAt.value().isBefore(createdAt.value())` and `new EntityUpdatedAt(createdAt.value())`. With a method `isBefore(EntityCreatedAt)` and a constructor `EntityUpdatedAt(EntityCreatedAt)`, beside `laterOf`, it says `updatedAt.isBefore(createdAt)` and `new EntityUpdatedAt(createdAt)` and no longer knows what a date is made of. Tried in the same trial, recommended, not decided. A common ancestor of both dates would save a few lines more, but the author declined an ancestor for a kind of data on 26 December 2026.
