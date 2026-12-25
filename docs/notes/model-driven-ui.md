# User interface and its models

This note describes how the pages of the application are built, which representations of the same data other clients will get, and why the generation of forms from a description in Java was tried and given up. The decisions for the first stage are in its `README.md`.

State on 14 December 2026: the pages of sign-in, sign-up and sign-out of `01-monolith` are built in the way of the Spring PetClinic. A user interface driven by models written in Java, in which a form described its own fields, worked in the project before and was replaced.

## The principle

```
domain and database → service → controller → model of Spring MVC → template → HTML
```

- The controller puts the data of the page and the object of its form into the model of Spring MVC; it contains nothing of HTML.
- The template of a page holds what belongs to this page: its texts as keys of the messages, its arrangement, its fields and its buttons. The frame that every page shares is the fragment `layout`.
- A form object does not follow the database: it refers neither to an entity nor to a table. The form and the storage share only the rules of a value, such as those of `Username`, so that a form cannot accept what may not be stored. In this the project departs from the PetClinic, which binds the entity itself.
- Every form has its form object, even if the object has no fields.
- HTML is built on the server: the browser receives a finished page, which needs no JavaScript, is shown at once and is readable by search engines, the navigation works with ordinary addresses, and Spring Security works without a REST API in between.

## The markup of a form

Each page holds the whole markup of its form, the fields included:

```html
<div class="mb-3">
    <label for="username" class="form-label" th:text="#{signup.username}">Username</label>
    <input type="text" id="username" class="form-control" th:errorclass="is-invalid" th:field="*{username}" required autofocus>
    <div class="invalid-feedback" th:errors="*{username}"></div>
</div>
```

The classes are those of Bootstrap. The PetClinic shares the markup of a field through the fragment `inputField`; the project does not, because later forms, such as the form of a note, need fields with a different markup, and a shared fragment would either gain conditions or hold them back. The price is the repeated markup of two fields in sign-up and sign-in. The same holds for other elements, such as a list or a header: each gets markup of its own.

A value of a type other than a string needs care: a date was shown again in the format of the language, `1/2/00`, which an input of the type `date` does not accept.

### Pages composed from parts

A page can be seen as a composition of parts, as is usual with React. Atomic Design by Brad Frost names five levels, which the pages of the project already have:

| Level | In the project |
|---|---|
| atom | an input, a label, a button |
| molecule | a field of a form: the label, the input and its error |
| organism | the header, a form |
| template | the fragment `layout` |
| page | `users/signup.html`, `users/login.html` |

The parts can be put together in three ways:

1. The parts and their composition are HTML: fragments of Thymeleaf, which take parameters and other fragments, as `layout` does. This is the present way; it is not an interface in code.
2. The parts are HTML and are composed in Java. The forms that described their fields in Java worked like this and were given up, because every part lived in two places, a class and a template, whose connection the editor did not see. Spring ViewComponent is a library for this way; with the version 0.9.1 and 233 stars it is little known.
3. The parts and their composition are code: a part is one function or class, as in React, Compose HTML or Vaadin. An interface in code is natural only here.

A molecule can leave its input open: a fragment for a field would take the input as a parameter and hold only the label, the spacing and the error, so fields with a different markup would not hold it back, which was the reason to remove `inputField`. This is an idea that was neither tried nor decided; the form of a note will show whether the repetition is worth it.

## Pages now, data for clients later

The service stays the common part, and what follows it may change:

```
              now:    → controller of the pages → Thymeleaf on the server → HTML → browser
… → service
              later:  → REST and its alternatives → client → screen
```

| | HTML built on the server | Data sent to a client |
|---|---|---|
| who builds the screen | the server | the client, such as React or a mobile application |
| what is sent | a finished page | data |
| how it is sent | HTTP | REST, GraphQL, gRPC, Server-Sent Events, WebSocket |

Data may be sent to a client in two ways:

1. The model of the interface itself: the server sends the title, the messages and the fields, and the client only draws them. This is server-driven UI. A new screen needs no new version of the client, but the API is tied to the screens.
2. The data of the domain: the server sends a note, and the client builds the model of its screen itself. The API does not depend on screens and serves any client, but every client repeats a part of the work.

