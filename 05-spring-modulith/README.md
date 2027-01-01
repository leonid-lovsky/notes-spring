# 05 · Spring Modulith

Level: junior. Status: done on 1 January 2027 in [01](../01-monolith/README.md#order-of-work), as decided on 1 January 2027; what becomes of this directory is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Change

A test verifies the boundaries of the modules, and the diagrams of the modules are drawn from the code. The application behaves as before.

## Why

Gradle keeps the boundaries between its modules since 01, and the rules of 03 and 04 look at single classes, but nothing shows how the functions of the application depend on each other, and nothing checks it inside one Gradle module.

## Tools

Spring Modulith, only in the tests: `ApplicationModules.verify()` and `Documenter`. A class in the tests says which packages of a function are open to the others, so `core` does not depend on Spring Modulith. What was tried is in [docs/notes/spring-modulith.md](../docs/notes/spring-modulith.md).

## Proof

- The tests of 04 pass unchanged, and the rules of jMolecules run as a part of the verification.
- The verification passes in every starting point and fails when a module reaches into the inside of another one.

## To be considered

The author wants to try the tools of this family by the time of this stage. Those with a stage of their own come before it; the others are weighed when this stage starts, and none of them is decided. The comparison is in [docs/notes/spring-modulith.md](../docs/notes/spring-modulith.md#the-tools-before-it).

| Tool | What it does | Place or recommendation |
|---|---|---|
| Error Prone, NullAway | find mistakes, above all a wrong `null`, when the code is compiled | 02 |
| ArchUnit | checks the rules of the architecture in tests | 03 |
| jMolecules | names the concepts of domain-driven design | 04 |
| jMolecules for Byte Buddy | turns the classes of the model into classes of JPA and beans of Spring | a trial on a copy at most, because `core` is separate from the storage |
| jMolecules for Jackson | writes a value into JSON as a plain string | to be weighed with the REST API |
| PlantUML | draws diagrams from text | here: `Documenter` writes this format |
| Structurizr | draws the architecture from a model | only if the diagrams of Spring Modulith are not enough |
| jQAssistant | reads the code into a graph and checks rules on it, those of jMolecules included | little known; ArchUnit does the same here |
| JaCoCo, PIT | show what the tests cover and whether they notice a change of the code | once the tests are complete |
| SonarQube, PMD, SpotBugs | look for smells and mistakes in the code | SonarQube alone, with the pipelines |
| Checkstyle, Spotless | check and correct the form of the code | one of them, in a stage that has no place yet |
| OpenRewrite | changes the code for a new version of a library | with a new version of Spring Boot |
| Lombok, MapStruct | generate code | not recommended: records and plain conversions are enough |
