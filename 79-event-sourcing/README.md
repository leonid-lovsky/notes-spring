# 79 · Event Sourcing

Level: architect. Status: not started.

## Change

Notes are stored as a sequence of events, and the current state is derived from them.

## Why

In 78 the history of 10 keeps the versions of the text next to the current state: the two are written separately, and what else happened to a note, such as sharing or a transfer, is not in it.

## Tools

An event store written for the stage on the existing storage.

## Proof

- The acceptance tests pass.
- The state of a note at any earlier moment is restored.
