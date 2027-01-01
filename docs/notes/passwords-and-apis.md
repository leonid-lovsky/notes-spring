# Passwords and APIs

This note explains why the password of a user never passes through an API, what is passed instead, how the API of the application is prepared while only its pages exist, and what the rule changes in the plan. It also records the course of the reasoning, so that the work can be resumed without the discussion that led to it.

State on 15 December 2026: the rule is the goal, and the first version of the REST API departs from it on purpose: it accepts the username and the password with every request, as the next section describes. When and how the password leaves the API is to be decided later. On 1 January 2027 the author widened the exception for the minimum viable product: a user signs up and changes the password through the API as well, and the questions of security are taken up after it.

## The temporary exception: HTTP Basic

The REST API is built early, so that its problems are seen while there is little code, and it starts with HTTP Basic (RFC 7617): the client sends the username and the password in the header `Authorization` of every request. OAuth 2.0, JWT and similar technologies are left out for now, so that the API itself is learned first and the tokens afterwards. The services do not know how a user was recognised, so replacing Basic with tokens changes the security of the API and not its functions.

The exception is narrow:

- it concerns the REST API only: the header of every request and, since 1 January 2027, the body of a sign-up and of a change of the password. No answer has a field for a password or its hash, and it passes neither between services nor through a broker;
- until 1 January 2027 sign-up and a change of the password were to stay on the pages. With Basic every client holds the password anyway, so a body adds little to what a client can record; what it adds is one more place in which a log or an error could show it, so the models of these requests hide it in `toString`, as `Password` does;
- the API has a security chain of its own for `/api/**`, with HTTP Basic, without a session, and answering `401` rather than redirecting to `/login`. The pages keep their form, their session and the CSRF protection;
- Basic encodes the password and does not encrypt it, so it is used on the own computer or over HTTPS only;
- the header `Authorization` is never written to a log.

What it costs, and why it does not stay:

- every client holds the password, with the consequences listed under "Why" below;
- access cannot be taken from one client only: the password has to be changed for all;
- a second factor and passkeys do not work with it;
- BCrypt is slow on purpose, and the password is checked at every request, so each call pays for it. How much is to be measured.

To be reconsidered, at the latest before a client that is not the project's own uses the API and before the API is reachable from the internet: the safer ways are described under "What is passed instead" and "What the standards define for the API", and the plan brings tokens in 46.

## The rule

This is the goal, from which only the exception above departs.

The password of a user is never passed through an API, neither a public nor an internal one, without exceptions. It is typed on the sign-up or sign-in page of the one who keeps it, goes to that server and becomes a hash; further on only tokens and identifiers move through the system.

"An API" means REST, GraphQL and gRPC, calls between services, and messages of a broker. A call inside one program, such as `CreateUserService.create(username, password)`, is not one: the password does not leave the process. Secrets of a program, such as the password of the database or the secret of a service, are not passwords of a user and are kept in the configuration of the environment.

## Why

The question is not the transport: over HTTPS a password in a JSON body travels as safely as in a form. The question is through whose hands it passes. The project controls its own page and does not control the program that calls the API.

- A client application can record the password, also without ill intent: in a log, in a crash report, in analytics, in the storage of the device or through a library that nobody checked. The server cannot see it, because an honest request and a recorded one look alike.
- A password opens the whole account until it is changed, and other sites too when it is used there; access cannot be taken from one application only. A token opens what it allows, until it expires or is revoked.
- A second factor and passkeys do not fit a password sent by an application.
- What does not exist cannot be opened by mistake. An exception for own clients would have to be guarded in every setting and every stage, and an address meant for own clients can be called by anyone.
- The same holds for internal needs, even more so: a call between services passes a gateway, logs and traces, and a message of a broker may be stored for weeks.

The standards and the practice agree:

- RFC 9700, "Best Current Practice for OAuth 2.0 Security", section 2.4: the password grant "MUST NOT be used", because it "insecurely exposes the credentials of the resource owner to the client", "even if the client is benign".
- The documentation of the REST API of GitHub: "Authentication with username and password is not supported."
- RFC 8252, "OAuth 2.0 for Native Apps": a page of sign-in in a window embedded in an application has the drawback of "the host app being able to copy user credentials and cookies", so an application opens it in the browser.

Many examples on the internet send a password to a REST API because this needs no authorization server and is easy to show; many of them silently assume that the client and the server belong to one owner. The common variant that sends the password to `/login` and gets a JWT back does not solve the problem, because the password still passes through the application.

## Own applications

The mobile application of a bank asks for the password in its own window, which seems to contradict the rule. The difference is not REST but the owner of the client: the bank writes both the application and the server, while nobody knows who wrote a third-party client. The published standards still do not make an exception for an own application:

- RFC 8252, section 5: "native apps MUST use an external user-agent to perform OAuth authorization requests", so a mobile application opens the sign-in in the browser; section 8.12 adds that a window embedded in an application violates "the principle of least privilege" even when the application belongs to the same party as the authorization server.
- RFC 9700, section 2.4, forbids the exchange of a password for a token, "even if the client is benign".
- "OAuth 2.0 for First-Party Applications" is written for this very case: an own application shows the sign-in itself and talks to a separate endpoint of the authorization server, not to the API of the data, and the server must verify that the application is its own. On 13 December 2026 it is a draft of the IETF, version 04, and not a standard.

The project follows the published standards: the mobile client of 58 signs in through the browser, and the draft is not used while it is a draft.

## What is passed instead

| Need | What is passed |
|---|---|
| an application acts for a user | a token of the user, obtained after the sign-in on the page of the authorization server |
| a service acts for a user at another service | the token of the user |
| a service acts on its own | a token of its own (client credentials) |
| other services learn of a new user | an event with the identifier, with neither the password nor its hash |
| an account in Keycloak | the sign-up on the page of Keycloak |

Sign-in through Google or GitHub works the same way: the application opens the page of the provider, the user types the password there, and the application gets a one-time code and exchanges it for a token. Two roles must not be confused:

- The application in the place of Google: a third-party application asks for the notes of a user, the user signs in on the page of this project, and the third-party application gets a token. The public API needs this role.
- The application as a client of Google: the button "Sign in with Google". It is convenient for the user but does not replace the first role, because a token of Google opens the services of Google and not the notes.

Together: Google or the own page → the own authorization server → its token → the API. There may be any number of ways to sign in, while the API knows one kind of token.

## Sign-up, sign-in and sign-out

| Action | On the pages | In the API |
|---|---|---|
| sign-up | a form | none: an account is created on the page, later on that of the identity provider |
| sign-in | a form and a session | none: every request carries a token |
| sign-out | the end of the session | none: the access of an application ends when its token expires or is revoked, and a self-contained JWT may live until it expires |

The server-rendered pages of these actions are therefore the right place of a password and not a temporary solution. They stay needed with the API, because this is where an application sends the user to sign in.

## Preparing for the API while there are only pages

An API is prepared for through the boundaries, not through code written in advance. The code of `01-monolith` was read with this question on 12 December 2026:

- Ready: the services know nothing of forms; they take a `Username` and a `Password`, which are always valid, so an API cannot pass the rules by; a taken username is an exception of its own; a user and a note have a `uuid` to show outside instead of the key of the database.
- To watch: `CreateUserService.create` returns the entity `User`, which since 25 December 2026 holds no hash of the password, but an interface still writes no entity into an answer; `UsernameTakenException` holds the username only inside an English sentence, while a client needs a code and the value; the security of the pages — CSRF, the session, the redirect to `/login` — does not suit an API, which needs a chain of its own that answers `401`.

The difference between the public API and the model of a page, on a note:

| | Public API | Model of the page |
|---|---|---|
| text | the Markdown source | ready to be shown |
| date | `2026-12-12T14:10:00Z` | in the format of the user's language |
| actions | none, only the role | "Edit", "Delete" |
| title, messages, labels | none | present |
| error | a status and a code | a text at the field |

