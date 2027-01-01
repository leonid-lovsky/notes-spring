# 22 · REST API

Level: junior. Status: its step is built in [01](../01-monolith/README.md#order-of-work), as decided on 1 January 2027; what becomes of this directory is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Change

Every function of the pages, the live feed included, is also available through a JSON REST API.

It is decided that the REST API begins already in 01, so what remains of this stage is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md); the text below describes the previous plan.

The API uses HTTP Basic for now: the username and the password come with every request. It is a temporary exception from the rule that the password of a user never passes through an API; its limits and the safer ways are described in [docs/notes/passwords-and-apis.md](../docs/notes/passwords-and-apis.md).

## Why

In 21 only a browser can use the application.

## Tools

`@RestController` with records, a second `SecurityFilterChain` for `/api/**` with HTTP Basic and without a session. The API has controllers of its own next to those of the pages, over the same services: `NoteController` keeps serving the pages under `/notes`, and `NoteRESTController` serves the API under `/api/notes`, so the bean names and the mappings do not collide. The version of a note from 01 is its `ETag`, and a change requires `If-Match` (RFC 9110), so a change over a newer one is refused with `412 Precondition Failed`.

## Proof

- The page tests pass.
- Every function of the pages works through the API.
