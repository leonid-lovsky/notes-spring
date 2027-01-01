# 09 · In-App Notifications

Level: junior. Status: not started.

## Change

A user is notified on the pages of the application — a list of notifications and the number of unread ones — when a note is shared with them or their role changes.

## Why

In 08 a user learns about a shared note only by finding it.

## Tools

Spring application events with `@TransactionalEventListener`: the module `note` publishes an event and knows nothing about the notifications, which are a module of their own. `@ApplicationModuleTest` of Spring Modulith starts one module with what it needs, and `Scenario` checks which event it publishes and what follows from one.

A listener that waits for the commit is called only if there is a transaction, and MongoDB has transactions only as a replica set, so its server is started as one from this stage on.

## Proof

- The page tests pass, and the modules are still separate.
- The module of the notifications passes its test without the module of the notes.
- A failed notification does not roll back the sharing; the lost notification is the gap that 10 closes.
