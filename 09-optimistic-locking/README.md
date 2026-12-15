# 09 · Optimistic Locking

Level: junior. Status: not started.

## Change

A shared note that has changed since it was opened cannot be saved over that change, whether another user or the same user on another device made it.

The protection itself is built in 01, where editing begins: a save from an outdated page keeps the typed text as a new note. What remains for this stage is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md): it is removed, or it decides the answer for a shared note, because a copy made for an editor does not reach the owner of the note. Recommended there is a draft of the change, which only its author sees, while the note stays as it is.

## Why

From 06 on several users edit one note, and the answer of 01, a copy for the one who saves later, splits a shared note into notes of different owners.

## Tools

The version of a note with `@Version` of Jakarta Persistence and the version in the form, both from 01. The message says that the note has changed since it was opened and does not name another user as the cause, because the change may be the user's own.

## Proof

- The page tests pass.
- Of two edits started from the same version, the second save does not replace the first change, and neither text is lost, against every DBMS; the same holds when one user makes both edits in two sessions.