The REST API of 01 follows the second way in the present plan, and its contract is fixed in 19. The two ways can live side by side, as an API of the data and another one of the screens. The choice is not made now; both stay open as long as the services return plain data without anything of a page.

## A model for a client

A model of the interface, the data prepared for one kind of client, is not one for all cases: it answers the question of that client. The paths divide after the service; everything before it, the rules, the permissions and the data, is common:

```
                              → controller of the pages   → data of a page           → HTML         → browser
domain and database → service → controller for a phone    → model of a screen        → JSON         → application
                              → listener of events        → model of a notification  → push, email  → device
```

A part of the server that serves one kind of client is known as Backend for Frontend.

- Models are divided by what a client needs, not by its device: two clients with the same content share a model. A page shows a whole note with its actions, a list on a phone the beginning of the text and the date, a notification one line and a link. A narrow and a wide screen get the same page, arranged by the style sheet, and the way of delivery alone needs no second model.
- A client is told apart by the address it calls, not by a guess from its `User-Agent`, which is easily forged and often changes.
- What is common is composed from parts, such as the author of a note, while the models as a whole stay independent of one another.
- A model takes no decision of the application: it says what is shown to this client, while what is allowed, such as deleting a note, is decided by the service, and the model only carries the answer. Otherwise two clients would one day decide differently.
- A model is written in the stage that brings its interface, never in advance.

## Own and third-party clients

A representation, in the broad sense that REST gives the word, is the form in which data are given to the one who asks for them, a person or a program. One entity has many representations, and a model of the interface is one kind of them. How precise a representation is depends on who controls the client:

| Kind of client | Own | Third-party |
|---|---|---|
| page built on the server | data of the page | no such case: the application builds its pages itself |
| web application in the browser, mobile or desktop application | fitted to its screens | public model |
| service | fitted to its task: data or an event, without anything of a screen | public model |

- An own client may be given a finished answer to its question, because its needs are known and the two sides change together. The kind of the client matters here. The table shows what is possible, not what is required: own clients with the same needs share a model, and an own client starts with the public API and gets a model of its own only when a concrete shortcoming is seen, such as three requests for one screen.
- A third-party client gets the data of the domain, from which it builds what it needs: the whole text rather than its beginning, a date in a standard format rather than "yesterday", the code of an error and not only its text. Its kind does not matter, so there is one public model for all of them, and a new kind of client changes nothing in the application.
- The public model is general, but not looser: it is documented, its contract is fixed, and it grows only by addition. The less a client is controlled, the closer its model comes to this. An own mobile application lies in between, because old versions stay installed, and so do own services, which are not updated at the same moment.
- No representation exposes an entity of JPA, because a change of a table would break a client.
- An address meant for an own client is not protected by that: anyone can call it, so the service checks the permissions for every client, and the answer holds nothing superfluous.

The password of a user is in no representation, as explained in [passwords-and-apis.md](passwords-and-apis.md).

In the plan the public model is the REST API of 01 with its contract fixed in 19, and GraphQL in 69 lets a client choose the fields; between own services stand the events of 56 and 57, the contracts of 62 and gRPC in 70.

## Where an error is shown

An error may arise in any layer. The layer reports it in its own language, and the page shows it without knowing the layer. The errors are divided by what the user can do:

| Kind | Where it lives | Example |
|---|---|---|
| error of a field | `BindingResult`, at the field | a taken username, a short password |
| error of the form | `BindingResult`, at the whole form | a rule that concerns several fields |
| error reported by Spring Security after a redirect | a parameter of the address, for which the template shows a message | a failed sign-in, whatever its cause |
| request rejected before the form | the error page | `403` for an outdated CSRF token |

An unknown username and a wrong password are not told apart on the page, because the difference would help to find existing names. Inside the application the original `UsernameNotFoundException` stays the cause of the common `BadCredentialsException` (Spring Security 7.2.0). The protection is partial, because sign-up says that a name is taken.

## The alternatives

