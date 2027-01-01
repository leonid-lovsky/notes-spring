# 56 · Offline Editing

Level: senior. Status: not started.

## Change

Notes can be read, created and edited without a connection, and the changes are sent when it returns.

## Why

In 55 nothing but the page about the missing connection of 33 works without a network.

## Tools

The service worker of 33, a store of the browser for the notes and the changes that have not been sent, and Yjs of 55, which merges changes made without a network.

The stage follows the single-page application of 54, because a page built on the server cannot be built without it, and 55, because a change sent much later easily meets a newer one, even with a single user.

To be designed when the stage starts: how the notes kept on a device are removed at sign-out, and what happens to changes that have not been sent by then.

## Proof

- The acceptance tests pass.
- A note created and a note edited without a connection reach the server after it returns.
- A note edited without a connection and changed on another device meanwhile keeps both changes.
