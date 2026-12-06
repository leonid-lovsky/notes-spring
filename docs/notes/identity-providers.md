# Identity providers

An identity provider (IdP) keeps the accounts of users, runs sign-up and sign-in, and gives applications tokens about who the user is. Applications talk to it through OAuth 2.0 and OpenID Connect, or SAML in older enterprise systems. The project moves sign-in from the application to an identity provider in 36 and 40, and this note describes the kinds of providers and how to choose between them. The decisions stay in ADR 0001 and the stage `README.md` files.

## Single sign-on

Single sign-on (SSO) lets a user sign in once, at the identity provider, and then use several applications without signing in to each of them. The provider keeps its own session in the browser; when another application sends the user to it, the provider sees that session and returns a token at once, without asking for the password again. Single sign-out is the reverse: leaving one application can end the session at the provider and in the other applications, which OpenID Connect defines in its logout specifications.

Single sign-on is a result of the protocols rather than a product: OpenID Connect and SAML give it to every application that relies on the same provider. It differs from a shared password, where each application still asks for the password and keeps its own sign-in, and from social sign-in, which is single sign-on with a provider that the team does not own.

In the project single sign-on appears with the identity provider in 36: the pages, `auth-server` and later the single-page application and the mobile client sign in at one place, and the gateway of 42 with the token relay of 43 keeps one sign-in for every service behind it.

## Kinds of providers

- Self-hosted servers, mostly open source: Keycloak, the most widely used, a CNCF project led by Red Hat; Zitadel, Authentik, Ory Kratos with Ory Hydra, and Authelia as younger alternatives.
- A framework for building one's own server: Spring Authorization Server, described below.
- Cloud services: Okta and Auth0, which belongs to Okta; Amazon Cognito; Microsoft Entra ID, formerly Azure Active Directory, with Entra External ID for customers; Google Identity Platform and Firebase Authentication; Ping Identity.
- Social providers: Google, GitHub, Apple, Microsoft, Facebook and X. They sign in their own users only and let other applications rely on that sign-in.
- Corporate directories: Active Directory and LDAP. They are usually connected to an identity provider such as Keycloak rather than to an application.

Large technology companies usually run identity providers of their own, which other applications see only through OpenID Connect. Banks and other regulated companies often run a self-hosted provider, such as Keycloak, which Red Hat supports as the Red Hat build of Keycloak within its subscriptions, or Ping Identity, into which ForgeRock was merged in 2023, because their data must stay in their own infrastructure. Cloud services are common in start-ups, in software sold as a service and in companies that already live in one ecosystem.

Every provider of the first three kinds speaks OpenID Connect, so an application that relies only on the protocol replaces one provider with another by its settings — the issuer URL and the registration of the client — without a change of its code.

## Self-hosted and cloud providers

| | Self-hosted | Cloud |
|---|---|---|
| Operation | the team runs, updates, backs up and scales the server and patches its vulnerabilities | the vendor does, under its service level agreement |
| Cost | infrastructure and the work of the team; no fee per user | a fee that grows with the number of active users; no infrastructure |
| Data | stays in the infrastructure of the team, in the country it chooses | stays with the vendor, in the regions it offers |
| Customization | full: pages, flows, extensions in code | within what the vendor offers |
| Development and tests | runs locally, in Docker Compose and in Testcontainers, without the internet | needs a tenant of the vendor, the internet and test accounts |
| Leaving | export of the database | export limited by the vendor; password hashes may not be exportable, so users may have to set a new password |
| Ready features | many, but each is configured and run by the team | multi-factor authentication, passkeys, social sign-in, protection against attacks and compliance certificates out of the box |

A cloud provider is usually chosen when time to market matters more than control: a small team without people to run another server, a product that grows from few users, or a system that already lives in one ecosystem — Amazon Cognito next to Amazon Web Services, Entra ID in a company on Microsoft 365. A self-hosted provider is usually chosen when control matters more: data that must stay in a given country or on the premises, many users whose fees would outgrow the cost of running a server, flows that a cloud provider cannot express, or development and tests that must run without the internet.

The project uses self-hosted providers — Spring Authorization Server, then Keycloak — because they run in Docker Compose, Testcontainers and CI without accounts or fees, and because job postings require Keycloak. A cloud provider stays a change of settings thanks to OpenID Connect.

## Differences between the providers

Every provider of this note speaks OpenID Connect; they differ in what comes ready, who runs them and where they fit best. Prices and limits change often and are checked when a provider is chosen.

Self-hosted servers:

- Keycloak — a complete product in Java: an administration console, realms, users, groups and roles, sign-up and email verification, multi-factor authentication and passkeys, identity brokering of social and SAML providers, federation with LDAP and Active Directory, and extensions in Java through its service provider interfaces. It is the most common in job postings and the heaviest to run.
- Zitadel — a product in Go with multi-tenancy built in, offered both self-hosted and as a cloud service, and an event-sourced storage that keeps an audit trail.
- Authentik — a product in Python that also protects applications without their own sign-in through a proxy, popular for internal tools.
- Ory Kratos with Ory Hydra — separate headless services in Go: Kratos manages accounts and flows, Hydra issues OAuth 2.0 and OpenID Connect tokens, and the pages are written by the team; Ory also runs them as a cloud service.
- Authelia — a light server in Go in front of a reverse proxy for single sign-on and a second factor, aimed at internal and home systems more than at customer accounts.
- Spring Authorization Server — not a product but a framework: only the protocol comes ready, and everything else is code of the application; it suits a team on Spring that needs full control or an unusual flow.

Cloud services:

- Auth0 — aimed at developers: quick to start, many SDKs, customization of flows in code with Actions, and social sign-in for customers.
- Okta — aimed at the workforce of companies: single sign-on to many business applications, lifecycle of employee accounts and integrations with HR systems.
- Amazon Cognito — part of Amazon Web Services: user pools for accounts and identity pools that turn a sign-in into credentials of AWS; inexpensive and close to the rest of AWS, but less flexible in its pages and flows.
- Microsoft Entra ID — the directory of Microsoft 365 and Azure for employees; Entra External ID serves customers.
- Google Identity Platform and Firebase Authentication — simple sign-in for web and mobile applications, closest to Google Cloud and Firebase.
- Ping Identity — large enterprises and regulated industries, often with existing systems on premises.

In short: Keycloak when a complete self-hosted product is needed, Spring Authorization Server when the team needs its own server in code, Ory or Zitadel for a headless or multi-tenant design, Auth0 for customers in a hurry, Okta and Entra ID for employees, and Cognito or Google when the system already lives in that cloud.

## Spring Authorization Server

Spring Authorization Server is a framework for building an OAuth 2.1 and OpenID Connect 1.0 authorization server on Spring Security. It provides the protocol endpoints — authorization, token, JWK set, OpenID Connect discovery, user info, token introspection and revocation, client registration — and stores clients, authorizations and consents. It is not a ready product like Keycloak: the users, the sign-in and sign-up pages, the administration and the storage are written by the application that embeds it, which is why the project calls that application `auth-server`.

A provider such as `auth-server` checks the passwords of its users itself, so it keeps the user model, the sign-up and the `UserDetailsService` that the applications behind it no longer need, as described in [spring-security-users.md](spring-security-users.md). Becoming a provider for applications of other teams, as Google, GitHub or X are for the rest of the world, adds:

- the registration of their clients — a client identifier, a secret and the redirect URLs, usually through a page for developers;
- a consent page where the user allows a client access to the data;
- the scopes and claims that define which data about the user a client receives;
- the public discovery document at `/.well-known/openid-configuration` and the JWK set with the keys that check the signature of the tokens.

Spring Authorization Server provides the protocol part of all of them; the policy of who may register a client and what a client may see is decided by the team that runs the provider. The rest is work of that team rather than of the framework: protection against password guessing and bots and limits of the request rate, the recovery of an account, the audit and the revocation of granted access, and the availability of the provider, because while it is down no user signs in to any application behind it.

Its last separate line is 1.5.x: it moved into Spring Security 7.0, and its former repository was archived on 26 August 2026. Spring Boot auto-configures it when `spring-security-oauth2-authorization-server` is on the classpath.

## Social providers

Social sign-in — "Sign in with Google" — fits the project in two ways.

- Through the identity provider. The application knows only its own identity provider; Keycloak calls this identity brokering, and `auth-server` can do the same with the OAuth2 login of Spring Security inside it. Adding a social provider is a change of the identity provider, and the application, the acceptance tests and the token format stay as they are.
- Directly in the application. The application is an OAuth2 Client of each social provider through `oauth2Login()` of Spring Security and the settings `spring.security.oauth2.client.registration.<id>.*`; `CommonOAuth2Provider` predefines Google, GitHub, Facebook, X and Okta, so a registration needs only the client identifier and secret. The application then links the subject of the provider — the pair of the issuer and the `sub` claim, never the email, which can change or be reused — to its own user, and creates the user at the first sign-in.

Either way a social provider needs a registered client with a real account at the provider and a redirect URL of the form `{baseUrl}/login/oauth2/code/{registrationId}`; the tests replace the provider with a stub.

## Sources

- [OAuth 2.0 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html), Spring Security reference
- [OAuth2](https://docs.spring.io/spring-boot/reference/security/oauth2.html), Spring Boot reference
- [Spring Authorization Server repository](https://github.com/spring-projects/spring-authorization-server)
- [Subscriptions or Entitlements Requirements for Red Hat build of Keycloak](https://access.redhat.com/articles/7044244), Red Hat
- [Thoma Bravo Completes Acquisition of ForgeRock, Combines ForgeRock into Ping Identity](https://www.thomabravo.com/press-releases/thoma-bravo-completes-acquisition-of-forgerock-combines-forgerock-into-ping-identity), Thoma Bravo
