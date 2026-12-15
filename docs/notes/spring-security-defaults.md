# Spring Security by default in Spring Boot

Adding `spring-boot-starter-security` secures a Spring Boot application without a line of code. This note describes what Spring Boot and Spring Security configure by default, how each part is changed or switched off, and how Thymeleaf works with them, as of Spring Boot 4.2 and Spring Security 7.2. The decisions stay in the `README.md` of `01-monolith`.

## What Spring Boot configures

"If Spring Security is on the classpath, then web applications are secured by default." The auto-configuration declares two independent things.

- A user. A `UserDetailsService` in memory, an `InMemoryUserDetailsManager`, holds one user; Spring Boot auto-configures no other store of users, such as a `JdbcUserDetailsManager`: "The user name is `user`, and the password is random and is printed at WARN level when the application starts", in the log category `org.springframework.boot.security.autoconfigure`. The properties `spring.security.user.name` and `spring.security.user.password` change them, and a password set this way is not printed. In 4.2.0 (`UserDetailsServiceAutoConfiguration.getOrDeducePassword`), the password gets the prefix `{noop}` only while the application declares no `PasswordEncoder` bean and the password has no prefix of its own; once the bean exists, the password is stored as it is, so a `DelegatingPasswordEncoder` throws `IllegalArgumentException` at sign-in ("Given that there is no default password encoder configured, each password must have a password encoding prefix"), which Spring Security does not turn into a failed sign-in: tried with Spring Boot 4.2.0, `POST /login` of the default user ends in `500`. A password set with its prefix, such as `spring.security.user.password={noop}password`, is stored as it is and signs in again; being set rather than generated, it is not printed, and the warning about the generated password disappears. The user disappears when the application declares a bean of type `UserDetailsService`, `AuthenticationProvider` or `AuthenticationManager`, or when OAuth2 Client, OAuth2 Resource Server or SAML 2.0 is on the classpath.
- A `SecurityFilterChain`. Every request requires an authenticated user, "including Boot's `/error` endpoint", and a user signs in with "form-based login or HTTP Basic security (depending on the `Accept` header in the request)". The chain disappears as soon as the application declares a `SecurityFilterChain` bean of its own, and with it go its rules, form login and HTTP Basic: "as soon as any servlet-based configuration is provided, form based login must be explicitly provided." A chain of the application does not remove the default user; only the beans above do.

Spring Boot has no property that opens a page; the rules of access are written only in a `SecurityFilterChain`.

## The chain of the application

The application declares its chain as a `@Bean` method that receives an `HttpSecurity`, the builder of the filters of one chain, and returns `http.build()`. Spring Security gives every chain a new `HttpSecurity` with its defaults already applied — in 7.2.0 (`HttpSecurityConfiguration`) the CSRF protection, the handling of security exceptions, the security headers, the management of the session, the storage of the security context, the request cache, the anonymous user, the integration with the Servlet API and logout — so the chain names only what it adds or changes. Each method, such as `authorizeHttpRequests`, `formLogin`, `httpBasic`, `csrf` or `logout`, turns on or customises one configurer, and `build()` turns the configurers into the filters of the chain. `build()` declares no checked exception in 7.2.0, so the method of the bean needs no `throws Exception`.

- `authorizeHttpRequests` lists the rules of access, which are checked from top to bottom; the first one that matches decides, so `anyRequest()` comes last.
- `formLogin(Customizer.withDefaults())` adds the filter that processes `POST /login` with the fields `username` and `password`, the generated login page while the application has none of its own, and the entry point that redirects an anonymous visitor of a closed page to `/login`; the request cache keeps the address that was asked for, and the visitor returns to it after signing in. A chain of the application without `formLogin` has no sign-in through a form at all, and without another way of sign-in an anonymous visitor of a closed page gets `403` from the default `Http403ForbiddenEntryPoint` instead of the redirect. `Customizer.withDefaults()` is a customizer that changes nothing, so the configurer is turned on as it is; a lambda such as `form -> form.loginPage(...).permitAll()` changes it instead. In 7.2.0 every such method of `HttpSecurity` takes only a `Customizer`: the methods without arguments and `and()`, which chained the configurers in earlier versions, are gone.
- `httpBasic()` accepts the name and the password in the header `Authorization: Basic …` of every request, without a form, as described in [sessions-and-tokens.md](sessions-and-tokens.md). The chain of Spring Boot has it, while a chain of the application has it only when it names it, so the pages of a stage do without it, and the chain of the REST API names it for as long as the API accepts passwords, as explained in [passwords-and-apis.md](passwords-and-apis.md).
- `logout(...)` and `csrf(...)` only change the defaults, which are on without them. `LogoutFilter` signs the user out on `POST /logout` with the CSRF token: it ends the session, clears the security context and redirects to `/login?logout`. `GET /logout` only shows the page that confirms the sign-out while the pages are generated, so that a link or an image on another site cannot sign the user out. The CSRF protection requires the token of the session in every request that changes data, so that another site cannot send a form on behalf of the signed-in user; Thymeleaf adds it to a form, as described in [spring-mvc-forms.md](spring-mvc-forms.md), and it is never switched off for the pages.

