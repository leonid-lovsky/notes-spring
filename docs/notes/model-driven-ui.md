# User interface built from its model

This note describes the approach chosen for the user interface of the application: every page is built on the server from a model of the interface written in Java, which holds the whole content of the page. It records the principle, its limits, a prototype that has been tried, the alternatives with the reasons for which they were rejected, and the course of the reasoning, so that the work can be resumed without the discussion that led to it.

State on 12 December 2026: the approach is decided, the code is not in the project yet. The prototype covers the models of forms; the models of whole pages are a sketch that has not been tried. `01-monolith` holds an intermediate form, described in its `README.md`: every form of an account has a model, and the fragments `errors` and `field` of `fragments/accountForm.html` share the markup, but each page still lists its fields.

## The principle

```
domain and database → service → controller → model of the interface → renderer → HTML
```

- The model of the interface says what is shown; the renderer decides how it looks. The renderer is Thymeleaf now and may be any other that suits.
- The model of the interface contains nothing of HTML and nothing of the renderer. The test: if the renderer is replaced, nothing in Java changes but the configuration.
- The model of the interface does not follow the database: a form refers neither to an entity nor to a table. The form and the storage share only the rules of a value, such as `@Username`, so that a form cannot accept what may not be stored.
- Every page, existing and future, has its model, and the model holds all the content that the page shows: the title, the messages, the texts, the links, the data and the forms. The test: the model alone tells everything that the user will see, so the content can be checked without HTML.
- Every form is built from its model, even if the model has no fields.
- HTML is built on the server. The approach takes from code-driven interfaces the idea that the interface is described in code, not the way they work: the browser receives a finished page, which needs no JavaScript, is shown at once and is readable by search engines. Search engines matter little for the pages of an account and for private notes; the other advantages hold for every page.

The approach is known as model-driven UI or metadata-driven forms; the model of the interface is the Presentation Model of Martin Fowler, also called a view model.

## The model of a page

A text in the model is the key of a message with its arguments, not a finished string, so the language is still chosen by the browser when the page is rendered. A sketch that has not been tried:

```java
public record LoginPage(Text title, List<Message> messages, LoginForm form, Text submit) {

}
```

What the templates take past a model now:

| Page | In the model | Taken by the template itself |
|---|---|---|
| sign-in | the form and its errors | the title, the button and the messages about a sign-up and a sign-out, which the template chooses by the parameters of the address |
| sign-up, sign-out | the form and its errors | the title, the button |
| error | the status, put there by Spring Boot | the title |

The choice of a message belongs to the controller, and the finished choice to the model. What is not content stays with the renderer: the elements, the classes, the arrangement, the style sheet and the CSRF token.

A technical point to check first: the tutorial of Thymeleaf for Spring requires `th:object` of a form to name an attribute of the model directly, without navigation such as `${page.form}`, and Spring MVC keeps the `BindingResult` next to the attribute of the form. The form may therefore have to be an attribute of its own next to the page.

## From the model to the interface

The model of the interface stays in the middle, and what follows it may change:

```
                                       now:    → Thymeleaf on the server → HTML → browser
… → controller → model of the interface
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

The REST API of 12 follows the second way in the present plan, and its contract is fixed in 14. The two ways can live side by side, as an API of the data and another one of the screens. The choice is not made now; both stay open as long as the model of the interface is plain data without HTML, the renderer and the entities.

## A model for a client

The model of the interface is not one for all cases: it answers the question of a particular client. The paths divide after the service; everything before it, the rules, the permissions and the data, is common:

```
                              → controller of the pages   → model of a page          → HTML         → browser
domain and database → service → controller for a phone    → model of a screen        → JSON         → application
                              → listener of events        → model of a notification  → push, email  → device
