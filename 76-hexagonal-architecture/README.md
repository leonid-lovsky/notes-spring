# 76 · Hexagonal Architecture

Level: architect. Status: not started.

## Change

A storage port separates the domain from the persistence technology.

## Why

Delivery to foreign infrastructure may require a store that JPA does not cover. Until this stage the entities of Jakarta Persistence are the model of the domain, so the domain carries the mapping and a row read from the database is filled without the constructors and without the constraints of the model.

## Tools

A storage port with one contract test. The domain has no annotations of a store; the mapped classes and the repositories belong to the adapter, because one annotated class cannot serve JPA and MongoDB alike, as [docs/notes/one-application-several-stores.md](../docs/notes/one-application-several-stores.md) shows.

## Proof

- The acceptance tests pass.
- The contract test passes on PostgreSQL and MySQL.