## The default login and logout pages

Form login without a page of the application is served by Spring Security itself. The filter `DefaultLoginPageGeneratingFilter` answers `GET /login` with the page "Please sign in", whose HTML is written in the Java code of the filter, with a form that sends `POST /login`; `DefaultLogoutPageGeneratingFilter` answers `GET /logout` with a page that confirms the sign-out. The filters are added when form login is configured without `loginPage(...)`, which is the case in the chain of Spring Boot. Once the application names its own page, it is "responsible for rendering the page" — a controller and a template — while Spring Security still processes `POST /login` and `POST /logout`.

The texts of the generated pages — `Please sign in`, `Username`, `Password`, `Sign in`, `You have been signed out` — are fixed English strings in the code of the filters, not messages of a `MessageSource`, so the pages cannot be translated or changed by settings. Spring Security calls the page a starting point: "Most production applications require a custom login form."

By default every failure of form login leads to `/login?error`. `DaoAuthenticationProvider` wraps an unexpected exception of the `UserDetailsService`, such as an unreachable DBMS, into an `InternalAuthenticationServiceException`, and `AbstractAuthenticationProcessingFilter` logs it and then handles it as any other failure (7.2.0), so on the generated page a user with the right password reads `Invalid credentials`. An `ExceptionMappingAuthenticationFailureHandler` in `failureHandler(...)` can send such a failure to an address of its own; the application keeps the default and shows a message that is true in both cases, as the `README.md` of `01-monolith` explains.

## Redirect or 401

A request without authentication ends in the `AuthenticationEntryPoint`, which Spring Security chooses by content negotiation: "for web requests, redirects to the login page; for service requests, returns a `401 Unauthorized`". A browser, which asks for HTML, is redirected to `/login`; curl or another client of an API gets `401`. "Spring Boot relies on Spring Security's content-negotiation strategy to determine whether to use `httpBasic` or `formLogin`."

An application that is only an API gets the same defaults until it declares a chain of its own: the default user, the password in the log and the login page, which a browser is sent to. Its own chain then configures only what the API needs, such as `httpBasic()` or `oauth2ResourceServer()`, without `formLogin()`, so the login page is not generated. The default user stays until the application declares its own `UserDetailsService` or uses a Resource Server. HTTP Basic itself is described in [sessions-and-tokens.md](sessions-and-tokens.md).

## The error page

The servlet container marks every dispatch with a `DispatcherType`: `REQUEST` for a request of the client, `FORWARD` and `INCLUDE` when the server passes a request to another handler inside itself, `ERROR` when it sends a failed request to the error page, and `ASYNC` when an asynchronous request continues. Spring Security checks not only the request of the client but every dispatch inside the servlet container: "The `AuthorizationFilter` runs not just on every request, but on every dispatch. This means that the `REQUEST` dispatch needs authorization, but also `FORWARD`s, `ERROR`s, and `INCLUDE`s." When a handler fails, "Boot will dispatch it to the `ERROR` dispatch" at `/error`, so with the default chain an anonymous visitor whose request fails is sent to the login page instead of seeing the error. The chain of the application opens it in one of two ways:

- by the address, `requestMatchers("/error").permitAll()`, which opens both the dispatch and a direct request to `/error`, and must follow `spring.web.error.path` if the path of the error page changes;
- by the type of the dispatch, `dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`, the form that the reference of Spring Security shows, which opens every error dispatch whatever its path and leaves a direct request to `/error` closed.

The second rule works as follows in 7.2.0. `AuthorizationFilter`, the last filter of the chain, checks the error dispatch by default (its field `filterErrorDispatch` is `true`) and asks `RequestMatcherDelegatingAuthorizationManager`, which goes through the rules of `authorizeHttpRequests` in their order. The rule is a `DispatcherTypeRequestMatcher`, whose `matches` only compares `request.getDispatcherType()` with `ERROR` and does not look at the path; when it matches, `permitAll` grants access without looking at the user. A direct request to `/error` from a browser is a `REQUEST` dispatch, so this rule does not match it and the following rules close it. The dispatches themselves are described in [java-web-basics.md](java-web-basics.md).