```

A part of the server that serves one kind of client is known as Backend for Frontend.

- Models are divided by what a client needs, not by its device: two clients with the same content share a model. A page shows a whole note with its actions, a list on a phone the beginning of the text and the date, a notification one line and a link. A narrow and a wide screen get the same page, arranged by the style sheet, and the way of delivery alone needs no second model.
- A client is told apart by the address it calls, not by a guess from its `User-Agent`, which is easily forged and often changes.
- What is common is composed from parts, such as `Message` or the description of a field, while the models as a whole stay independent of one another.
- A model takes no decision of the application: it says what is shown to this client, while what is allowed, such as deleting a note, is decided by the service, and the model only carries the answer. Otherwise two clients would one day decide differently.
- A model is written in the stage that brings its interface, never in advance.

## Own and third-party clients

A representation, in the broad sense that REST gives the word, is the form in which data are given to the one who asks for them, a person or a program. One entity has many representations, and a model of the interface is one kind of them. How precise a representation is depends on who controls the client:

| Kind of client | Own | Third-party |
|---|---|---|
| page built on the server | model of the page | no such case: the application builds its pages itself |
| web application in the browser, mobile or desktop application | fitted to its screens | public model |
| service | fitted to its task: data or an event, without anything of a screen | public model |

- An own client may be given a finished answer to its question, because its needs are known and the two sides change together. The kind of the client matters here. The table shows what is possible, not what is required: own clients with the same needs share a model, and an own client starts with the public API and gets a model of its own only when a concrete shortcoming is seen, such as three requests for one screen.
- A third-party client gets the data of the domain, from which it builds what it needs: the whole text rather than its beginning, a date in a standard format rather than "yesterday", the code of an error and not only its text. Its kind does not matter, so there is one public model for all of them, and a new kind of client changes nothing in the application.
- The public model is general, but not looser: it is documented, its contract is fixed, and it grows only by addition. The less a client is controlled, the closer its model comes to this. An own mobile application lies in between, because old versions stay installed, and so do own services, which are not updated at the same moment.
- No representation exposes an entity of JPA, because a change of a table would break a client.
- An address meant for an own client is not protected by that: anyone can call it, so the service checks the permissions for every client, and the answer holds nothing superfluous.

The password of a user is in no representation, as explained in [passwords-and-apis.md](passwords-and-apis.md).

In the plan the public model is the REST API of 12 with its contract fixed in 14, and GraphQL in 63 lets a client choose the fields; between own services stand the events of 50 and 51, the contracts of 56 and gRPC in 64.

## The limits

- Every page has a model, but a common renderer serves only what repeats: forms now, the paging of 03, whose model `Page` Spring Data already provides, and lists once there are several alike. A part that exists once, such as the header or the page of a note, has its own template, which shows its model.
- The description says what a field is: its name and its kind, and later whether it is required. It never says how the field looks: no classes, no positions. Otherwise the description becomes a second HTML written in Java.
- The place of the parts on a page belongs to the template of the page. A universal description of any element, a block that contains a row that contains a button, is avoided; if the whole interface is ever to be written in code, a ready framework such as Vaadin is preferred to an imitation of it.
- A text whose look depends on its meaning, such as a message about a success or an error, gets a model of its own, such as `Message` with a type and the key of its text; this has not been tried. The price of the whole content in the model is a class for every page and a way through Java for constant texts.
- A form with a structure of its own, such as a sign-in in two steps, is written separately rather than served by conditions in the common fragment; it still has a model.

## The prototype

The prototype was tried on a copy of `01-monolith` with PostgreSQL: the three pages in English, the errors of the fields and of the form, the kept username, a taken username, the CSRF token, sign-up, sign-in and sign-out. MySQL, the pages in Russian and the warnings of the editor were not checked on it.

The description, in the package `controller`:

```java
package com.example.notes.controller;

import java.util.List;

public interface Form {

    List<FormField> fields();
}
```

```java
package com.example.notes.controller;

public enum FieldType {

    TEXT, PASSWORD
}
```

```java
package com.example.notes.controller;

public record FormField(String name, FieldType type) {

}
```

A form describes itself. `SignUpForm` and `LoginForm` implement `Form` in addition to their fields, getters and setters, and the order of the list is the order on the page:

```java
    @Override
    public List<FormField> fields() {
        FormField username = new FormField("username", FieldType.TEXT);
        FormField password = new FormField("password", FieldType.PASSWORD);
        return List.of(username, password);
    }
```

`LogoutForm` returns `List.of()`, which says that signing out needs no data; the class is then no longer empty, so the warning S2094 of SonarLint is expected to disappear.

The renderer, `templates/fragments/form.html`:

```html
<!DOCTYPE html>
<html th:lang="#{page.language}" xmlns:th="http://www.thymeleaf.org">
<head>
    <title>form</title>
