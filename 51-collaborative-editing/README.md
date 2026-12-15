# 51 · Collaborative Editing

Level: senior. Status: not started.

## Change

A note open in several editors is typed in all of them at the same time: each shows the changes of the others while they are typed, and the changes merge character by character without conflicts. An editor here is an open page rather than a user, so two cases are equal:

- several users type in a shared note;
- one user types in a note on several devices, also when the note is not shared.

## Why

In 50 a note is edited in one place at a time: the other open pages show a change only after it is saved, and two texts typed in parallel are not merged, even for the same user on two devices: both are kept, but only one of them is the text of the note.

## Tools

Yjs, a conflict-free replicated data type (CRDT), in the editor of the single-page application; the server relays the updates over the WebSocket endpoint of 15 through the gateway and stores the merged text of the note.

The check of the version from 01 cannot serve this, because it would find a newer version at almost every key; a lock would leave every device but one read-only; and sending the whole text would let the editors erase each other's input. A CRDT sends changes instead of the text and merges them in any order, also after a time without a network. It guarantees the same text everywhere, not its meaning: when one sentence is rewritten in two editors at once, parts of both versions may remain.

To be designed when the stage starts:

- the cursors and the list of editors, which tell the devices of one user apart;
- undo, which takes back only what was typed in the same editor;
- automatic saving in place of the button, together with the open questions of [ADR 0001](../docs/adr/0001-evolution-in-stages.md) about the history, the merged text and a save through the REST API.

The stage holds three steps of the order in ADR 0001: one user on several devices, several users within their access, and the cursors with undo. Whether each becomes a stage of its own is an open question there.

## Proof

- The acceptance tests pass.
- Two users who type at the same time see the changes of each other and end with the same text.
- The same holds for one user with a note that is not shared, open in two sessions.
- The note keeps the merged text after every editor is closed.