## Opening a page

The standard way to open a page is `permitAll` in `authorizeHttpRequests` of a `SecurityFilterChain`: "The request requires no authorization and is a public endpoint." The request still passes the filters, so it still gets the security headers and the CSRF protection.

The other way, `WebSecurityCustomizer` with `web.ignoring().requestMatchers(...)`, removes the request from Spring Security altogether, with its headers and protection. Spring Security warns about it in the log at startup: "This is not recommended -- please use permitAll via HttpSecurity#authorizeHttpRequests instead."

## Thymeleaf and Spring Security

Thymeleaf works with Spring Security without an additional library: a form whose target is declared with `th:action` gets the hidden CSRF token, as described in [spring-mvc-forms.md](spring-mvc-forms.md).

The library `org.thymeleaf.extras:thymeleaf-extras-springsecurity6` of the Thymeleaf project adds the dialect `sec:`, with which a template reads the `Authentication` of the request itself:

- `sec:authentication="name"` writes a property of the `Authentication`, such as the name of the user who is signed in;
- `sec:authorize="isAuthenticated()"` or `sec:authorize="hasRole('ADMIN')"` renders an element only if the expression of Spring Security is true, such as a sign-out button for a signed-in user and a sign-up link for an anonymous one.

Spring Boot registers the dialect without configuration as soon as the library is on the classpath (`ThymeleafSecurityDialectConfiguration` of `ThymeleafAutoConfiguration`), and Spring Initializr adds the library whenever Thymeleaf and Spring Security are selected together. The suffix `6` names the generation of Spring Security that the library was written for; Spring Initializr adds the same library for Spring Boot 4.2 with Spring Security 7. Without the dialect, a controller puts the same data into the model of each view, or a `@ControllerAdvice` with a `@ModelAttribute` method puts it into the model of every view at once. The dialect suits what every page shows the same way, such as a header with the name of the user and a sign-out button; the rules of the application, such as who may change a note, stay in the services and are not repeated in a template.

## Permissions in a page and in an API

A page or a client hides what the user may not do, while the service still refuses it; hiding a button is a convenience, never the protection. What decides the visibility depends on the kind of permission.

- A global role, an authority of the `Authentication` such as `ROLE_ADMIN`, is known to Spring Security, so `sec:authorize="hasRole('ADMIN')"` checks it in a template.
- A permission on one object, such as a role of a user on a note, is a rule of the application, which Spring Security does not know: an expression such as `hasRole` cannot tell whether the user may edit this note. The service that returns the object returns with it what the user may do, such as the role of the user on the note or a list of the allowed actions, and the template shows a button with `th:if`. `sec:authorize-acl` checks such permissions only with Spring Security ACL, which keeps them in tables of its own.

A REST API has no templates: it returns data, and the client decides what to show. It tells the client what the user may do in one of these ways, all of which keep the decision in the service:

- the representation of the resource carries the role of the user or the allowed actions, the same data the service gives to a template;
- hypermedia, such as HAL with Spring HATEOAS, puts a link such as `edit` or `delete` into the representation only when the action is allowed, so the client follows links instead of knowing the rules;
- the token carries the global roles or scopes, which a client may read to hide whole sections, while permissions on objects stay in the representations;
- the client tries the action and handles `403 Forbidden`.

## Sources

- [Spring Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html), Spring Boot reference
- [Getting Started](https://docs.spring.io/spring-security/reference/servlet/getting-started.html), Spring Security reference
- [Form Login](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/form.html), Spring Security reference
- [Authorize HttpServletRequests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html), Spring Security reference
- [DefaultLoginPageGeneratingFilter](https://github.com/spring-projects/spring-security/blob/main/web/src/main/java/org/springframework/security/web/authentication/ui/DefaultLoginPageGeneratingFilter.java) and [WebSecurity](https://github.com/spring-projects/spring-security/blob/main/config/src/main/java/org/springframework/security/config/annotation/web/builders/WebSecurity.java), source code of Spring Security
- [ThymeleafAutoConfiguration](https://github.com/spring-projects/spring-boot/blob/main/module/spring-boot-thymeleaf/src/main/java/org/springframework/boot/thymeleaf/autoconfigure/ThymeleafAutoConfiguration.java), source code of Spring Boot
- [Thymeleaf Extras Spring Security](https://github.com/thymeleaf/thymeleaf-extras-springsecurity), README of the library
