# 02 · Spring Modulith

Level: junior. Status: not started.

## Change

A test verifies the boundaries of the modules, and the diagrams of the modules are drawn from the code. The application behaves as before.

## Why

In 01 Gradle keeps the boundaries between its modules, but nothing shows how the functions of the application depend on each other, and nothing checks it inside one Gradle module.

## Tools

Spring Modulith, only in the tests: `ApplicationModules.verify()` and `Documenter`. A class in the tests says which packages of a function are open to the others, so `core` does not depend on Spring Modulith. What was tried is in [docs/notes/spring-modulith.md](../docs/notes/spring-modulith.md).

## Proof

- The tests of 01 pass unchanged.
- The verification passes in every starting point and fails when a module reaches into the inside of another one.
