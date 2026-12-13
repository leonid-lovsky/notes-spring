# 09 · Optimistic Locking

Level: junior. Status: not started.

## Change

A note that has changed since it was opened cannot be saved over that change, whether another user or the same user on another device made it: the save is refused, and the editor sees the current text next to the text they typed.

Whether this step moves into 01, where editing begins, is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md); this stage would then be removed.

## Why

In 08 two editors of a shared note overwrite each other's changes without notice, and the change saved first is lost. The same happens to one user who has the note open on two devices.

## Tools

A version attribute with `@Version` of Jakarta Persistence, a new column added by a Flyway migration, the version as a hidden field of the edit form, and `ObjectOptimisticLockingFailureException` shown as a message on the form.

`@Version` alone catches only transactions that overlap. The page is opened and saved in different requests, and Hibernate checks the version that it has just read rather than the one from the form, so the version from the form also has to be compared with the current one; how is decided when the stage starts. The message says that the note has changed since it was opened and does not name another user as the cause, because the change may be the user's own.

## Proof

- The page tests pass.
- Of two edits started from the same version, the second save is refused and the first change survives, against every DBMS; the same holds when one user makes both edits in two sessions.
