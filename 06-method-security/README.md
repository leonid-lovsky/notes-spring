# 06 · Method Security

Level: junior. Status: not started.

## Change

A note is shared with other users in a role: a viewer reads it, an editor reads and edits it. A user has at most one role on a note. The owner is not such a role but a field of the note, so a note always has exactly one owner, and only the owner deletes the note. In this stage only the owner shares it and revokes the access.

## Why

In 05 users cannot work on a note together.

## Tools

Spring Security method security with `@PreAuthorize`.

## Proof

- The page tests pass.
- Every role can do exactly what it allows.
