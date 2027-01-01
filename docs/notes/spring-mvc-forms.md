# Forms in Spring MVC

A page with a form is served by a controller of Spring MVC and rendered by Thymeleaf. This note describes how the data of a request reaches the template, how a form object carries the typed values and the errors, how a message survives the redirect after a form is submitted, and what a form needs once Spring Security protects it. The decisions stay in the stage `README.md` files.

## The model of the view

A method of a `@Controller` that returns a `String` returns the name of a view rather than the body of the response. Spring Boot configures a `ThymeleafViewResolver` with the prefix `classpath:/templates/` and the suffix `.html`, so `"users/signup"` becomes `templates/users/signup.html`. A `@RestController`, which adds `@ResponseBody`, writes the returned string into the body instead.

The data for the template is the model of the view: a map from names to values that lives for one request. A controller adds to it through a `Model` parameter, and the template reads the values by name, such as `${message}`. A value may be any object, such as a string, a number, a list or an object of the application, whose property is read as `${user.username}` through its getter. `addAttribute(name, value)` replaces an earlier value of the same name, and `addAttribute(value)` derives the name from the type. A value is written inside an element as `[[${user.username}]]` or with the attribute `th:text`. Both escape HTML, so a text typed by a user cannot add a script to the page, while `[(...)]` and `th:utext` write it as it is and are not used for such a text. A text of the page itself is read with `#{signup.title}` from `messages.properties`, which Spring Boot loads without configuration; a value is inserted into it as `#{signup.success(${signedUpUsername})}`. This model is unrelated to the model of the domain, such as `User` and `Note`, so the documentation of the project names it the model of the view.

Objects of the current request, such as `Model`, `RedirectAttributes`, `HttpSession` or `Authentication`, are parameters of the method rather than fields of the controller: a controller is a singleton shared by every request, and Spring MVC resolves each parameter for the current request through a `HandlerMethodArgumentResolver`.

## The form object

A form object is a class of the interface that holds what the user typed into a form, as strings and even when they are wrong. The official guide "Handling Form Submission" on spring.io shows the standard shape: a class with a field, a getter and a setter for every input of the form.

A parameter `@ModelAttribute SignUpForm signUpForm` of a handler method is resolved by `ModelAttributeMethodProcessor`:

1. The name of the attribute is taken from the annotation or, without one, derived from the type with a lowercase first letter: `SignUpForm` becomes `signUpForm`. `SignUpController` gives the name explicitly, with the constant that `GET` uses too, so that renaming the class cannot break the page.
2. The object is taken from the model of the view or, when it is not there, created through its constructor.
3. A `WebDataBinder` copies every request parameter into the property of the same name through its setter, `username=Bob` into `username`, and converts the types; an error of the binding goes into the `BindingResult`.
4. The object and its `BindingResult` are put into the model of the view, so a template that is rendered in the answer to the same request reads them without code in the controller.

`@Valid` on the parameter makes the binder validate the form object with Jakarta Validation after the binding, when `spring-boot-starter-validation` is on the class path. Every broken constraint becomes an error of its field in the `BindingResult`, with the name of the annotation as its error code, such as `NotBlank`, and the `message` of the annotation as its default message; the message may be a key of `messages.properties` in braces, such as `{username.required}`, which Spring Boot looks up in its `MessageSource` before Hibernate Validator looks into `ValidationMessages.properties`, and the text may refer to an attribute of the constraint, such as `{max}`. `@Valid` only records the errors and does not stop the handler, so the handler checks `bindingResult.hasErrors()` first and renders the form again before it calls a service; without the check a rejected input would still reach the service, which would query the database for nothing and fail on saving, where Hibernate checks the same constraints of the entity and throws a `ConstraintViolationException` that no handler catches, and a missing parameter would pass `null` to the constructor of the entity; both end in an error page instead of the errors next to the form. The check concerns the form only: the entity shares its constraints, but Hibernate checks them before saving, as a guard of the data rather than as an answer to the user.

A `BindingResult` parameter must directly follow the form object; without it an error of the binding is not collected, and the request is answered with `400 Bad Request`. A controller adds an error of its own with `rejectValue(field, errorCode, errorArgs, defaultMessage)`. The error code is resolved through the `MessageSource`: Spring tries it with the names of the form object and the field added, and at last the code itself, so a code that equals a key of `messages.properties`, such as `signup.username.taken`, finds its text. The arguments replace `{0}` and the following placeholders of the text, and the default message is shown when no text is found; with `null` in its place a lost key ends in an error page.

The template selects the form object with `th:object="${signUpForm}"` and refers to its properties as `*{...}`. `th:field="*{username}"` writes the `id`, the `name` and the `value` of the input, and after a rejected submission the value is the one that was typed, taken from the `BindingResult`. `th:errors="*{username}"` shows the errors of the field, joined by line breaks, and removes its element when there are none, so it needs no `th:if`; `${#fields.hasErrors('username')}` tells whether there are any. `th:object` needs the form object in the model on the first `GET` too, so the handler of the empty page puts a new one into the model, as the guide does; without it the template fails with "Neither BindingResult nor plain target object".

An input with `th:field` keeps an explicit `id` as well, such as `<input id="username" th:field="*{username}">`. IntelliJ IDEA checks the source of the template rather than the rendered page, so without it the editor sees no target for `<label for="username">` and reports an invalid id reference and an input without a label. Thymeleaf leaves an `id` that is already present as it is, so the rendered page has one `id`.

A form object rather than an entity of the domain receives the request: it holds what was typed, even a wrong value, only for the answer to one request, while an entity is stored, and binding to an entity would set every property whose name a request sends, such as a key, which is known as mass assignment.

