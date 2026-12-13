# Users in Spring Security

Spring Security does not know the users of an application. It asks for them through a few interfaces, and the application decides where the users are stored and how they are created. This note describes those interfaces as of Spring Security 7.2 and how they relate to the `User` model of the project. The decisions stay in the `README.md` of `01-monolith`.

## UserDetails

`UserDetails` (`org.springframework.security.core.userdetails`) "provides core user information": the view of a user that authentication needs. It has three abstract methods and four default ones:

- `getUsername()` — the name used for sign-in; never `null`;
- `getPassword()` — the encoded password; may be `null`, for example for a user who signs in only with passkeys;
- `getAuthorities()` — the granted authorities, such as roles; never `null`;
- `isAccountNonExpired()`, `isAccountNonLocked()`, `isCredentialsNonExpired()` and `isEnabled()` — the state of the account, default methods, so an implementation overrides only what it supports.

Spring Security ships the implementation `org.springframework.security.core.userdetails.User`, built with `User.withUsername(...)`, and the LDAP implementations. Its name is the same as the name of the `User` model of the project, so a class that uses both refers to one of them by its full name.

`UserDetails` is a value for sign-in only; the documentation notes that implementations "are not used directly by Spring Security for security purposes" — Spring Security copies what it needs into the `Authentication` object.

## UserDetailsService

`UserDetailsService` has one method, `loadUserByUsername(String)`, which returns a `UserDetails` or throws `UsernameNotFoundException` "if the user could not be found or the user has no GrantedAuthority". The contract allows an implementation to reject a user without authorities but does not require it: `JdbcDaoImpl` rejects such a user, while the `User` of Spring Security accepts an empty collection, so a custom `UserDetailsService` signs in a user without authorities, and `DaoAuthenticationProvider` adds the authority `FACTOR_PASSWORD` to every sign-in with a password itself (Spring Security 7.2.0, from the sources). It is all that form login and HTTP Basic need: `DaoAuthenticationProvider`, which checks a username and a password, "looks up the `UserDetails` from the `UserDetailsService`" and compares the password with the `PasswordEncoder`. An application with its own user table implements it over its repository; the reference documentation lists such "custom data stores with UserDetailsService" next to the in-memory and JDBC storage and states that an application "can define custom authentication by exposing a custom `UserDetailsService` as a bean".

Spring Boot creates a `UserDetailsService` with an in-memory store and a single user named `user` with a password generated at startup, so that a secured application works without any configuration. The application replaces it by declaring a bean of its own: "To also switch off the UserDetailsService configuration, add a bean of type UserDetailsService, AuthenticationProvider, or AuthenticationManager."

## UserDetails in sign-in

`UserDetails` is not the core of Spring Security. The core is the chain of security filters, the `Authentication` that describes who sends a request with which authorities, the `SecurityContext` that "contains an Authentication object", the `AuthenticationManager` with its `AuthenticationProvider`s, and authorization. `UserDetails` serves one provider, `DaoAuthenticationProvider`, which checks a password that the application stores itself; its result "has a principal that is the UserDetails returned by the configured UserDetailsService".

`UserDetails` is the contract between that provider and any storage of users — a database, LDAP, memory or the model of an application. The provider knows how to check a password but not where the users are, so the storage gives it the hash of the password, the authorities and the state of the account, which the provider checks itself: whether the account is enabled, not locked and not expired, and whether its password has not expired.

`UserDetails` is not tied to sessions. HTTP Basic checks the password through it in every request without a session, and a session does not need it: `HttpSessionSecurityContextRepository` "associates the SecurityContext to the HttpSession", and the principal of the `Authentication` in it depends on the way of sign-in — "when authenticating with a username/password this is often an instance of UserDetails". OAuth 2.0 Login keeps a session with an `OAuth2User` or an `OidcUser` as the principal, and a Resource Server needs no session: its `Authentication` "is of type JwtAuthenticationToken and has a principal that is the Jwt returned by the configured JwtDecoder". The line runs between an application that checks passwords itself and one that trusts an identity provider, not between sessions and tokens.

