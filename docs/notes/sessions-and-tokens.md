# Sessions and tokens

After sign-in every following request has to show who sends it. There are two ways: the server remembers the user in a session, or the client sends proof of the user with every request. This note describes both and where each fits; the decisions stay in the stage `README.md` files.

## Session

A session is state on the server. After sign-in the server stores the user in an `HttpSession` and gives the browser only its identifier in a cookie, `JSESSIONID` for a servlet container. The browser sends the cookie with every request, and the server finds the user by it. Spring Security keeps the `SecurityContext` in the session, so form login works this way.

The session suits the pages of a browser: the browser keeps and sends cookies by itself, the identifier reveals nothing, and sign-out simply removes the session on the server. Its limits come from the same facts:

- State on one server. A second instance does not know the session of the first, so several instances need sticky routing or a shared store — Spring Session with Redis in 34.
- Cookies belong to a browser and a domain. A mobile client, another service or a script has no cookie jar of a browser, and a single-page application on another domain meets the rules of cross-origin requests.
- Cross-site request forgery. A browser attaches the cookie to a request that another site makes, so pages with a session need CSRF protection, which Spring Security turns on by default.
- An API is expected to be stateless: every request of REST carries everything needed to serve it, so any instance can answer it and nothing has to be cleaned up.

## Remember-me

A session is short: Spring Boot ends it after 30 minutes without a request by default (`server.servlet.session.timeout`), and the browser forgets its cookie when it is closed. Remember-me lets a user come back later without the password. Spring Security provides two ways, both with a second, long-lived cookie from which the server starts a new session, valid for 14 days by default (7.2.0, from the sources), and Spring Session a third one:

| | Signed cookie | Token in the database | Long session |
|---|---|---|---|
| Class | `TokenBasedRememberMeServices` | `PersistentTokenBasedRememberMeServices` | `SpringSessionRememberMeServices` |
| In the cookie | the username of the `UserDetails`, the expiry and a signature that includes the hash of the password | a random series and a random token | the identifier of the session |
| Storage | none | the table `persistent_logins` | the store of the sessions |
| Revoking one device | impossible | possible | possible |
| A new password | makes every cookie invalid | the application removes the tokens | the application ends the sessions |
| A stolen cookie | "usable from any user agent until such time as the token expires" | the token changes at every use, so a second use of an old one reveals the theft, and all tokens of the user are removed | usable while the session lives |

The first two require a `UserDetailsService` and pass it the value of `UserDetails.getUsername()`. In this project it is the UUID, which the search by the username does not find: the signed cookie would fail already at sign-in, where the service is asked for the hash that has just been erased, and the token in the database at the first return of the user. The third one keeps the user in the session and looks nobody up.

Whether the project offers remember-me is an open question of `01-monolith`. From 42 it is a matter of the identity provider, which keeps the sign-in of the user, and a mobile client uses a refresh token for the same purpose.

Whichever way is chosen, the user switches it on, the cookie is `HttpOnly` and `Secure`, sign-out removes it, and a change of the password or the deletion of the account asks for the password again.

## Tokens and credentials in every request

The client sends proof of the user with each request in the `Authorization` header, and the server keeps no state between requests.

- HTTP Basic, defined in RFC 7617, sends the username and password with every request in the header `Authorization: Basic dXNlcjpzZWNyZXQ=`, where the value is `user:secret` encoded in Base64. A request without the header gets `401 Unauthorized` with `WWW-Authenticate: Basic`, to which a browser answers with its own dialog for the name and the password, and a client such as curl sends them with `-u user:secret`. It needs neither a form nor a session and is simple and standard, but Base64 is an encoding rather than encryption and the password travels each time, so it needs TLS. The client sees the password, which the project accepts only as a temporary exception for the first version of its REST API, as explained in [passwords-and-apis.md](passwords-and-apis.md).
- A bearer token, usually a JWT issued by an identity provider, carries the user, the scopes and the expiry, signed by the provider, so the server checks it without a database. It cannot be revoked before it expires without extra state, so its lifetime is short and a refresh token gets a new one. The Resource Server of 42 accepts such tokens.

Tokens suit APIs, mobile clients and calls between services; they do not suit storage in a browser page as well as a cookie does, which is why the browser usually keeps a session with a backend that holds the tokens — the token relay of the gateway in 49.

## In the project

The pages sign in with a form and keep a session from 01; the REST API has its own stateless security, with HTTP Basic for now and bearer tokens later, as described in [passwords-and-apis.md](passwords-and-apis.md); the session moves to Redis in 34, when there are two instances. Each interface finds out who the user is in its own way and passes the application's user to the services.

## Sources

- [Remember-Me Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/rememberme.html), Spring Security 7.2.0 reference
- [Spring Security Integration](https://docs.spring.io/spring-session/reference/spring-security.html), Spring Session 4.2.0 reference
