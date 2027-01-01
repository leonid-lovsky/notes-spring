# 03 · ArchUnit

Level: junior. Status: done on 1 January 2027 in [01](../01-monolith/README.md#order-of-work), as decided on 1 January 2027; what becomes of this directory is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Change

The rules of the architecture that neither the types nor the modules can enforce are checked by tests. The application behaves as before.

## Why

In 02 a nested class, a private constructor or a call of `Instant.now()` in `core` is found only by reading the code.

## Tools

ArchUnit, which reads the compiled classes in ordinary unit tests. A rule that repeats what the compiler refuses is not written.

## Proof

- The tests of 02 pass unchanged.
- Each rule fails on a class that breaks it.