## Sign-in without UserDetails

An application that relies on an identity provider has none of the three interfaces: the provider checks the password, and the application checks only its token. Every part of `UserDetails` then has a place elsewhere.

| Way of sign-in | `Authentication` | Principal |
|---|---|---|
| Form login or HTTP Basic with a password | `UsernamePasswordAuthenticationToken` | `UserDetails` |
| Resource Server with a JWT | `JwtAuthenticationToken` | `Jwt` |
| OAuth 2.0 Login with OpenID Connect | `OAuth2AuthenticationToken` | `OidcUser` |

- The password is checked by the provider, so the application needs neither `getPassword()` nor a `PasswordEncoder`.
- The state of the account — enabled, locked, expired — is kept by the provider, which stops issuing tokens for an account that may not sign in.
- The authorities come from the claims of the token, such as `scope` or the roles of the provider, through `JwtAuthenticationConverter`.
- The username is replaced by the subject of the provider, the pair of the issuer (`iss`) and the `sub` claim; a name to show comes from a claim such as `preferred_username`.

The interface finds the application's user by the issuer and the subject and creates it at the first request of that subject, and passes that user to the service. Alternatively, a converter of its own, a `Converter<Jwt, AbstractAuthenticationToken>` set with `jwtAuthenticationConverter(...)`, makes the application's user the principal of the `Authentication` at once.

Spring Boot keeps out of the way: its `UserDetailsServiceAutoConfiguration` creates the default user only while there is no bean of type `AuthenticationManager`, `AuthenticationProvider`, `UserDetailsService`, `AuthenticationManagerResolver` or `JwtDecoder`, and while none of `ClientRegistrationRepository`, `OpaqueTokenIntrospector` and `RelyingPartyRegistrationRepository` is on the classpath, unless the name or the password of the default user is set in the properties (the bytecode of `spring-boot-security` 4.2.0). An application that is an OAuth2 Client or a Resource Server therefore has no default user without any configuration.

## Password sign-in without UserDetailsService

An application that checks passwords itself can also do without `UserDetailsService` by writing an `AuthenticationProvider` of its own that finds the user, compares the password with the `PasswordEncoder` and returns an `Authentication` with the application's user as its principal. The project rejects it, because the provider would repeat the protection that `DaoAuthenticationProvider` already has (the bytecode of `spring-security-core` 7.2.0):

- a comparison with a dummy hash when the user is not found (`prepareTimingAttackProtection` and `mitigateAgainstTimingAttack`), so that the time of the answer does not reveal whether a username exists; `loadUserByUsername` must therefore throw `UsernameNotFoundException` rather than return `null`: returning `null` skips `mitigateAgainstTimingAttack` and causes an `InternalAuthenticationServiceException`, while throwing the exception triggers it and then hides it behind `BadCredentialsException`; this protection has been in Spring Security since the fix of CVE-2012-5055 (SEC-2056, Spring Security 2.0.8 / 3.0.8 / 3.1.3);
- the same `BadCredentialsException` for an unknown username as for a wrong password (`hideUserNotFoundExceptions`, `true` by default), so that the answer does not reveal it either;
- the checks of the account before and after the password: `isAccountNonLocked()`, `isEnabled()`, `isAccountNonExpired()` and `isCredentialsNonExpired()`;
- the upgrade of an outdated hash through a `UserDetailsPasswordService`;
- the check of a compromised password through a `CompromisedPasswordChecker`;
- the authority `FACTOR_PASSWORD`, which every sign-in with a password receives for multi-factor authentication.

A thin `UserDetailsService` costs a few lines of conversion and keeps all of this, and the auto-configuration with it.

## The legacy of the password

