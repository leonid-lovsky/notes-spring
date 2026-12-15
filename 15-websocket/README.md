# 15 · WebSocket

Level: junior. Status: not started.

## Change

Users who have a note open see who else has it open and who is editing it, and a saved change appears on their pages at once, also on the other devices of the user who made it. Presence is counted by open pages rather than by users, so a user also sees that the note is open on another device of their own. The text appears after a save, not while it is typed; that comes in 51. An editor with unsaved text is the exception: the arriving change must not erase what was typed there.

## Why

In 14 the server can only push to the browser, so an editor learns that someone else is working on the same note only at the save, when the note has already changed.

## Tools

Spring WebSocket with STOMP messaging: `@MessageMapping`, `SimpMessagingTemplate` and the simple broker in memory, secured by the message security of Spring Security; a STOMP client in the browser. The check of the version from 01 stays the guard of the data.

## Open questions

Decided when the stage starts:

- What an open editor does when the note is saved in another one. An editor without unsaved text can take the new text and its version at once. For an editor with unsaved text the options are:
    1. The typed text stays, and a message says at once that the note has changed since it was opened and offers to show the new text. The editor keeps its old version, so a save still finds that the note has changed and loses neither text, as decided in 10, and the user is never asked to merge the texts. Recommended: nothing is lost without notice, and the user learns about the difference before the save.
    2. The new text always replaces the typed one, which is simple but loses the input.
    3. The two texts are merged automatically, which still needs a decision of the user when both changed the same place, and anticipates 51.
- What an open editor does when the note is deleted or the access to it is revoked. Nothing can be saved any more; recommended is a message, with the typed text kept on the page so that it can be copied.

## Proof

- The page tests pass.
- A second user sees that a note is being edited and receives the saved text without a reload.
- A saved change does not erase the unsaved text of another open editor.
- A user who closes their last open page of the note disappears from its users.
- A change saved in one session of a user appears in another session of the same user without a reload.