The test: a field that has a meaning only on a screen of the project does not belong in the public API. The representations for own and third-party clients are described in [model-driven-ui.md](model-driven-ui.md).

## What the standards define for the API

- The client gets a token through the authorization code grant with PKCE, after the user has signed in on the page of the authorization server.
- The token travels in the header `Authorization: Bearer` (RFC 6750).
- A request without a valid token gets `401` with the header `WWW-Authenticate` (RFC 9110), not a redirect to `/login`.
- Errors are Problem Details (RFC 9457).

An API that accepts the session of the pages was considered as a way to have the API before the tokens, because the password stays out of it as well. The standards do not forbid it, but a cookie suits only the own pages in a browser and needs the CSRF protection for every change, so it would not be an API for clients of every kind, and tokens would replace it later. It is rejected.

## Keeping the rule once the API accepts tokens

- The models of requests and answers have no field for a password.
- Once the API accepts tokens, its security chain has neither HTTP Basic nor form login.
- From then on a test proves that a request with a correct username and password in HTTP Basic gets `401`, so enabling it again "for convenience" is noticed at once.

The limit of the protection: a program can still ask a person for the password and send it to the sign-in page as if it were a browser. A second factor and passkeys make this less useful. The lawful way never needs a password, so an application that asks for one is suspicious by that alone.

## What follows for the plan

- 01 brings the REST API with HTTP Basic, as the exception allows; what remains of 22 is open.
- 24 gives the acceptance tests the username and the password of a test user, which suits HTTP Basic.
- 46 replaces HTTP Basic with tokens, the single change of the authentication method of the API. `acceptance-tests/README.md` obtains a token with the password grant, which RFC 9700 forbids and Spring Security 7 has removed, so the tests need another way from 46 on.

Open:

1. When the password leaves the API: with the authorization server in 46 or earlier. An earlier option is Spring Authorization Server inside the application itself, moved out into `auth-server` in 46.
2. How the acceptance tests get the token of a user: by signing in through the page as a person does, or by receiving a ready token from outside.

Personal access tokens, which a user creates on a page and gives to a client, as GitHub offers, are an alternative to the authorization server. They keep the password out of the API too, and the client sends them as simply as a password, but their storage, page and revocation would be code of the project that OAuth 2.0 later replaces.

## The course of the reasoning

1. The user asked whether the REST API should be built at once, to have something against which the data of the public API and the models of the pages can be told apart. The assistant advised against it in 01, because there are no notes to serve yet, and proposed an earlier place in the plan.
2. The user pointed out that sign-in, sign-up and sign-out should already be prepared for a public API, one of the most important parts of a public application. The code was read with this question; the findings are above.
3. The user asked whether third-party applications should be kept from using passwords although many examples do so. The sources confirmed it. The assistant at first wanted to keep HTTP Basic for own clients and tests until 46.
4. The user decided that the API gets no passwords at all. The assistant named the contradictions with the plan.
5. The user noted that sign-in through Google or GitHub never lets an application see the password, and that a client application may record it; that leaving passwords out also prevents opening them to third parties by accident.
6. The user extended the rule to every API and to internal needs. No objection was left, and the rule holds without exceptions.
7. The user returned to the REST API in 01, to tell the kinds of representation apart on an example, and pointed at the applications of banks, in which a user does type the password. The assistant separated the two questions, the owner of the client and the place of the API, and proposed an API with the session of the pages as a stage right after 01.
8. The user chose to follow the existing standards. The rule therefore stays without exceptions, also for an own mobile application, the API waits for tokens, and the assistant changed its proposal of the order to the one above. The user has not decided on the order.
9. On 15 December 2026 the user decided to build the REST API early, in order to meet its problems at once, and to pass the password with every request for now, aware of the rule and of the risk of a leak. Safer ways are considered later.