</head>
<body>
<form th:fragment="form (page, model, style, messages)" method="post" th:class="${style}" th:action="@{/{page}(page=${page})}" th:object="${__${model}__}">
    <h2>[[#{${page + '.title'}}]]</h2>
    <th:block th:replace="${messages}" />
    <div class="alert alert-danger" role="alert" th:each="error : ${#lists.sort(#fields.allErrors())}">[[${error}]]</div>
    <p th:each="field : *{fields()}" th:with="label=#{${page + '.' + field.name}}">
        <label for="field" class="screenreader" th:for="${field.name}">[[${label}]]</label>
        <input id="field" th:type="${field.type.name() == 'PASSWORD'} ? 'password' : 'text'" th:id="${field.name}" th:field="*{__${field.name}__}" th:placeholder="${label}" required th:autofocus="${fieldStat.first}">
    </p>
    <button type="submit" class="primary">[[#{${page + '.submit'}}]]</button>
</form>
</body>
</html>
```

The content of `<body>` of `signup.html`, `logout.html` and `login.html`:

```html
<form th:replace="~{fragments/form :: form (page='signup', model='signUpForm', style='login-form', messages=~{})}"></form>
```

```html
<form th:replace="~{fragments/form :: form (page='logout', model='logoutForm', style='logout-form', messages=~{})}"></form>
```

```html
<form th:replace="~{fragments/form :: form (page='login', model='loginForm', style='login-form', messages=~{::messages})}">
    <th:block th:fragment="messages">
        <div class="alert alert-success" role="alert" th:if="${param.registered}">[[#{login.registered}]]</div>
        <div class="alert alert-success" role="alert" th:if="${param.logout}">[[#{login.logout}]]</div>
    </th:block>
</form>
```

What the prototype showed:

- The method is named `fields()` and not `getFields()`. With `getFields()` Spring treats the description as a property of the form, and a forged request with a parameter such as `fields[0].name` ended in an error page with `500`; with `fields()` such a parameter is ignored.
- The name of a field is written twice, as the field and in the description. If the two differ, `th:field` is expected to fail when the page is opened, so the mistake is seen at once.
- The keys of the texts are composed from the name of the page and of the field, such as `signup.username`, so the editor may report the texts as unused and does not see a mistyped key.
- Jakarta Validation defines no order of the errors, and the same input gave different orders, so the errors are sorted by their text.
- Every field is required and has the same look. An optional field and a `textarea` for the text of a note extend the description when they are needed.
- A value of a type other than a string needs care: a date was shown again in the format of the language, `1/2/00`, which an input of the type `date` does not accept.

## Where an error is shown

An error may arise in any layer. The layer reports it in its own language, the controller translates it into an error of the model, and the renderer shows it, so a page does not know the layer. The errors are divided by what the user can do:

| Kind | Where it lives | Example |
|---|---|---|
| error of a field | in the model, at the field | a taken username, a short password |
| error of the form | in the model, at the whole form | wrong credentials, a failure that asks to try later |
| request rejected before the form | outside the model, on the error page | `403` for an outdated CSRF token |

An unknown username and a wrong password are not told apart on the page, because the difference would help to find existing names. Inside the application the original `UsernameNotFoundException` stays the cause of the common `BadCredentialsException` (Spring Security 7.2.0). The protection is partial, because sign-up says that a name is taken.

## The alternatives

| Alternative | Why it was rejected |
|---|---|
| every page with its full markup, as in the reference of Spring Security | the pages of one user flow can drift apart unnoticed |
| a common fragment of the whole form with parameters for its title, content and button | each page still lists its fields, and the call is harder to read than the form |
| the fragments `errors` and `field`, as in the Spring PetClinic and in the login theme of Keycloak | in the project now as an intermediate state; the markup is shared, but the fields are still listed on the page instead of following from the model |
| Spring HATEOAS, whose `PropertyUtils` reads a class with its constraints and whose `@InputType` names the kind of a field | tried and works, but it is the wrong tool: it describes the actions of a REST API to a client program, and a whole library would serve one side function |
| annotations on the fields, such as `@Order`, read through reflection | more machinery than a method that returns a list |
| building the form from the JPA entity | the entity holds what is stored, such as a hash, rather than what is typed, and the interface would depend on the database |
| a common parent of `SignUpForm` and `LoginForm` | the fields have equal names but different meanings: one name is chosen, the other one named |
| a single-page application | the advantages of HTML built on the server would be lost; React comes in 44 as a stage of its own |
| Formaker, a dialect of Thymeleaf that expands a form from a bean | found by a search, not tried: its page offers no published package |

Spring MVC and Thymeleaf have no generator of a form from a class; they bind a form to its model. Django and Symfony have one, and Vaadin builds forms in its own framework.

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

## The next steps

1. Try the model of a whole page on a copy of `01-monolith`, sign-in first, because it has messages, a form and errors: `Text`, `Message`, `LoginPage`, and the place of the form that `th:object` requires.
2. Move the result into `01-monolith` in place of `fragments/accountForm.html`, on an explicit command of the user: the models of the pages of sign-in, sign-up, sign-out and the error. Check it on both DBMS, in both languages and in the editor.
3. Build the home page and the pages of the notes from their models from the first step, and extend the description of a form with what they need, such as a text of several lines that may be empty.
4. Decide how the model of the header with its sign-out button reaches every page from one place.