Spring Security grew from sign-in with a username and a password, and that origin is built into its core abstractions rather than kept in one of its mechanisms. `UserDetails` requires `getUsername()` and `getPassword()` even of a user who has no password, the method of `UserDetailsService` is `loadUserByUsername`, its exception `UsernameNotFoundException`, and the token of form login `UsernamePasswordAuthenticationToken`. The later ways of sign-in did not get abstractions of their own: after its own check, each of them passes a name to the same `UserDetailsService` and builds the `Authentication` from the `UserDetails` it returns.

- One-time token login: `OneTimeTokenAuthenticationProvider(OneTimeTokenService, UserDetailsService)`.
- Passkeys: `WebAuthnAuthenticationProvider(WebAuthnRelyingPartyOperations, UserDetailsService)`, which passes the username that the check of the signature gives to the `UserDetailsService`.
- Remember-me: `TokenBasedRememberMeServices(String, UserDetailsService)`.
- Pre-authentication, such as an X.509 certificate: `PreAuthenticatedAuthenticationProvider` with an `AuthenticationUserDetailsService`, which `UserDetailsByNameServiceWrapper` builds over a `UserDetailsService`.

Only OAuth 2.0 Login and a Resource Server leave it out and build the principal from the data of the provider or from the token, as described above. The "username" of Spring Security is therefore the key of an account in whatever form — a name, an email address or a phone number — and not necessarily something that the user types, and its name cannot change without breaking every application.

The project keeps this vocabulary in one class: the `UserDetailsService` of the application, which translates its `User` into a `UserDetails`. The model and the services know only the `User` of the application, so a new way of sign-in or the move to an identity provider changes that class alone. This is a further reason for a `UserDetails` built separately from `User`, described below.

## The three meanings of the username

The vocabulary uses one word for three things (Spring Security 7.2.0, from the sources):

| Where | What it is |
|---|---|
| the argument of `loadUserByUsername(String username)` | usually what a person has typed: a name, an email or a phone number; remember-me passes the value of `getUsername()` there instead |
| `UserDetails.getUsername()` | what identifies the user after sign-in |
| `Authentication.getName()` | the same value under a neutral name |

The later interface `AuthenticatedPrincipal` (since 5.0) has `getName()` from the start, but `AbstractAuthenticationToken.getName()` asks a `UserDetails` first, so the name of the session always comes from `getUsername()`.

While a username cannot change, the typed value and the key are equal and the confusion does no harm. `users.ddl` relies on that: the username is the primary key of `users`, and `authorities` refers to it, so an application that takes the schema as it is cannot simply let a user change it. Once a username can change, the two values must be told apart, which is why the project keeps a key of its own both in the schema and in the session.

The UUID in `getUsername()` departs from the documentation of the method, "the username used to authenticate the user". The departure is deliberate, because the key of a session must not change, and it has one consequence: a mechanism that passes `getUsername()` back to `loadUserByUsername`, such as remember-me, finds nobody, as described in [sessions-and-tokens.md](sessions-and-tokens.md). If such a mechanism is ever used, the `UserDetailsService` has to search by the UUID as well; the two cannot be confused, because a UUID is written with 36 characters and a username has at most 32.

To keep the confusion in one place, the word `username` in the sense of Spring Security lives only in `RepositoryUserDetailsService`, and the rest of the code reads `Authentication.getName()` and turns it into a `UUID` in one place.

## UserDetailsManager

`UserDetailsManager` (`org.springframework.security.provisioning`) extends `UserDetailsService` with the management of users:

- `createUser(UserDetails)` and `updateUser(UserDetails)`;
- `deleteUser(String username)`;
- `changePassword(oldPassword, newPassword)` — for the user who is signed in;
- `userExists(String username)`.

Its implementations are `InMemoryUserDetailsManager`, `JdbcUserDetailsManager` and `LdapUserDetailsManager`. It stores users; it is not a sign-up: there is no form, no validation and no flow that creates an account.

Spring Boot auto-configures only an `InMemoryUserDetailsManager`, the store of its default user, so a `JdbcUserDetailsManager` is a bean that the application declares itself.

