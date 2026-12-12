# 08 · Link Sharing

Level: junior. Status: not started.

## Change

The owner of a note creates a link that opens the note for reading to anyone who has it, without sign-in. Only the owner creates and revokes the link, at any time. A link never allows deleting the note or managing the access to it; what a link may allow beyond reading comes in 11.

## Why

In 07 a note can be shared only with a user who has an account.

## Tools

A random secret in the link, kept apart from the UUID of the note, so that revoking or replacing the link does not change the address of the note; `SecureRandom`; a chain of Spring Security that opens only the addresses of the links, while the service checks the secret.

## Proof

- The page tests pass.
- A visitor without an account reads the note through the link.
- A revoked link opens nothing, and the UUID of a note alone gives no access.