| Alternative | Why it was rejected |
|---|---|
| every page with its full markup, as in the reference of Spring Security | the pages of one user flow can drift apart unnoticed |
| a form that describes its fields in Java, from which a fragment of Thymeleaf builds it, and a class for every page with its title and messages | worked, with the same HTML, but is unnatural for Thymeleaf, which starts from a template and fills it with data: the types of the fields had to be compared as strings, the editor needed hints for every variable, and a constant text went through Java to reach the screen |
| j2html, which builds HTML in Java | natural for a description in Java and tried with the same HTML for every path, but the library is little known, and the project chooses among the most popular tools |
| JTE, templates with typed parameters | little known as well, still a template, and its documentation describes no binding of forms |
| Compose HTML with Spring MVC, HTML described in Kotlin | tried and has what is wanted, but is an experiment without a release; a stage of its own replaces Thymeleaf with it once it is stable |
| Groovy Markup Templates, HTML described in Groovy | tried and works, but is little known, and Spring itself prepares Compose HTML for the same purpose |
| HtmlFlow, HTML described in Java | not tried: maintained, with the release 5.2.2 of November 2026 and a PetClinic of its own on Spring, but hardly used |
| kotlinx.html, HTML described in Kotlin | not tried: a second language in the first stage, and the form support has to be written by hand |
| Vaadin, whose screens are written in Java | hides the Spring MVC that the first stage is to show, keeps the state of the screens on the server and sends no content in its first answer; the section below weighs it |
| React and similar libraries | need a client application and an API, and a server of their own to send finished HTML; React comes in 50 as a stage of its own |
| Spring HATEOAS, whose `PropertyUtils` reads a class with its constraints and whose `@InputType` names the kind of a field | tried and works, but it is the wrong tool: it describes the actions of a REST API to a client program, and a whole library would serve one side function |
| annotations on the fields, such as `@Order`, read through reflection | more machinery than a method that returns a list |
| building the form from the JPA entity | the entity holds what is stored, such as a hash, rather than what is typed, and the interface would depend on the database |
| a common parent of `SignUpForm` and `LoginForm` | the fields have equal names but different meanings: one name is chosen, the other one named |
| Formaker, a dialect of Thymeleaf that expands a form from a bean | found by a search, not tried: its page offers no published package |

Spring MVC and Thymeleaf have no generator of a form from a class; they bind a form to its object.

## An interface in code with finished HTML

An interface described in code rather than in templates, as in SwiftUI, Jetpack Compose or React, is wanted by the user. It should also send finished HTML from the server, which a search engine reads without running scripts, work with Spring Boot and Spring Security, run in several instances, be popular and be maintained. Compose HTML comes closest, but has no release yet; of the released tools that work inside a Spring Boot application none was found to have all of this, so with them one of the wishes has to be given up:

| Tool | Latest release | Finished HTML | Interface in code | Configured by Spring Boot | Forms connected with Spring Security | Popular for the pages of a Java application |
|---|---|---|---|---|---|---|
| Thymeleaf | 3.1.7, November 2026 | yes | no, templates | yes | yes | yes |
| Compose HTML with Spring MVC | none, a snapshot and an early access preview | yes | yes, Kotlin | needs no configuration | by hand, one common function | Compose is, on Android; the integration is new |
| Groovy Markup Templates | 6.0.1, November 2026 | yes | yes, Groovy | yes | by hand | no |
| kotlinx.html | 0.12.0, January 2025 | yes | yes, Kotlin | no | by hand | no |
| j2html | 1.6.0, June 2022 | yes | yes, Java | no | by hand | no |
| Vaadin Flow | 25.4.0, December 2026 | no | yes, Java | yes, by its own starter | yes, by `VaadinSecurityConfigurer` | yes |

React rendered on the server, usually with Next.js, has finished HTML, an interface in code, popularity and support, but it works next to Spring Boot rather than inside it: it needs a server of its own, usually Node.js, and an API. The releases are those of Maven Central on 2026-12-14; the popularity is an estimate from experience, not a measurement.

