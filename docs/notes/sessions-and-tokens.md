# Sessions and tokens

After sign-in every following request has to show who sends it. There are two ways: the server remembers the user in a session, or the client sends proof of the user with every request. This note describes both and where each fits; the decisions stay in the stage `README.md` files.

## Session

A session is state on the server. After sign-in the server stores the user in an `HttpSession` and gives the browser only its identifier in a cookie, `JSESSIONID` for a servlet container. The browser sends the cookie with every request, and the server finds the user by it. Spring Security keeps the `SecurityContext` in the session, so form login works this way.

The session suits the pages of a browser: the browser keeps and sends cookies by itself, the identifier reveals nothing, and sign-out simply removes the session on the server. Its limits come from the same facts:

- State on one server. A second instance does not know the session of the first, so several instances need sticky routing or a shared store — Spring Session with Redis in 28.
- Cookies belong to a browser and a domain. A mobile client, another service or a script has no cookie jar of a browser, and a single-page application on another domain meets the rules of cross-origin requests.
- Cross-site request forgery. A browser attaches the cookie to a request that another site makes, so pages with a session need CSRF protection, which Spring Security turns on by default.
- An API is expected to be stateless: every request of REST carries everything needed to serve it, so any instance can answer it and nothing has to be cleaned up.

## Tokens and credentials in every request

The client sends proof of the user with each request in the `Authorization` header, and the server keeps no state between requests.

- HTTP Basic, defined in RFC 7617, sends the username and password with every request in the header `Authorization: Basic dXNlcjpzZWNyZXQ=`, where the value is `user:secret` encoded in Base64. A request without the header gets `401 Unauthorized` with `WWW-Authenticate: Basic`, to which a browser answers with its own dialog for the name and the password, and a client such as curl sends them with `-u user:secret`. It needs neither a form nor a session and is simple and standard, but Base64 is an encoding rather than encryption and the password travels each time, so it needs TLS. The client sees the password, which the project does not allow for any API, as explained in [passwords-and-apis.md](passwords-and-apis.md).
- A bearer token, usually a JWT issued by an identity provider, carries the user, the scopes and the expiry, signed by the provider, so the server checks it without a database. It cannot be revoked before it expires without extra state, so its lifetime is short and a refresh token gets a new one. The Resource Server of 36 accepts such tokens.

Tokens suit APIs, mobile clients and calls between services; they do not suit storage in a browser page as well as a cookie does, which is why the browser usually keeps a session with a backend that holds the tokens — the token relay of the gateway in 43.

## In the project

The pages sign in with a form and keep a session from 01; the REST API has its own stateless security and accepts only bearer tokens, as decided in [passwords-and-apis.md](passwords-and-apis.md), which the plan of 12 and 36 does not reflect yet; the session moves to Redis in 28, when there are two instances. Each interface finds out who the user is in its own way and passes the application's user to the services.