`JdbcUserDetailsManager` extends `JdbcDaoImpl`, the JDBC implementation of `UserDetailsService`, and works with the schema that Spring Security ships in `users.ddl`: the tables `users` and `authorities`, keyed by the username. The schema uses `varchar_ignorecase`, a type of HSQLDB and H2 that neither PostgreSQL nor MySQL has, so it is translated for them in any case. For an existing schema the queries are replaced: "If you are using an existing schema you will have to set the queries usersByUsernameQuery and authoritiesByUsernameQuery to match your database setup". The project uses that schema as the reference and deviates from it on purpose: other tables refer to a user by the application's own key, the username is kept in two columns, and the rules of the username are constraints of the model. A `UserDetailsManager` takes a `UserDetails` and so passes by `User` and its rules.

## Choosing between them

Sign-in needs only a `UserDetailsService`; a `UserDetailsManager` adds the storage of users, and its methods are called by the application, never by authentication. The choice therefore depends on who owns the users.

- An application whose users are part of its domain, with a model and rules of its own, implements a `UserDetailsService` over its repository and creates users in its own service. This is the usual case for an application with users, and the case of this project.
- A ready `UserDetailsManager` fits where a user is only an account for sign-in, a name, a password and roles, without a model of the application: test users in memory with `InMemoryUserDetailsManager`, the default user of Spring Boot, or access to an administrative tool through `JdbcUserDetailsManager` and `users.ddl`.
- An application whose users sign in at an identity provider needs neither of them, as described above. This is the usual case in large companies, where a corporate or customer identity provider signs in the users of every application, and an application usually moves to it from its own passwords as the system grows; the project takes the same path from 01 to 41.

The name `UserDetailsManager` and the order of the reference documentation, which describes the in-memory and JDBC storage first, suggest that it is the complete and expected form of `UserDetailsService`. It is not: it is a storage of accounts for applications that have no user model of their own, and an application with such a model does not work around Spring Security by leaving it out.

Two other ways keep a `JdbcUserDetailsManager` next to a user model, and both are rejected.

- The tables `users` and `authorities` as Spring Security ships them, next to the table of the application's users, which refers to an account by its username. Every account is then stored twice, a sign-up writes to both stores, and `createUser` still creates the account from a `UserDetails`, past the model and its rules.
- The queries of `JdbcUserDetailsManager` replaced by queries over the table of the application's users. Sign-in then reads the model's table, but `createUser` still writes a row built from a `UserDetails`, past the model and its rules, and every query of the manager, including those of the groups that the application does not use, has to match the schema.

## The user model and UserDetails

`User` implements `UserDetails` itself, or the `UserDetailsService` builds a separate `UserDetails` from it, for example with `User.withUsername(...)` of Spring Security. The first is shorter, but it puts Spring Security into the model of the domain together with the authorities and the state of the account, which the domain does not need and which a move to an identity provider removes again. The second costs a few lines of conversion and keeps the model free of Spring Security, so the model stays unchanged when sign-in moves to an identity provider. The project builds a separate `UserDetails`.

A separate `UserDetails` is either the `User` of Spring Security, a class of the application that implements `UserDetails`, or an anonymous class in `loadUserByUsername`. The `User` of Spring Security (7.2.0, from the sources) implements `CredentialsContainer`, so `ProviderManager` erases the hash of the password from it after sign-in and the hash does not stay in the session; it has `equals` and `hashCode` by the username, on which `SessionRegistry` relies to count the sessions of one user; and it is `Serializable` with a fixed `serialVersionUID`, so it is stored in a session, also in Redis with Spring Session. An anonymous class has none of this, and as an inner class it holds a reference to the service that created it, so a session that holds it cannot be serialized. It works where nothing outlives the request, such as an API with a token in every request, and it is rare: a search of the code on GitHub finds about 240 files with it against about 9 400 with `User.withUsername` and about 48 000 with `new User(...)` of Spring Security. A class of the application is needed only for data that the `User` of Spring Security does not hold, and the reference documentation shows it as `MyUserDetails implements UserDetails, CredentialsContainer`. The project builds the `User` of Spring Security with `User.withUsername(...)`.