A form can also be checked by a class that implements `Validator` of Spring, which needs no Jakarta Validation. A method with `@InitBinder` and the name of the form in the model gives it to the binder, `dataBinder.setValidator(validator)`, and `@Valid` or `@Validated` on the parameter makes Spring MVC call it after the binding. This is the way of `PetValidator` in the Spring PetClinic, which the documentation of Spring describes in [Validation Using Spring's Validator Interface](https://docs.spring.io/spring-framework/reference/core/validation/validator.html), and the way of 01, where the rules stand in `core` in plain Java: `SignUpFormValidator` and `NoteFormValidator` name the fields with the constructors of their values, and `FieldValidator` reads the typed text with `errors.getFieldValue`, as `ValidationUtils` of Spring does, tries to create the value and rejects the field with the error of the constructor, one at a time.

## From the empty form to the submitted one

The handlers of `GET` and `POST` do not call each other and share no object. The browser connects them, and only text travels between them:

1. `GET /signup`: the handler creates an empty `SignUpForm` and puts it into the model of the view, because the template needs an object for `th:object`. The template turns it into HTML, and the object is no longer needed.
2. The user types `Bob` and submits the form, and the browser sends `username=Bob`.
3. `POST /signup`: Spring MVC creates another `SignUpForm`, fills it from the request and passes it to the handler. It also puts the object into the model of the view, so this handler needs no `addAttribute`.

## Names that must match

The controller, the form object and the template are connected by names that the compiler does not check, so a mistake shows only in the browser. When data gets lost without an error, these names are compared first.

| Mistake | Result |
|---|---|
| the name of a view without a template | `500` |
| a name in `th:object` that is not in the model | `500`, "Neither BindingResult nor plain target object" |
| a property in `th:field` that the form object does not have | `500` |
| an input whose `name` is not a property of the form object | the value is ignored, and the field of the form object stays `null` |
| a wrong name in `${...}`, such as `${signedUpUser}` with `th:if` | the element silently disappears |
| an unknown key in `#{...}` | the page shows the key, such as `??signup.titel_en??` |
| a path without a handler | `404` |
| a path without a handler for the HTTP method | `405` |

## Post/Redirect/Get

A method that handles a submitted form answers with a redirect, `redirect:/signup`, instead of rendering a page. The browser then loads the page with `GET`, so reloading it repeats the safe `GET` rather than submitting the form again. The redirect is a new request, and the model of the first one does not reach it. The pattern, described by Michael Jouravlev in "Redirect After Post" (2004), covers a successful submission only: a rejected form changes nothing, so it is rendered again in the answer to the `POST`, with the error and the typed values in the model of the view, and submitting it again does no harm.

`RedirectAttributes`, an extension of `Model`, holds what passes through the redirect. It is used only when the method returns `redirect:`, and it offers two ways:

| Method | Where the value goes | How long it lives |
|---|---|---|
| `addAttribute` | into the URL, as a query parameter or a URI template variable such as `{id}` | as long as the URL |
| `addFlashAttribute` | into a `FlashMap` in the `HttpSession` | until the next request |

A query parameter is read in a template as `${param.message[0]}`, because a parameter may have several values. It stays in the address, in bookmarks and in the history, it is shown again on every reload, and anyone can open the page with a text of their own in it, so it suits data that belongs in the address, such as an identifier, rather than a message about a result.

## Flash attributes

A flash attribute travels through the session:

1. `DispatcherServlet` creates an empty output `FlashMap` for the request that submits the form.
2. When the method returns `redirect:`, `RequestMappingHandlerAdapter` moves the flash attributes of `RedirectAttributes` into the output `FlashMap`.
3. `RedirectView` marks the `FlashMap` with the target path and saves it through the `FlashMapManager`; the default `SessionFlashMapManager` keeps it in the `HttpSession` for 180 seconds.
4. On the following `GET`, `DispatcherServlet` asks the `FlashMapManager` for the `FlashMap` that matches the request, removes it from the session and exposes it as the input `FlashMap`.
5. `RequestMappingHandlerAdapter` copies the input `FlashMap` into the model of the view, so the template reads `${message}` without code in the controller, and a reload no longer shows it.

IntelliJ IDEA infers the variables of a template from the controller methods that return its name, so it does not see a flash attribute and reports `Cannot resolve`. The template declares such a variable with a hint in a parser-level comment, which Thymeleaf removes from the page, and names its type in full: `<!--/*@thymesVar id="message" type="java.lang.String"*/-->`. The hint is a declaration rather than a check, so its type is kept equal to the type that the controller puts into the flash attribute.

The session is kept in the memory of one process, so a flash attribute is lost when the `GET` reaches another instance; Spring Session in 32 moves the session to Redis.

A servlet container that does not yet know whether the browser accepts cookies writes the session identifier into the address of the redirect, as `;jsessionid=…`. Spring Security prevents this by default (`enableSessionUrlRewriting` is `false`), because an identifier in the address leaks to logs and other sites.

## Forms and CSRF

Spring Security turns on protection against cross-site request forgery by default: a request that changes state, such as `POST`, must carry a token bound to the session, which another site cannot read, or it is rejected with `403 Forbidden`.

A form declares its target with `th:action="@{/signup}"` rather than a plain `action`. Spring Security registers a `CsrfRequestDataValueProcessor`, and Thymeleaf calls it while it processes `th:action`, so it adds the hidden field `_csrf` with the token to the form by itself; a plain `action` is left as it is, and the form is rejected. The link expression `@{...}` also adds the context path of the application.
