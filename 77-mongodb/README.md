# 77 · MongoDB

Level: architect. Status: not started.

## Change

A second adapter of the storage port runs on MongoDB.

It is decided that MongoDB is supported already in 01, so what remains of this stage is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md); the text below describes the previous plan.

## Why

In 76 the port is tested only on relational stores.

## Tools

Spring Data MongoDB. The adapter has documents and repositories of its own, and the store is chosen at the start by configuration, as [docs/notes/one-application-several-stores.md](../docs/notes/one-application-several-stores.md) describes; a change of the store while the application runs is not planned, because the data would stay in the old one.

The behaviour has to stay the same although the annotations differ, as [docs/notes/data-annotations.md](../docs/notes/data-annotations.md) describes:

- the documents use `@Id`, `@Version` and `@Transient` of Spring Data, because those of Jakarta Persistence are ignored;
- a version of the type `Long` makes `save` report a taken identifier instead of overwriting the document;
- a text that has not changed is not saved, because MongoDB would increase the version and make the other open pages outdated;
- constraints are checked only with a `ValidatingEntityCallback`, unique values need an index, and transactions a `MongoTransactionManager`.

## Proof

- The acceptance tests pass.
- The contract test of 76 passes on MongoDB unchanged.
