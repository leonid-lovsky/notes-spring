# 76 · Hexagonal Architecture

Level: architect. Status: not started.

## Change

A storage port separates the domain from the persistence technology.

## Why

Delivery to foreign infrastructure may require a store that JPA does not cover. It is decided that the domain is separated from Jakarta Persistence already in 01, so what remains of this stage is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Tools

A storage port with one contract test. The domain has no annotations of a store; the mapped classes and the repositories belong to the adapter, because one annotated class cannot serve JPA and MongoDB alike, as [docs/notes/one-application-several-stores.md](../docs/notes/one-application-several-stores.md) shows.

## Proof

- The acceptance tests pass.
- The contract test passes on PostgreSQL and MySQL.
