# 44 · Multi-Factor Authentication

Level: middle. Status: not started.

## Change

`auth-server` asks for a second factor after the password.

## Why

In 43 a stolen password is enough.

## Tools

Multi-factor authentication of Spring Security.

The ways of the second factor — passkeys, TOTP, SMS and recovery codes — with their protection and their rules are compared in [docs/notes/identity-providers.md](../docs/notes/identity-providers.md). Of these Spring Security 7.2.0 provides only passkeys. Whether each way becomes a stage of its own is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Proof

- The acceptance tests pass.
- Sign-in without the second factor issues no token.