- "By hand" concerns only the forms. Sign-in, the session and the protection of the addresses work with every tool, because Spring Security checks a request before the page is built. The token against CSRF is added by itself only where the view technology uses `RequestDataValueProcessor`, as Thymeleaf does.
- Spring Boot 4.2.0 has starters for FreeMarker, Groovy Markup Templates, Mustache and Thymeleaf. Spring Initializr offers Vaadin for 4.2.0 as well, but JTE only for versions before 4.2.0.
- Vaadin Flow and React without rendering on the server share the weakness of a single-page application: the first answer holds no content, and nothing works without JavaScript. Google is said to index such pages, while other search engines may not. For React the weakness has a remedy, rendering on the server.
- Vaadin spares the API and the second language, and its views can be protected by annotations. What it costs, and where its own documentation recommends another tool, is described below.
- The argument of search engines is weak for this application, because the notes are behind sign-in and only the home page, sign-in and sign-up are public. A mixture, public pages with Thymeleaf and the screens behind sign-in with Vaadin, is possible, but would add a second way to build pages before React.

### One tool or two

No single tool meets every wish; each candidate lacks one:

| Tool | Interface in code | Finished HTML, search engines | Mature, ready for production | Integrated officially with Spring Boot | Popular |
|---|---|---|---|---|---|
| Vaadin | yes | **no** | yes | yes, by its own starter | yes |
| Thymeleaf | **no** | yes | yes | yes | yes |
| Compose HTML | yes | yes | **no** | experiment | **no** |
| Groovy Markup Templates | yes | yes | yes | yes | **no** |

Two tools in one application meet them together, because search engines matter only for the public pages. The proposal, which is not decided:

| Pages | Tool |
|---|---|
| home, sign-up, sign-in | Thymeleaf |
| a note opened by a link (08) | Thymeleaf: it opens at once and keeps no state on the server |
| the notes and everything else behind sign-in | Vaadin |

The stage 01 would stay with Thymeleaf and show Spring MVC, and a stage of its own right after it would bring Vaadin, as the project introduces an external technology after the way of Spring. The price:

- Vaadin updates an open screen from the server itself, so Server-Sent Events (14), WebSocket (15) and Redis Pub/Sub (35) have to be reconsidered for the pages;
- several instances (34) need sticky sessions, and a common session in Redis alone is not enough for the state of the screens;
- every finished stage with Vaadin needs a new minor version about every three months to keep receiving free fixes;
- React (50) later replaces these screens as a whole.

A progressive web application is no reason against Vaadin, by its documentation:

| Function | Vaadin |
|---|---|
| installation (28) | yes: the annotation `@PWA` creates the manifest, the service worker and the icons |
| a page for a missing connection (28) | yes, by `offlinePath` |
| Web Push (53) | yes, by the module `flow-webpush`, so it would be possible before React |
| reading and editing without a connection (52) | not with views in Java, only with views in TypeScript or React; 52 comes after React in any case |

If the owner of a note can publish it for search engines, which is an open question of ADR 0001, the published page needs finished HTML. It would be built with Thymeleaf, while the note is edited in Vaadin; Vaadin alone for the whole application is then excluded.

The pair was not tried in this project. Before the plan changes, a trial on a copy has to show a common sign-in through Spring Security, the home page with Thymeleaf, the list of notes with Vaadin, and an installed application that covers the pages of both. With this pair the stage of Compose HTML would no longer be needed; an interface that is wholly in code and in one tool has to wait for the release of Compose HTML.

### Why a released tool is missing

This is an explanation of the project, not a statement of a source. The strength of an interface in code is the state: the screen is a function of the data and is drawn again when they change. The state has to live somewhere: in the browser, which needs JavaScript and an API, as in React, or on the server, which then remembers every open screen, as in Vaadin. A server that sends a page and forgets it keeps no such state, so only another notation for HTML remains, for which a small library is enough. Java also lacks the means that make such a notation readable in Kotlin, Swift and JSX, and templates with fragments had already solved the task when React made the approach popular.

### Use, maturity and stability

