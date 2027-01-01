# 04 · jMolecules

Level: junior. Status: not started.

## Change

The code names its concepts of domain-driven design, such as an aggregate, an identifier and a value, and the rules of these concepts are checked. The application behaves as before.

## Why

In 03 the rules know packages and classes but not what a class is, so a value that refers to an entity compiles and is not noticed. The author prepares `core` for this step in 01 already: its interfaces have the names and the form of those of jMolecules, but the tools look only for the types of the library.

## Tools

jMolecules and its rules for ArchUnit. `core/domain` of 01 holds the same types as interfaces of the project and is deleted here as a whole, so nothing that has to stay may stand in it. What was tried is in [docs/notes/spring-modulith.md](../docs/notes/spring-modulith.md#the-tools-before-it).

## Proof

- The tests of 03 pass unchanged.
- A value that refers to an entity is reported.
- The stage says what jMolecules found beyond the types and the modules.