A class of the project was considered and rejected. It could return the key as a `UUID` rather than a string, which one `UUID.fromString(authentication.getName())` gives as well, and it would have to repeat the erasing, the equality and the serialization. Controllers tied to it would change in 41, where the principal becomes an `OidcUser` or a `Jwt`, while `Authentication.getName()` keeps returning a key that does not change, the `sub` claim. It would be justified by data that every request needs, that `User` does not hold and that do not change during a session; the project has none.

`UserDetailsService` requires a `UserDetails` but not a `CredentialsContainer`, and neither the compiler nor a message at run time tells that it is missing. After sign-in `ProviderManager` calls `eraseCredentials()` of the `Authentication`, and `AbstractAuthenticationToken` passes the call on only to a principal that is `instanceof CredentialsContainer`; for any other `UserDetails` nothing happens, and the hash stays in the session. The erasing changes the object, so a service that keeps its `UserDetails` in memory has to return a copy each time, as the documentation of `User` warns; the project builds a new one for every sign-in. That `loadUserByUsername` really returns an object that can be erased is seen only in its code, so a test is to prove that the password of the signed-in user is `null`.

The name in a separate `UserDetails` becomes the name of the `Authentication` (`Authentication.getName()`), from which an interface finds the application's user and which a page can show. It may be the username as the user typed it at sign-up, the stored lowercase form, or the application's key of the user, such as its UUID. The typed form is shown as the user chose it and needs no class of its own, and the lowercase form is shown in a form the user did not choose, but both stop identifying the user once the username can change: the session keeps the old name, which then finds nobody or, if another person has taken it, finds that person. The key never changes, as the `sub` claim of OpenID Connect, but showing the name needs a query or a custom `UserDetails`. Whatever form is chosen, sign-in finds the user by the lowercase form of the typed name, which the application computes, so that it does not depend on the collation of the DBMS. The project puts the UUID of the user into the `UserDetails`, because a user can change the username in 01, and takes the name to show from the database.

## Several interfaces of access

The pages sign in through a form and a session, the REST API through tokens, and GraphQL and other interfaces in their own ways. Each way ends in the same `Authentication`, from which the interface takes the application's user and passes it to a service. A service therefore depends on the `User` of the application, not on a `UserDetails` or another type of Spring Security, which speaks for a `UserDetails` built separately from `User`.

## What Spring Security provides for sign-in

Spring Security provides sign-in and sign-out but not sign-up.

- Form login. While no page of its own is configured, Spring Security renders a default login page at `/login` and checks the username and the password that it receives there through the `UserDetailsService` and the `PasswordEncoder`; the reference adds that "most production applications require a custom login form", and that once the application names its own page, it is "responsible for rendering the page". The texts of the default page are fixed in English, as described in [spring-security-defaults.md](spring-security-defaults.md).
- Logout. "By default, Spring Security stands up a `/logout` endpoint": `GET /logout` shows a confirmation page, and `POST /logout` signs the user out and redirects to `/login?logout`.
- Sign-up. There is no form, endpoint or method that creates a user. The application writes its own form and service, and a `UserDetailsManager` only stores an account that the application has already built.
- One-time token login (`oneTimeTokenLogin()`), such as a link sent by email. Spring Security generates the pages and checks the token, which expires after five minutes by default and is kept in memory or, for production, with `JdbcOneTimeTokenService`; the delivery is left to the application, because "it is not possible for Spring Security to reasonably determine the way the token should be delivered to your users", so the application provides a `OneTimeTokenGenerationSuccessHandler`, which the reference shows sending an email with `MailSender`.
- Passkeys (WebAuthn, `spring-security-webauthn`). The device checks a fingerprint, a face or a PIN and signs a challenge, and the server checks the signature. Spring Security provides a page to register a passkey at `/webauthn/register` for a user who is already signed in and a sign-in with a passkey on the default login page; the passkeys are kept in memory by default or in the database with `JdbcPublicKeyCredentialUserEntityRepository` and `JdbcUserCredentialRepository`.
- Multi-factor authentication. `@EnableMultiFactorAuthentication` requires several factors, such as a password together with a one-time token or a passkey, expressed as authorities like `FACTOR_PASSWORD`, `FACTOR_OTT` and `FACTOR_WEBAUTHN`.
- OAuth 2.0 Login. `CommonOAuth2Provider` "pre-defines a set of default client properties" for Google, GitHub, Facebook, X and Okta, so a provider needs only `spring.security.oauth2.client.registration.<id>.client-id` and `client-secret`, and the default login page shows a link to it; its place in the project is described in [identity-providers.md](identity-providers.md).
- Verification of an email address or a phone number. Spring Security has none; a one-time token can carry the confirmation, but the flow, the sending and the stored state of the confirmation belong to the application.

