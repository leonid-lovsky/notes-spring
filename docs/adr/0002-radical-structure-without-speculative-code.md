# 0002. Radical structure without speculative code

## Status

Accepted on 1 January 2027. The author asked for explicit rules against needless abstractions; where the border runs was chosen by the assistant and may be reconsidered.

## Context

The theme of the project is the search for the ideal architecture, in its most radical form. The rules said that "too much for an application of notes" and "pragmatic" are no arguments against a step of the structure. Read alone, they allow any abstraction: a common ancestor, a generic service, an interface with one implementation in any place, a pattern kept ready for a later stage. Each of them would be called radical, and none of them would make the architecture clearer. KISS and YAGNI, "you aren't gonna need it", say the opposite, and both demands stood side by side without a border between them.

## Decision

Radical is the foundation of [ARCHITECTURE.md](../../ARCHITECTURE.md#the-foundation): the boundaries, the modules, the types of the model, one interface for each action and each operation of a storage, and the checks. These may go beyond what the application needs, because the boundary is what the project studies, and because it costs much to add later.

Everything inside this structure follows KISS and YAGNI. A class, an interface, a pattern, a library, a setting or an event enters the code with the function that uses it, in the same change, and not for a later stage. The rules that follow from it stand in `CLAUDE.md`, "Simplicity", because they are needed at every change of the code.

The question that decides: does the part draw a boundary of the foundation, or does the present function fail without it? If neither, it is left out.

Rejected:

- KISS and YAGNI for the structure as well: most modules of 01 would go, and with them the subject of the project;
- no limit at all: the structure would be hidden under abstractions that serve nothing, and clarity to a beginner, the measure of success, would be lost.

## Consequences

- A proposal for the structure is not refused because it is more than an application of notes needs; a proposal for the code inside it is.
- The five steps towards the extreme form, which are an open question of 01, are not decided by this record: the first and the third concern boundaries and types, the other three the tests.
- A later stage brings some changes that could have been prepared. This price is accepted, because the boundaries keep such a change inside one adapter or one action.
