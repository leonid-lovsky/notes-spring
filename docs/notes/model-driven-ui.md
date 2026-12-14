# User interface and its models

This note describes how the pages of the application are built, which representations of the same data other clients will get, and why the generation of forms from a description in Java was tried and given up. The decisions for the first stage are in its `README.md`.

State on 14 December 2026: the pages of sign-in, sign-up and sign-out of `01-monolith` are built in the way of the Spring PetClinic. A user interface driven by models written in Java, in which a form described its own fields, worked in the project before and was replaced.

## The principle

```
domain and database → service → controller → model of Spring MVC → template → HTML
```

- The controller puts the data of the page and the object of its form into the model of Spring MVC; it contains nothing of HTML.
- The template of a page holds what belongs to this page: its texts as keys of the messages, its arrangement, its fields and its buttons. The frame that every page shares is the fragment `layout`.
- A form object does not follow the database: it refers neither to an entity nor to a table. The form and the storage share only the rules of a value, such as `@Username`, so that a form cannot accept what may not be stored. In this the project departs from the PetClinic, which binds the entity itself.
- Every form has its form object, even if the object has no fields.
- HTML is built on the server: the browser receives a finished page, which needs no JavaScript, is shown at once and is readable by search engines, the navigation works with ordinary addresses, and Spring Security works without a REST API in between.

## The markup of a form

Each page holds the whole markup of its form, the fields included:

```html
<div class="mb-3">
    <label for="username" class="form-label">[[#{signup.username}]]</label>
    <input type="text" id="username" class="form-control" th:errorclass="is-invalid" th:field="*{username}" required autofocus>
    <div class="invalid-feedback" th:errors="*{username}"></div>
</div>
```

The classes are those of Bootstrap. The PetClinic shares the markup of a field through the fragment `inputField`; the project does not, because later forms, such as the form of a note, need fields with a different markup, and a shared fragment would either gain conditions or hold them back. The price is the repeated markup of two fields in sign-up and sign-in. The same holds for other elements, such as a list or a header: each gets markup of its own.

A value of a type other than a string needs care: a date was shown again in the format of the language, `1/2/00`, which an input of the type `date` does not accept.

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

The REST API of 17 follows the second way in the present plan, and its contract is fixed in 19. The two ways can live side by side, as an API of the data and another one of the screens. The choice is not made now; both stay open as long as the services return plain data without anything of a page.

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

In the plan the public model is the REST API of 17 with its contract fixed in 19, and GraphQL in 69 lets a client choose the fields; between own services stand the events of 56 and 57, the contracts of 62 and gRPC in 70.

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
| Groovy Markup Templates, HTML described in Groovy | configured by Spring Boot, but little known, and the pages would be written in another language |
| Vaadin, whose screens are written in Java | hides the Spring MVC that the first stage is to show, keeps the state of the screens on the server and sends no content in its first answer; the section below weighs it |
| React and similar libraries | need a client application and an API, and a server of their own to send finished HTML; React comes in 50 as a stage of its own |
| Spring HATEOAS, whose `PropertyUtils` reads a class with its constraints and whose `@InputType` names the kind of a field | tried and works, but it is the wrong tool: it describes the actions of a REST API to a client program, and a whole library would serve one side function |
| annotations on the fields, such as `@Order`, read through reflection | more machinery than a method that returns a list |
| building the form from the JPA entity | the entity holds what is stored, such as a hash, rather than what is typed, and the interface would depend on the database |
| a common parent of `SignUpForm` and `LoginForm` | the fields have equal names but different meanings: one name is chosen, the other one named |
| Formaker, a dialect of Thymeleaf that expands a form from a bean | found by a search, not tried: its page offers no published package |

Spring MVC and Thymeleaf have no generator of a form from a class; they bind a form to its object.

## An interface in code with finished HTML

An interface described in code rather than in templates, as in SwiftUI, Jetpack Compose or React, would suit the project if it also sent finished HTML from the server, which a search engine reads without running scripts, and worked with Spring Boot and Spring Security without additional code. No known Java tool has all of this, so one of the wishes has to be given up:

| Tool | Finished HTML | Interface in code | Configured by Spring Boot | Forms connected with Spring Security | Popular for the interface of a Java application |
|---|---|---|---|---|---|
| Thymeleaf | yes | no, templates | yes | yes | yes |
| Groovy Markup Templates | yes | yes, Groovy | yes | by hand | no |
| j2html | yes | yes, Java | no | by hand | no |
| Vaadin Flow | no | yes, Java | yes, by its own starter | yes, by `VaadinSecurityConfigurer` | yes |
| React rendered on the server | yes | yes, JavaScript | no, runs on a server of its own, usually Node.js | through an API | a client for any backend, not compared here |

- "By hand" concerns only the forms. Sign-in, the session and the protection of the addresses work with every tool, because Spring Security checks a request before the page is built. The token against CSRF is added by itself only where the view technology uses `RequestDataValueProcessor`, as Thymeleaf does; elsewhere it is added to every form, with the typed values and the errors, by a common method of the application.
- Spring Boot 4.2.0 has starters for FreeMarker, Groovy Markup Templates, Mustache and Thymeleaf. Spring Initializr offers Vaadin for 4.2.0 as well, but JTE only for versions before 4.2.0.
- Vaadin Flow and React without rendering on the server share the weakness of a single-page application: the first answer holds no content, and nothing works without JavaScript. Google is said to index such pages, while other search engines may not. For React the weakness has a remedy, rendering on the server.
- Vaadin spares the API and the second language, and its views can be protected by annotations. In return the server keeps the user interface of every client in the HTTP session, and an action of the user needs an answer of the server.
- The argument of search engines is weak for this application, because the notes are behind sign-in and only the home page, sign-in and sign-up are public. Thymeleaf is chosen mainly because the first stage shows Spring MVC, and because React comes later for what the pages cannot do. A mixture, public pages with Thymeleaf and the screens behind sign-in with Vaadin, is possible, but would add a second way to build pages before React.

The popularity is an estimate from experience, not a measurement.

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

## The next step

Build the pages of the notes in the same way, the form of a note with markup of its own.