The figures were taken on 2026-12-14. The projects are public ones on GitHub that name the tool in a build file of Maven or Gradle; the search gives approximate numbers, includes study projects and does not see the private projects of companies. A star marks a figure of Maven alone.

| Tool | Projects | Commits in a year | State |
|---|---|---|---|
| Thymeleaf | about 266,000 | 111 | stable, 85 versions in Maven Central |
| Vaadin | about 5,000 | 1,976 | stable |
| kotlinx.html | about 1,100 | 2 | hardly developed |
| Groovy Markup Templates | about 630* | not counted | stable, supported by Spring Boot |
| j2html | about 500* | at most 1 | hardly developed |
| HtmlFlow | about 30* | 330 | developed, hardly used |
| Compose HTML, the early access preview | about 35 | the integration with Spring began in October 2026 | experiment |

- On Stack Overflow 54 questions about Thymeleaf and 49 about Vaadin were asked since the beginning of 2025, while j2html has 19 and kotlinx.html 18 in all years. The developer survey of Stack Overflow of 2026 lists neither Thymeleaf nor Vaadin.
- The database OSV knows three vulnerabilities of Thymeleaf, all of 2026 and all in its expression language: CVE-2026-40477 and CVE-2026-40478, fixed in 3.1.4, and CVE-2026-41901, fixed in 3.1.5. None is known for 3.1.7, which the project uses. The version therefore has to be kept up to date, and an expression is never built from what a user typed. Compose HTML has no expression language, so by the words of Spring it is immune to such an injection by design.
- No report of a company that runs Compose HTML or kotlinx.html with Spring in production was found.
- Of the older frameworks, Apache Wicket has starters for Spring Boot 4 but keeps its markup in HTML files; JavaServer Faces with JoinFaces uses pages in XHTML, and its table of compatibility ends with Spring Boot 4.1; the starter of ZK expects markup files `.zul` by default and is little known.

### Vaadin according to its own documentation

The page "When to Use Vaadin" of the documentation, read on 2026-12-14, describes Vaadin as "designed for business applications that users log in to", such as internal tools, back-office systems and portals for customers and partners. It recommends another tool, at least for a part of the application, when one of the following is a main requirement, and most of them are in the plan of this project:

| Requirement | In this project |
|---|---|
| ranking in search engines: Vaadin "doesn't render pages to HTML on the server for search engines", neither its views in Java (Flow) nor those in React | wanted of the pages |
| use without a connection, or mainly on a phone | 52; 28 and 54 |
| an immediate answer to every keystroke, such as an editor in real time | 51 |
| a public API for mobile applications and partners, with which the benefit of having no API mostly disappears | from 01 |
| large volumes of anonymous visitors, or an interface designed in every detail | not a requirement now |

- The server keeps the interface of every open tab in memory, 50 to 1000 KB for a concurrent user by the figures of Vaadin, and every interaction that runs Java code is a round trip.
- Several instances work, but need sticky sessions. When a server stops, its users lose what they have not saved, unless the sessions are replicated, which requires the state of the interface to be serializable.
- The views in React that Vaadin offers next to Flow keep their state in the browser and avoid these costs, but bring TypeScript.
- The framework and its core components are free under the Apache License 2.0; some components and tools need a subscription.
- In the survey of Vaadin of 2026, 67% of 691 respondents build internal applications. No independent figure of its share among Java developers was found.

- The documentation describes how to add Vaadin to an existing Spring Boot application. Spring MVC gets every request first and Vaadin the rest, or Vaadin gets a path of its own through `vaadin.url-mapping`; its views call the services directly. `VaadinSecurityConfigurer` sets up the login view, the protection against CSRF and the access to the views in a filter chain of its own, and the other paths need rules of their own. It was not tried in this project.
- A minor version is released every three months, and its free maintenance ends one month after the next one. A finished stage of this project is frozen, so a stage with Vaadin would need a new minor version every few months to keep receiving fixes.

Independent articles agree on the use: Nicolas Fränkel recommends Vaadin for regular business applications with forms, and Vue or Alpine where an API is offered from the start.

### Compose HTML

