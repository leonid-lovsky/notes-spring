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

`UserDetailsService` has one method, `loadUserByUsername(String)`, which returns a `UserDetails` or throws `UsernameNotFoundException`. It is all that form login and HTTP Basic need: `DaoAuthenticationProvider`, which checks a username and a password, "looks up the `UserDetails` from the `UserDetailsService`" and compares the password with the `PasswordEncoder`. An application with its own user table implements it over its repository; the reference documentation lists such "custom data stores with UserDetailsService" next to the in-memory and JDBC storage and states that an application "can define custom authentication by exposing a custom `UserDetailsService` as a bean".

Spring Boot creates a `UserDetailsService` with an in-memory store and a single user named `user` with a password generated at startup, so that a secured application works without any configuration. The application replaces it by declaring a bean of its own: "To also switch off the UserDetailsService configuration, add a bean of type UserDetailsService, AuthenticationProvider, or AuthenticationManager."

## UserDetails in sign-in

`UserDetails` is not the core of Spring Security. The core is the chain of security filters, the `Authentication` that describes who sends a request with which authorities, the `SecurityContext` that "contains an Authentication object", the `AuthenticationManager` with its `AuthenticationProvider`s, and authorization. `UserDetails` serves one provider, `DaoAuthenticationProvider`, which checks a password that the application stores itself; its result "has a principal that is the UserDetails returned by the configured UserDetailsService".

`UserDetails` is the contract between that provider and any storage of users — a database, LDAP, memory or the model of an application. The provider knows how to check a password but not where the users are, so the storage gives it the hash of the password, the authorities and the state of the account, which the provider checks itself: whether the account is enabled, not locked and not expired, and whether its password has not expired.

`UserDetails` is not tied to sessions. HTTP Basic checks the password through it in every request without a session, and a session does not need it: `HttpSessionSecurityContextRepository` "associates the SecurityContext to the HttpSession", and the principal of the `Authentication` in it depends on the way of sign-in — "when authenticating with a username/password this is often an instance of UserDetails". OAuth 2.0 Login keeps a session with an `OAuth2User` or an `OidcUser` as the principal, and a Resource Server needs no session: its `Authentication` "is of type JwtAuthenticationToken and has a principal that is the Jwt returned by the configured JwtDecoder". The line runs between an application that checks passwords itself and one that trusts an identity provider, not between sessions and tokens.

## UserDetailsManager

`UserDetailsManager` (`org.springframework.security.provisioning`) extends `UserDetailsService` with the management of users:

- `createUser(UserDetails)` and `updateUser(UserDetails)`;
- `deleteUser(String username)`;
- `changePassword(oldPassword, newPassword)` — for the user who is signed in;
- `userExists(String username)`.

Its implementations are `InMemoryUserDetailsManager`, `JdbcUserDetailsManager` and `LdapUserDetailsManager`. It stores users; it is not a sign-up: there is no form, no validation and no flow that creates an account.

`JdbcUserDetailsManager` works with the schema that Spring Security ships in `users.ddl`: the tables `users` and `authorities`, keyed by the username. The project uses that schema as the reference and deviates from it on purpose: other tables refer to a user by the application's own key, the username is kept in two columns, and the model keeps its invariants in its constructor. A `UserDetailsManager` takes a `UserDetails` and so passes by the constructor of `User`.

## Choosing between them

Sign-in needs only a `UserDetailsService`; a `UserDetailsManager` adds the storage of users, and its methods are called by the application, never by authentication. The choice therefore depends on who owns the users.

- An application whose users are part of its domain, with a model and rules of its own, implements a `UserDetailsService` over its repository and creates users in its own service. This is the usual case for an application with users, and the case of this project.
- A ready `UserDetailsManager` fits where a user is only an account for sign-in, a name, a password and roles, without a model of the application: test users in memory with `InMemoryUserDetailsManager`, the default user of Spring Boot, or access to an administrative tool through `JdbcUserDetailsManager` and `users.ddl`.

The name `UserDetailsManager` and the order of the reference documentation, which describes the in-memory and JDBC storage first, suggest that it is the complete and expected form of `UserDetailsService`. It is not: it is a storage of accounts for applications that have no user model of their own, and an application with such a model does not work around Spring Security by leaving it out.

## The user model and UserDetails

`User` implements `UserDetails` itself, or the `UserDetailsService` builds a separate `UserDetails` from it, for example with `User.withUsername(...)` of Spring Security. The first is shorter, but it puts Spring Security into the model of the domain together with the authorities and the state of the account, which the domain does not need and which a move to an identity provider removes again. The second costs a few lines of conversion and keeps the model free of Spring Security, so the model stays unchanged when sign-in moves to an identity provider. The project builds a separate `UserDetails`.

The name in a separate `UserDetails` becomes the name of the `Authentication` (`Authentication.getName()`), which the pages show and from which an interface finds the application's user. It may be the username as the user typed it at sign-up, the stored lowercase form, or the application's key of the user, such as its UUID. The typed form is shown as the user chose it and needs no class of its own; the lowercase form is shown in a form the user did not choose; the key is stable but needs a query or a custom `UserDetails` to show the name. Whatever form is chosen, the user is found by the lowercase form of the name, which the application computes, so that sign-in and the search do not depend on the collation of the DBMS. The project puts the typed username into the `UserDetails`.

## Several interfaces of access

The pages sign in through a form and a session, the REST API through HTTP Basic and later tokens, and GraphQL and other interfaces in their own ways. Each way ends in the same `Authentication`, from which the interface takes the application's user and passes it to a service. A service therefore depends on the `User` of the application, not on a `UserDetails` or another type of Spring Security, which speaks for a `UserDetails` built separately from `User`.

## Across the stages

The pages with Thymeleaf and their sessions stay in every stage; `UserDetails` follows the check of the password, not the sessions.

- In 01–36 the application `notes` checks the password: form login and HTTP Basic go through its `UserDetailsService`, and the session of the pages holds an `Authentication` with a `UserDetails`.
- In 37–40 the password is checked by `auth-server`, which takes over the sign-in data and the sign-up form, and with them the `UserDetailsService` — the getting-started configuration of Spring Authorization Server declares one "for retrieving users to authenticate". `auth-server` keeps a user model of its own and builds a separate `UserDetails` from it, as `notes` did. The pages of `notes` become an OAuth2 Client and keep a session with an `OidcUser`, the REST API becomes a Resource Server with tokens, and `notes` keeps only the application's own key of a user and the subject identifier of the provider.
- From 41 Keycloak replaces `auth-server` and checks the passwords, and no `UserDetails` remains in the code of the project.

## Sources

- [UserDetails](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/core/userdetails/UserDetails.html), Spring Security 7.2.0 API
- [UserDetailsManager](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/provisioning/UserDetailsManager.html), Spring Security 7.2.0 API
- [Password Storage Mechanisms](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/storage.html), Spring Security reference
- [UserDetailsService](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/user-details-service.html), Spring Security reference
- [DaoAuthenticationProvider](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html), Spring Security reference
- [Servlet Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html), Spring Security reference
- [Persisting Authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/persistence.html), Spring Security reference
- [OAuth 2.0 Login — Advanced Configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/advanced.html), Spring Security reference
- [OAuth 2.0 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), Spring Security reference
- [Spring Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html), Spring Boot reference
- [Getting Started](https://docs.spring.io/spring-authorization-server/reference/getting-started.html), Spring Authorization Server reference
