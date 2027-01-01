# 03 · ArchUnit

Level: junior. Status: not started.

## Change

The rules of the architecture that neither the types nor the modules can enforce are checked by tests. The application behaves as before.

## Why

In 02 a nested class, a private constructor or a call of `Instant.now()` in `core` is found only by reading the code.

## Tools

ArchUnit, which reads the compiled classes in ordinary unit tests. A rule that repeats what the compiler refuses is not written.

## Proof

- The tests of 02 pass unchanged.
- Each rule fails on a class that breaks it.