On 8 December 2026 the blog of Spring announced `spring-compose-html`, an experimental integration of Compose HTML with Spring MVC and Spring WebFlux, made by Sébastien Deleuze together with JetBrains. A page is a function in Kotlin in the style of Jetpack Compose; a controller in Java calls it and returns the `View` of Spring MVC that it creates. The server sends finished HTML without JavaScript, keeps no state of the screen, and parts of a page can later be made interactive in the browser by the same code. The post names it an alternative to Thymeleaf and Vaadin, and Dan Vega rewrote the Spring PetClinic with it, the controllers, the entities and the validation staying in Java.

It was tried on a copy of `01-monolith` with Spring Boot 4.2.0 and PostgreSQL, with Compose HTML 0.0.2+dev8 and Kotlin 2.4.21: the home page, sign-up and sign-in with the header.

- Sign-up, sign-in, sign-out, the username in the header, the texts in the language of the user and the errors of the fields worked. A form without the token against CSRF was answered with `403`.
- The text and the attributes are escaped by default: a script typed as the username stayed a text.
- Spring Boot needs no configuration, because the controller returns a `View`; the build needs the plugins of Kotlin and Compose and the repository of development versions of JetBrains.
- The token is not added by itself. One function that builds every form with `POST` adds it, so no form repeats it.
- The view ignores the model of Spring MVC and takes its data as parameters, so what `LayoutControllerAdvice` gives every page has to be passed to the page by the controller.
- The services, the form objects, the model and the schema stayed unchanged; the pages and the controllers changed.

Not tried: MySQL, the error page, the tests of the pages and the support of the editor.

It is not used yet, because there is no release, its authors announce that the interface will change, and a finished stage has to build at any time. Spring promises nothing: the post says that the integration will be considered for Spring Framework once Compose HTML is a stable module, and the issue about it is assigned to 7.x without a date. JetBrains called its own article of August 2026 "an exploration instead of an official commitment". If no release comes, the interface in code still arrives with React in 50.

### Groovy Markup Templates on trial

The layout, the home page, sign-up and sign-in were written with Groovy Markup on a copy of `01-monolith`, with Spring Boot 4.2.0 and PostgreSQL; the controllers, the services and the form objects stayed as they were. Sign-up, sign-in, the username in the header, the texts in the language of the user and the errors of the fields worked, and a form without the token was answered with `403`. A field looks as follows:

```groovy
div(class: 'mb-3') {
    label(for: 'username', class: 'form-label', text('signup.username'))
    input(type: 'text', id: 'username', name: 'username', value: username.displayValue)
    username.errorMessages.each { message -> div(class: 'invalid-feedback', message) }
}
```

What the project would have to do itself:

- a base class of the templates, about 40 lines (`spring.groovy.template.base-template-class`), which gives them the texts, the addresses, the values and errors of the fields through `RequestContext` of Spring MVC, and the token;
- the token in every form with `POST`, for which the attributes of the request are exposed to the template (`spring.groovy.template.expose-request-attributes`);
- escaping, which is off by default and has to be switched on (`spring.groovy.template.auto-escape=true`), because otherwise a text typed by a user could bring a script into the page. With it, and with double quotes around the attributes (`spring.groovy.template.use-double-quotes=true`), a script typed as the username stayed a text.

Not tried: MySQL, the sign-out and error pages, the tests of the pages and the support of the editor.

## The course of the reasoning

