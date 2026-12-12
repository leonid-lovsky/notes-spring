# 10 · Note History

Level: junior. Status: not started.

## Change

Every saved change of a note is kept as a version with its time and author. The owner and the users with the role of an editor see the list of its versions, open any of them and restore it; restoring creates a new version and erases none.

## Why

In 09 nobody overwrites a newer change unnoticed, but an editor can still erase the text of a note, and the previous text is lost.

## Tools

Spring Data Envers, checked when the stage starts: Hibernate writes the versions into tables of their own, which a Flyway migration creates. A hand-written table of versions is the alternative: it needs more code but does not depend on Jakarta Persistence, which matters for MongoDB in 76.

The author of a version may be absent, because 11 allows changes without sign-in. A user who may only read the note, and the holder of a link whatever it allows, do not see the history, because an older version may hold text that the owner removed before sharing the note.

## Proof

- The page tests pass.
- Every version shows its text, time and author, and a restored version becomes the newest one.
- A user with read access and the holder of a link get no version.
