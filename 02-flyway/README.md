# 02 · Flyway

Level: junior. Status: not started.

## Change

The schema is managed by versioned migrations, one set for every DBMS.

## Why

Since 01 the schema scripts cannot change a database that already holds data, and nearly every later stage changes the schema, beginning with the roles on a note in 08. In 01 such a change means that the tables are dropped by hand. The migrations come first, so that no stage after 01 has to do so.

## Tools

Flyway through Spring Boot auto-configuration. Each function keeps its migrations beside its table, in `user/database` and `note/database`, one set for every DBMS; how the versions of two functions are numbered is to be decided.

## Proof

- The page tests pass.
- A migration changes an existing database without losing data, in every DBMS.