1. The question was what the forms of sign-in, sign-up and sign-out have in common. The first answer compared their code, found a different binding and advised against sharing anything.
2. The user pointed out that the forms belong to one family: they serve one user flow and one purpose, the account of a user. The question changed from saving lines to keeping the pages alike when one of them changes. The claim that a common field needs a condition for sign-in was checked and proved wrong.
3. The user required that the set of fields and errors and the markup and the styles may change later. It followed that a page must know neither the markup nor the classes.
4. A form was recognised as a representation: a thing of real life is reflected in a model, and the model is reflected in a view. Sign-up, sign-in and sign-out got models of their own, and the rule became that every form has one, even without fields.
5. The flows were run one by one, with the DBMS stopped as well. Sign-in answered a failure of the DBMS with "Invalid credentials" to a user with the right password, which was corrected in the project, and the gaps listed in the open questions of `01-monolith/README.md` were found.
6. The user asked for forms built by a tool from the description in the model rather than by repeated markup. The assistant had advised against it as a generator to be written and maintained; a prototype with Spring HATEOAS showed that little code is needed.
7. The user rejected Spring HATEOAS as the wrong tool and proposed a description in a Java class from which Thymeleaf builds the form. The prototype became simpler and lost the dependency.
8. The approach was generalised to a user interface driven by its model, independent of the database and rendered on the server by any suitable renderer. The question what may stand in the place of the renderer showed that the kinds `"text"` and `"password"` were values of HTML inside the model, and the enum `FieldType` replaced them.
9. The user extended the approach from forms to pages: every existing and future page needs a model that holds the whole content needed for its HTML, rendered on the server. This replaced the earlier advice to keep constant texts in the templates.
10. The user added that different devices, and possibly different ways of delivery, will have models of the interface of their own. The content was taken as the criterion for a separate model.
11. The user set two modes side by side: the model of the interface with HTML built on the server now, and with REST and its alternatives later. The assistant had kept the REST API apart from the models of the interface; sending the model itself, server-driven UI, was recognised as the second possible way, and the choice was left open.
12. The user concluded that the model differs with the client that asks. The paths divide after the service, and no model decides what is allowed.
13. The user distinguished own clients from third-party ones: a service, a page or an application of the project gets a precise representation, while a third-party client gets general data to show in its own way. The assistant narrowed "representation" to the screen; the user meant it in the broad sense, in which a model of the interface is only one kind of representation.
14. The user required that the markup of Spring Security stays and that later forms and other elements may differ from those of the pages of an account in look and content.
15. The model-driven pages were built in the project. The user found that the solution is not natural for Thymeleaf and was ready to replace the tool; j2html, JTE and Vaadin were tried on copies.
16. The user limited the choice to the most popular tools. Among them only Thymeleaf sends finished HTML without an API, so not the tool but the approach changed: the user chose the way of the Spring PetClinic. The separate representations for other clients remain.
17. The fragment `inputField`, taken over from the PetClinic, was removed at the request of the user, because later forms need fields with a different markup.
18. The header, the home page and Bootstrap were taken over from the PetClinic, so the markup of Spring Security was given up.
19. The question returned whether an interface in code with finished HTML and ready support of Spring Boot and Spring Security exists. Groovy Markup Templates were added to the comparison, and no tool was found that has everything. The assistant had measured the popularity of Vaadin against React; the user objected that React serves any backend, and the popularity is now compared within the same environment. Thymeleaf stays, for other reasons than popularity.
20. The user confirmed the wish for an interface in code. The assistant first advised j2html, then withdrew the advice, because its latest release is of June 2022. Groovy Markup Templates, rejected before without a trial, were tried and met every condition but popularity. The choice between them and Thymeleaf is open.
21. The official documentation of Vaadin and articles about it were read at the request of the user. The documentation itself recommends other tools for search engines, work without a connection, editing in real time and a public API, which confirmed the rejection.
22. The assistant had answered from memory that no suitable tool exists. A search on the web, requested by the user, found Compose HTML with Spring MVC, announced six days before. It was tried on a copy with Spring Security and has what the user wants except a release, so the pages stay with Thymeleaf for now and move to Compose HTML in a stage of its own.
23. The user asked for the use, the maturity and the stability of the tools, and the figures confirmed the decision. The user regretted the rejection of Vaadin, which is mature and widely mentioned. The assistant corrected its reasons: work without a connection and editing in real time do not speak for Thymeleaf against Vaadin, because React brings both. It named a closed section on Vaadin next to the pages of Spring MVC as a possible use; nothing is decided about it.
24. The user required that the pages found by a search are opened and read rather than judged by their excerpts. The reading showed that Spring only considers the inclusion of Compose HTML, and how short the free maintenance of a version of Vaadin is.
25. The user asked about pages composed from elements in code, as atoms, molecules and organisms. The present fragments already form such levels, but only a tool whose parts are code makes the composition in code natural.
26. The user asked for an interface in code that is officially supported, mature and popular, at first without and then with finished HTML for search engines. The assistant answered that only Vaadin meets the first list and no single tool the second one, and proposed Thymeleaf for the public pages and Vaadin behind sign-in. The user has not decided yet.

