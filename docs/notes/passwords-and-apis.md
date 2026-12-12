# Passwords and APIs

This note explains why the password of a user never passes through an API, what is passed instead, how the API of the application is prepared while only its pages exist, and what the rule changes in the plan. It also records the course of the reasoning, so that the work can be resumed without the discussion that led to it.

State on 12 December 2026: the rule is decided. The order of the stages that follows from it is not, and the stages that contradict the rule are listed below.

## The rule

The password of a user is never passed through an API, neither a public nor an internal one, without exceptions. It is typed on the sign-up or sign-in page of the one who keeps it, goes to that server and becomes a hash; further on only tokens and identifiers move through the system.

"An API" means REST, GraphQL and gRPC, calls between services, and messages of a broker. A call inside one program, such as `UserService.create(username, password)`, is not one: the password does not leave the process. Secrets of a program, such as the password of the database or the secret of a service, are not passwords of a user and are kept in the configuration of the environment.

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

- Ready: the services take plain values and know nothing of forms; they check `@Username` and `@Password` themselves, so an API cannot pass the rules by; a taken username is an exception of its own; a user and a note have a `uuid` to show outside instead of the key of the database.
- To watch: `UserService.create` returns the entity `User`, which holds the hash of the password, so no interface may write an entity into an answer; `UsernameTakenException` holds the username only inside an English sentence, while a client needs a code and the value; the security of the pages — CSRF, the session, the redirect to `/login` — does not suit an API, which needs a chain of its own that answers `401`.

The difference between the public API and the model of a page, on a note:

| | Public API | Model of the page |
|---|---|---|
| text | the Markdown source | ready to be shown |
| date | `2026-12-12T14:10:00Z` | in the format of the user's language |
| actions | none, only the role | "Edit", "Delete" |
| title, messages, labels | none | present |
| error | a status and a code | a text at the field |

The test: a field that has a meaning only on a screen of the project does not belong in the public API. The representations for own and third-party clients are described in [model-driven-ui.md](model-driven-ui.md).

## Keeping the rule once the API exists

- The models of requests and answers have no field for a password.
- The API has a security chain of its own that accepts only tokens, without HTTP Basic and form login.
- A test proves that a request with a correct username and password in HTTP Basic gets `401`, so enabling it later "for convenience" is noticed at once.

The limit of the protection: a program can still ask a person for the password and send it to the sign-in page as if it were a browser. A second factor and passkeys make this less useful. The lawful way never needs a password, so an application that asks for one is suspicious by that alone.

## What contradicts the rule in the plan

- 12 brings the REST API with HTTP Basic, which sends the username and the password with every request.
- 14 gives the acceptance tests the username and the password of a test user, and `acceptance-tests/README.md` obtains a token with the password grant, which RFC 9700 forbids and Spring Security 7 has removed.
- 36 is described as the single change of the authentication method of the API; with tokens from the start there is nothing to change.

Open, to be decided in this order:

1. Where the authorization server and the REST API stand. The authorization server has to come before the API. Recommended: Spring Authorization Server first inside the application itself, moved out into `auth-server` in 36. The price is OAuth 2.0 already at the junior level. Before the rule was decided, the assistant proposed the REST API right after 03, earlier than 12, because it is a basic skill, a second client shows early whether something of the pages has leaked into the services, after 02 the API and the page show different forms of a text, and after 03 the shape of a list is known; this proposal has to be weighed again, since a difficult stage now stands before the API.
2. How the acceptance tests get the token of a user: by signing in through the page as a person does, or by receiving a ready token from outside.

Personal access tokens, which a user creates on a page and gives to a client, as GitHub offers, are an alternative to the authorization server. They keep the password out of the API too, but their storage, page and revocation would be code of the project that OAuth 2.0 later replaces, so they are not recommended.

## The course of the reasoning

1. The user asked whether the REST API should be built at once, to have something against which the data of the public API and the models of the pages can be told apart. The assistant advised against it in 01, because there are no notes to serve yet, and proposed an earlier place in the plan.
2. The user pointed out that sign-in, sign-up and sign-out should already be prepared for a public API, one of the most important parts of a public application. The code was read with this question; the findings are above.
3. The user asked whether third-party applications should be kept from using passwords although many examples do so. The sources confirmed it. The assistant at first wanted to keep HTTP Basic for own clients and tests until 36.
4. The user decided that the API gets no passwords at all. The assistant named the contradictions with the plan.
5. The user noted that sign-in through Google or GitHub never lets an application see the password, and that a client application may record it; that leaving passwords out also prevents opening them to third parties by accident.
6. The user extended the rule to every API and to internal needs. No objection was left, and the rule holds without exceptions.
