# 10 · Event Publication Registry

Level: junior. Status: not started.

## Change

A notification that could not be created is not lost: its event is kept and delivered again until the listener succeeds.

## Why

In 09 a failed notification is lost, and so is one whose application stops between the commit and the listener.

## Tools

The event publication registry of Spring Modulith, which writes every event for a listener in the transaction of the change, with the starter for JPA, JDBC or MongoDB in the module of each storage, and `@ApplicationModuleListener`. The table of the registry is created by a Flyway migration.

## Proof

- The page tests pass.
- With every storage a notification that failed is delivered after a restart.
- A notification delivered twice is shown once.
