# 10 · Note History

Level: junior. Status: not started.

## Change

Every saved change of a note is kept as a version with its time and author. The owner and the users with the role of an editor see the list of its versions, open any of them and restore it; restoring creates a new version and erases none.

## Why

Since 01 nobody overwrites a newer change unnoticed, but an editor can still erase the text of a note, and the previous text is lost.

## Tools

Spring Data Envers, checked when the stage starts: Hibernate writes the versions into tables of their own, which a Flyway migration creates. `@Audited` of Hibernate 7.4 does the same without Envers but is still marked as incubating, as [docs/notes/versions-and-timestamps.md](../docs/notes/versions-and-timestamps.md) describes. A hand-written table of versions is the alternative: it needs more code but does not depend on Jakarta Persistence, which matters for MongoDB in 77.

The author of a version may be absent, because 11 allows changes without sign-in. A user who may only read the note, and the holder of a link whatever it allows, do not see the history, because an older version may hold text that the owner removed before sharing the note.

The client that made a change is recorded next to the author, under the rules of [ADR 0001](../docs/adr/0001-evolution-in-stages.md), and is shown only to the user whose client it is. The choice of the tool is also weighed by the record of changes of all other data, which Envers could serve and a table of the versions of a note could not.

## Open questions

Decided when the stage starts:

- Whether a save from an outdated page of a private note stays in the same note, with the replaced text in the history and a way to restore it in one press, instead of becoming a new note as in 01. It is the intended behaviour of [ADR 0001](../docs/adr/0001-evolution-in-stages.md) and is confirmed by trying it.

## Proof

- The page tests pass.
- Every version shows its text, time and author, and a restored version becomes the newest one.
- A user with read access and the holder of a link get no version.
