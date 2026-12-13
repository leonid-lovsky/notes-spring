# 41 · Spring Authorization Server

Level: middle. Status: not started.

## Change

Authentication moves to OAuth 2.0 / OpenID Connect: `auth-server` takes over the users and the sign-up form, the API becomes a Resource Server and the pages an OAuth2 Client. The check of the password moves to `auth-server` together with the `UserDetailsService`, while the pages of `notes` keep their session, now with the user that the identity provider confirmed. This is the only change of the authentication method in the project.

To be revised: the API accepts only tokens from its first day, so the authorization server has to appear before 17, and this stage may become its move out of the application into `auth-server`. The decision is open, as described in [docs/notes/passwords-and-apis.md](../docs/notes/passwords-and-apis.md). Also open is how `notes` keeps the usernames of other users, which sharing needs and a token does not give, as described in [docs/notes/user-data.md](../docs/notes/user-data.md).

## Why

In 40 the application checks passwords itself, and every API request carries one.

## Tools

Spring Authorization Server, Spring Security OAuth2 Resource Server and Client.

## Proof

- The acceptance tests pass with tokens, and the pages sign in through `auth-server`.
