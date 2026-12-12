# 11 · Link Editing

Level: junior. Status: not started.

## Change

The owner of a note chooses what its link allows to everyone who has it: only reading, which is the default, or reading and editing, without sign-in. If the link only reads, the note is edited by its owner and by the users whose role allows it.

## Why

In 10 a link only reads, so everyone who is to edit a note needs an account and a role. The step comes after the history, because a text erased by an unknown visitor can now be restored.

## Tools

A setting of the link, added by a Flyway migration, and the check in the service: of the role of the user and the link that was used, the wider access applies. A change made without sign-in is kept in the history as made through the link, without an author.

## Proof

- The page tests pass.
- A visitor without an account edits a note only if its link allows it.
- After the link is revoked only the owner and the users with a role open the note.
- The holder of a link sees neither the history nor the list of users, and cannot give access or delete the note.
