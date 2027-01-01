# Errors, validation and exceptions

What can go wrong in the application, who notices it, in which form it travels and who shows it to the user. The note gathers the thoughts about this topic; the rules of the project that came out of it stand in [ARCHITECTURE.md](../../ARCHITECTURE.md#errors-and-messages), accepted by the author on 1 January 2027 and open to revision; what is still open is named as such. Why the check of a value stands in its constructor is in [How an entity holds its own fields](entity-attributes.md#where-domain-driven-design-puts-the-check), and how Jakarta Validation differs from it in [Jakarta Validation](jakarta-validation.md#a-constraint-does-not-check-at-the-creation-of-an-object).

## Kinds of errors

Four kinds differ in who can do something about them:

| Kind | Example | Form in 01 | Who can act |
|---|---|---|---|
| a broken rule of the model | a username with a space | `ValidationException` from the constructor | the user, who corrects the text |
| a refusal because of the present state | a taken username, a note changed meanwhile | `UsernameTakenException`; for an outdated note no error at all, see below | the user or the application |
| a mistake in the code | `null` in place of an identifier, a date of change before the date of creation | `NullPointerException`, `IllegalArgumentException` | the developer |
| a failure of something outside | the DBMS does not answer | an exception of Spring, such as `DataAccessException` | the operator, or a new attempt |

The type follows from the kind: `ValidationException` is for what a person typed and can correct, and `NullPointerException` and `IllegalArgumentException` are for what no input of a user may cause. This is why `Note` and `User` do not throw a `ValidationException` for a missing field or a wrong order of the dates. Observed in the code, not decided as a rule.

One case crosses the line: a value in the store that breaks a rule, because it was written past the application or before the rule changed. Reading it throws a `ValidationException` as well, although the user typed nothing. No controller catches it there, so the page of errors appears, which is right; a later common handler must not show it to the user as an error of the input.

## `ValidationException`

Decided by the author on 1 January 2027: the simplest form, with one constructor that takes the key of the message, such as `username.too-long`. It never holds the typed text, because the text may be a password and an exception may reach a log.

`RuntimeException` has five constructors, and a class inherits none of them, so each has to be written if it is wanted:

| Constructor | Use | Here |
|---|---|---|
| `()` | the name of the class says everything | no: a form would have no text to show |
| `(String message)` | the mistake was noticed by the code itself | the only one |
| `(String message, Throwable cause)` | another exception was caught and is replaced by a clearer one; the log shows it under `Caused by` | when a check catches a foreign exception |
| `(Throwable cause)` | the same without an explanation; the message becomes `cause.toString()` | no: the text of a foreign exception would take the place of the key |
| `(String, Throwable, boolean, boolean)`, protected | switches off the stack trace or the suppressed exceptions | only if a measurement shows that the exceptions cost too much |

The others are not added in advance, as recommended: nobody would call them, a constructor is added later without a change of the existing code, and each one more allows an exception that a form cannot show. Libraries offer all of them, because their authors do not know the callers and cannot change their code.

The first candidate for `cause` is `UserId.parse`: `UUID.fromString` throws an `IllegalArgumentException` for a text that is no UUID. Today the text comes from the session and is no input of a user, so nothing is caught.

## The place and the name of `ValidationException`

Asked by the author on 1 January 2027. The place follows from a condition of the author of the same day: jMolecules replaces `core/domain` completely in 01, so nothing that has to stay after it may stand there. `ValidationException` has to stay, so it had to leave.

| Place | Gain | Price |
|---|---|---|
| a module of its own, `core/exception`; chosen and done on the same day | one type for every function, `core/domain` can be deleted whole; eShop keeps its exception in a directory `Exceptions` as well | a module with one class |
| an exception in `user/domain` and one in `note/domain` | each function is whole | the same class twice, and `FieldValidator` in `core` cannot know them, because `core` depends on no function |
| `core/validation` | the word is exact | the author gave up a package of this name, and it promises rules, which stand in the values |
| `core/domain`, where it was | no change | it stands in the way of 01; the assistant recommended this before it knew the condition, and the recommendation is withdrawn |

`DomainException` is the name of a family and `ValidationException` of one member. The first says where an error comes from: the domain refuses. The second says what has happened: a value breaks a rule. A taken username is a refusal of the domain too, and no broken rule of a value: `Bob` is a valid name.

| Name | Gain | Price |
|---|---|---|
| `ValidationException` alone; kept | says what has happened | the same name as in `jakarta.validation`, told apart by the import |
| `DomainException` in its place | one class for everything | a form could no longer tell a broken rule from a taken name without reading a text |
| `DomainException` as the ancestor of both; not now | one `catch` for all refusals | nobody catches all of them in one way: a broken rule goes to a field, a taken name to a message with the name, and a REST API answers them with different statuses; to be added with the first code that needs it |

## How known projects do it

Their files were opened on 1 January 2027.

| Project | A broken rule | A refusal because of the state |
|---|---|---|
| [modular-monolith-with-ddd](https://github.com/kgrzybek/modular-monolith-with-ddd) | `BusinessRuleValidationException` for the domain, `InvalidCommandException` with a list for the input | the first as well |
| [eShop](https://github.com/dotnet/eShop) | one `OrderingDomainException` for the function | the same |
| [dddsample](https://github.com/citerus/dddsample-core) | – | an exception for each case, such as `UnknownCargoException`, under a common `CannotCreateHandlingEventException` |
| [buckpal](https://github.com/thombergs/buckpal) | – | an exception for each case, `ThresholdExceededException`, beside the service |
| [library](https://github.com/ddd-by-examples/library) | – | a value: `Result`, `EitherResult` |
| [Spring PetClinic REST](https://github.com/spring-petclinic/spring-petclinic-rest) | the exceptions of Spring | translated in one class, `ExceptionControllerAdvice`, into `ProblemDetail` |

Most of them throw, and the one with a REST API translates in one class at the edge. The same is the rule here, as three parts of which each does one thing:

1. the domain and the services refuse with an exception whose name says what has happened, without a status of HTTP and without a text for the user;
2. each interface translates at its edge: a broken rule in `FieldValidator`, a taken username in `SignUpController`, which knows the field and the typed name, and for the REST API a class with `@RestControllerAdvice` in its time;
3. nothing in between catches an exception only to pass it on. A service may turn a refusal of the storage into its own, as `SpringCreateUserService` does.

A value in place of an exception stays right where the refusal is an ordinary answer that the caller goes on with: an outdated edit leads to a separate note and not to an error, and `UpdateNoteService` answers with this note. So the earlier recommendation, one form of a value for every refusal, is withdrawn: it would need a type with several forms for the creation of a user, which returns the user, and that is harder to read than `UsernameTakenException`. The question that decides: does the caller go on, or does it stop? A note that is missing is an empty `Optional`, as in reading. Until later on the same day an enum, `UpdateNoteOutcome`, said both and left the decision about the separate note to the controller.

## To be considered

- **Several errors at once.** A field shows its first broken rule. A constructor can collect its broken rules and throw them together; `ValidationException` then holds a list of keys. Wanted by the author later.
- **The limits in the texts.** A number such as 32 stands in `Username` and in both files of messages, and nothing notices a difference. The exception can carry the limit again, when it becomes richer, or a test can compare them.
- **The key as the message.** `getMessage()` answers `username.required`, which a log shows without a sentence. It is short and enough for now; a field of its own for the key would leave the message to the reader of the log.
- **The name.** Jakarta Validation has a `ValidationException` too, in `jakarta.validation`. The package tells them apart, and an import of the wrong one compiles without a warning.
- **An exception or a value for a refusal.** Settled on 1 January 2027 by the question of the section above; the options that were weighed before are in [Architectural approaches](architectural-approaches.md#patterns-in-place-of-switch-and-private-methods), "The outcome of an operation".
- **A typing error as an exception.** An exception for an ordinary input is accepted, because the constructor is the only place that knows the rules. What it costs is the stack trace, which is not measured and is not expected to matter for a form.
- **One place that translates.** The pages translate in `FieldValidator`. The REST API needs the same for its answers, and in 01 as `ProblemDetail`; the domain keeps its exceptions free of statuses of HTTP, so that every interface translates in its own way.
- **A failure of the store.** A note that the store refuses loses its typed text today; the options are in [Architectural approaches](architectural-approaches.md#a-note-without-a-limit-of-its-own).
- **Checked exceptions.** All exceptions of the project are unchecked, as those of Spring are: a caller that can do nothing is not forced to write a `catch`. The price is that the compiler does not remind a caller that can.
- **What a log holds.** An exception names the rule and never the value, and a value with a secret hides itself in `toString`; a later stage with structured logs has to keep both.
