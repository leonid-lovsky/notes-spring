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

`UserDetailsService` has one method, `loadUserByUsername(String)`, which returns a `UserDetails` or throws `UsernameNotFoundException`. It is all that form login and HTTP Basic need: Spring Security loads the user by the typed name and checks the password with the `PasswordEncoder`. An application with its own user table implements it over its repository.

## UserDetailsManager

`UserDetailsManager` (`org.springframework.security.provisioning`) extends `UserDetailsService` with the management of users:

- `createUser(UserDetails)` and `updateUser(UserDetails)`;
- `deleteUser(String username)`;
- `changePassword(oldPassword, newPassword)` — for the user who is signed in;
- `userExists(String username)`.

Its implementations are `InMemoryUserDetailsManager`, `JdbcUserDetailsManager` and `LdapUserDetailsManager`. It stores users; it is not a sign-up: there is no form, no validation and no flow that creates an account.

`JdbcUserDetailsManager` works with the schema that Spring Security ships in `users.ddl`: the tables `users` and `authorities`, keyed by the username. The project uses that schema as the reference and deviates from it on purpose: other tables refer to a user by the application's own key, the username is kept in two columns, and the model keeps its invariants in its constructor. A `UserDetailsManager` takes a `UserDetails` and so passes by the constructor of `User`.

## The options for the project

- A `UserDetailsService` over `UserRepository` for sign-in, and sign-up in `UserService`, which creates the user through its constructor and hashes the password with the `PasswordEncoder`. The model keeps its invariants and its schema.
- `User` implements `UserDetails` itself, or the service builds a separate `UserDetails` from it. The first is shorter; the second keeps the model free of Spring Security, which leaves the model unchanged when sign-in moves to an identity provider.
- A `UserDetailsManager` of the application's own, over JPA. It gives the standard interface, but most of its methods would be unused, and `createUser` still bypasses the constructor.

## Several interfaces of access

The pages sign in through a form and a session, the REST API through HTTP Basic and later tokens, and GraphQL and other interfaces in their own ways. Each way ends in the same `Authentication`, from which the interface takes the application's user and passes it to a service. A service therefore depends on the `User` of the application, not on a `UserDetails` or another type of Spring Security, which speaks for a `UserDetails` built separately from `User`.

## Sources

- [UserDetails](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/core/userdetails/UserDetails.html), Spring Security 7.2.0 API
- [UserDetailsManager](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/provisioning/UserDetailsManager.html), Spring Security 7.2.0 API