## The next step

When 01 is finished and before the next stage is copied, choose the tool for the interface in code: check whether Compose HTML has been released, try Thymeleaf with Vaadin on a copy and decide. The user asked to be reminded of this choice. In 01 the pages of the notes are built with Thymeleaf in either case, the form of a note with markup of its own. When Compose HTML and its integration with Spring are released, find the place of the stage that replaces the templates with it.

## Sources

- [Atomic Design, chapter 2](https://atomicdesign.bradfrost.com/chapter-2/), Brad Frost; [Thymeleaf Page Layouts](https://www.thymeleaf.org/doc/articles/layouts.html), Thymeleaf; [Spring ViewComponent](https://github.com/tschuehly/spring-view-component)
- [Fullstack rendering with Spring and Compose HTML](https://spring.io/blog/2026/12/08/fullstack-rendering-with-spring-and-compose-html/), Spring; [spring-compose-html](https://github.com/sdeleuze/spring-compose-html), the integration; [issue 37664](https://github.com/spring-projects/spring-framework/issues/37664) about its place in Spring Framework
- [Exploring Compose HTML for Server Side Rendering](https://blog.jetbrains.com/kotlin/2026/08/exploring-compose-html-for-server-side-rendering/), JetBrains
- [Spring PetClinic, Compose HTML Edition](https://github.com/danvega/spring-petclinic-compose-html), Dan Vega
- [Add a Vaadin UI to an Existing Application](https://vaadin.com/docs/latest/getting-started/existing-application) and [Vaadin Spring Configuration](https://vaadin.com/docs/latest/flow/integrations/spring/configuration), Vaadin documentation
- [How to Render Server-Side HTML with Spring MVC and Compose HTML](https://docs.bswen.com/blog/2026-12-09-server-side-html-spring-mvc-compose-html/), an independent article that warns against its use in production
- [HtmlFlow](https://github.com/xmlet/HtmlFlow), [wicket-spring-boot-starter](https://github.com/danielbartl/wicket-spring-boot-starter), [JoinFaces](https://github.com/joinfaces/joinfaces) and [ZK Spring Boot](https://github.com/zkoss/zkspringboot), the descriptions of the projects
- [Technology, Stack Overflow Developer Survey 2026](https://survey.stackoverflow.co/2026/technology/data) and [OSV](https://osv.dev/), the database of vulnerabilities
- [Progressive Web Applications](https://vaadin.com/docs/latest/flow/configuration/pwa) and [Web Push Notifications](https://vaadin.com/docs/latest/flow/configuration/webpush), Vaadin documentation
- [When to Use Vaadin](https://vaadin.com/docs/latest/building-apps/architecture/when-to-use-vaadin), [How Vaadin applications handle state, threads, and latency](https://vaadin.com/docs/latest/building-apps/architecture/runtime-model), [distributed deployment](https://vaadin.com/docs/latest/flow/production/distributed-deployment) and [licensing](https://vaadin.com/docs/latest/building-apps/architecture/licensing-and-maintenance), Vaadin documentation
- [Vaadin Scalability](https://vaadin.com/scalability) and [the community survey of 2026](https://blog.vaadin.com/vaadin-2026-community-survey-what-java-developers-told-us), Vaadin
- [Vaadin & SEO](https://vaadin.com/forum/t/vaadin-seo/178440), Vaadin Forum
- [Summary of the AJAX frameworks comparison](https://dev.to/nfrankel/summary-of-the-ajax-frameworks-comparison-1a8o), Nicolas Fränkel
- [Groovy Markup](https://docs.spring.io/spring-framework/reference/web/webmvc-view/mvc-groovymarkup.html), Spring Framework reference
- [Cross Site Request Forgery](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), Spring Security reference