## Across the stages

The pages with Thymeleaf and their sessions stay in every stage; `UserDetails` follows the check of the password, not the sessions.

- In 01–40 the application `notes` checks the password: form login goes through its `UserDetailsService`, and the session of the pages holds an `Authentication` with a `UserDetails`.
- In 41–44 the password is checked by `auth-server`, which takes over the sign-in data and the sign-up form, and with them the `UserDetailsService` — the getting-started configuration of Spring Authorization Server declares one "for retrieving users to authenticate". `auth-server` keeps a user model of its own and builds a separate `UserDetails` from it, as `notes` did. The pages of `notes` become an OAuth2 Client and keep a session with an `OidcUser`, the REST API becomes a Resource Server with tokens, and `notes` keeps the application's own key of a user, the subject identifier of the provider and a copy of the username, which it needs to show other users, as described in [user-data.md](user-data.md).
- From 45 Keycloak replaces `auth-server` and checks the passwords, and no `UserDetails` remains in the code of the project.

## Sources

- [UserDetails](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/core/userdetails/UserDetails.html), Spring Security 7.2.0 API
- [UserDetailsService](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/core/userdetails/UserDetailsService.html), Spring Security 7.2.0 API
- [UserDetailsManager](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/provisioning/UserDetailsManager.html), Spring Security 7.2.0 API
- [JdbcDaoImpl](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/core/userdetails/jdbc/JdbcDaoImpl.html), Spring Security 7.2.0 API
- [JdbcUserDetailsManager](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/provisioning/JdbcUserDetailsManager.html), Spring Security 7.2.0 API
- [WebAuthnAuthenticationProvider](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/web/webauthn/authentication/WebAuthnAuthenticationProvider.html), Spring Security 7.2.0 API
- [Password Storage Mechanisms](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/storage.html), Spring Security reference
- [UserDetailsService](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/user-details-service.html), Spring Security reference
- [DaoAuthenticationProvider](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html), Spring Security reference
- [Servlet Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html), Spring Security reference
- [Persisting Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/persistence.html), Spring Security reference
- [OAuth 2.0 Login — Advanced Configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/advanced.html), Spring Security reference
- [OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), Spring Security reference
- [Form Login](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/form.html), Spring Security reference
- [Handling Logouts](https://docs.spring.io/spring-security/reference/servlet/authentication/logout.html), Spring Security reference
- [One-Time Token Login](https://docs.spring.io/spring-security/reference/servlet/authentication/onetimetoken.html), Spring Security reference
- [Passkeys](https://docs.spring.io/spring-security/reference/servlet/authentication/passkeys.html), Spring Security reference
- [Multi-Factor Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/mfa.html), Spring Security reference
- [OAuth 2.0 Login — Core Configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html), Spring Security reference
- [Spring Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html), Spring Boot reference
- [Getting Started](https://docs.spring.io/spring-authorization-server/reference/getting-started.html), Spring Authorization Server reference
