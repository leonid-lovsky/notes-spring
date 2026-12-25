# Request handling in Spring MVC

A controller contains no code that calls it: Spring MVC selects its method, supplies the arguments and interprets the result. This note follows one request through the application, explains how Spring MVC calls a controller, lists what a method may accept and return, and shows how to watch this in the log. Forms, their errors and redirects are described in [spring-mvc-forms.md](spring-mvc-forms.md).

## The path of a request

Each layer of the application has one task. The example is the sign-up of the user `Bob`:

| Layer | Task | Example |
|---|---|---|
| template | renders the page | `users/signup.html` |
| controller | accepts the request and chooses the answer | `SignUpController` |
| service | performs the action by the rules of the application, in a transaction | `SpringCreateUserService` |
| storage | reads and saves the data | `CreateUserStorage`, `ReadUserStorage` |
| model | describes the data and its rules | `User`, `Username` |

1. The browser opens `/signup`, and the controller answers with the empty form.
2. The user types `Bob` and submits the form; the browser sends `username=Bob` with `POST /signup`.
3. Spring MVC puts the name into a `SignUpForm` and checks it against the rules `Username.RULES`. If a rule is broken, the controller shows the form again with the error.
4. The controller passes the name to `CreateUserService`.
5. The service asks `ReadUserStorage` whether the name is taken, creates a `User` and saves it. If the name is taken, the service throws `UsernameTakenException`, and the controller shows the form again with the error.
6. The controller redirects the browser to `/signup`, which shows `Signed up as Bob`.

## How Spring MVC calls a controller

At startup Spring creates one object of each controller, passes the services to its constructor, and records which method handles which HTTP method and path. Every request then goes through `DispatcherServlet`:

1. `RequestMappingHandlerMapping` finds the method for the request: `POST /signup` belongs to `SignUpController.processCreationForm`.
2. For each parameter of the method, Spring MVC looks for a `HandlerMethodArgumentResolver` that supports it and takes the value from that resolver.
3. The method is called through reflection with the array of these values.
4. A `HandlerMethodReturnValueHandler` interprets the result, such as the name of a view.

Steps 2 and 3 amount to the following simplified code, which is why the methods of a controller may have any number of parameters:

```java
Object[] arguments = new Object[parameters.length];
for (int i = 0; i < parameters.length; i++) {
    HandlerMethodArgumentResolver resolver = findResolver(parameters[i]);
    arguments[i] = resolver.resolveArgument(parameters[i], request);
}
Object result = method.invoke(controller, arguments);
```

The compiler does not check that a parameter can be resolved, so a mistake appears only when a request arrives.

## What a method may accept

The order of the parameters is free, except that a `BindingResult` directly follows the object whose errors it holds. The most common parameters are:

| Parameter | Value |
|---|---|
| `Model` | the model of the view, the data for the template |
| `@ModelAttribute SignUpForm` | an object filled from the parameters of the request |
| `BindingResult` | the errors of the object before it |
| `RedirectAttributes` | the data that passes through a redirect |
| `@RequestParam` | a query parameter, a field of a form or an uploaded file |
| `@PathVariable` | a part of the path, such as `{uuid}` in `/notes/{uuid}` |
| `@RequestBody` | an object converted from the body, such as JSON |
| `@RequestHeader`, `@CookieValue` | a header or a cookie |
| `Principal` | the signed-in user |
| `Locale` | the language of the request |
| `HttpSession` | the session, created if there is none |
| `HttpServletRequest`, `HttpServletResponse` | the whole request or response |

A parameter that matches nothing else is treated as `@RequestParam` if its type is simple, such as `String`, `int` or `UUID`, and as `@ModelAttribute` otherwise. The full list is in the [reference documentation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/arguments.html).

## What a method may return

| Return value | Answer |
|---|---|
| `"users/signup"` | the template `users/signup.html` |
| `"redirect:/signup"` | a redirect: the browser opens another address |
| `"forward:/signup"` | another handler on the server answers, and the address in the browser stays |
| `ModelAndView` | a view together with its data |
| `View`, such as `RedirectView` | the view object itself instead of its name |
| `Model`, `Map` or `void` | the template whose name is derived from the path, unless a method returning `void` has written the response itself |
| `ResponseEntity` | the given status, headers and body |
| any object with `@ResponseBody` | the object itself, usually as JSON |
| `CompletableFuture`, `SseEmitter` | an answer sent later or in parts |

`@RestController` is `@Controller` with `@ResponseBody` for every method, so a string it returns is the body of the response rather than the name of a view. The full list is in the [reference documentation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/return-types.html).

## Pages and REST

A controller of pages is longer than a REST controller for the same action, because it also decides what the user sees: it shows the form again with the typed values and the errors, redirects after a success and passes a message through the redirect. A REST controller accepts and returns data, and Spring MVC answers an invalid body with `400` by itself. That work does not disappear, it moves to the client that shows the page.

## Error pages

When no handler answers a request or an exception leaves a controller, the servlet container dispatches the request to `/error`, the error page that Spring Boot registers, with the dispatch type `ERROR`, and `BasicErrorController` answers in the format the client accepts: a page for `text/html`, otherwise JSON with the fields `timestamp`, `status`, `error` and `path`. An error page therefore does not affect a REST API.

In Spring Boot 4.2.0 `BasicErrorController` lives in the module `spring-boot-webmvc` (`org.springframework.boot.webmvc.autoconfigure.error`), and `ErrorMvcAutoConfiguration` of the same module creates it unless the application declares an `ErrorController` of its own. It is an ordinary controller of Spring MVC, mapped to `${spring.web.error.path:${error.path:/error}}`, so `DispatcherServlet` calls it like any other:

- `errorHtml` answers a request that accepts `text/html` with a page, a `ModelAndView`;
- `error` answers any other request with JSON, a `ResponseEntity<Map<String, Object>>`;
- `DefaultErrorAttributes` collects the status, the exception and the path from the attributes that the servlet container puts into the request;
- `DefaultErrorViewResolver` looks for a template by the status: `error/404`, then `error/4xx` or `error/5xx`, then the general `error`, and the default Whitelabel page of Spring Boot serves when none is found;
- `ErrorPageCustomizer` of the same auto-configuration registers `/error` as the error page of the servlet container, which is why the container dispatches a failed request there.

The page can be chosen in several ways:

| Way | Fits when |
|---|---|
| the default page of Spring Boot | an English page without a design is enough |
| the template `error.html` | one page serves every error; the model of the view contains `status` |
| the templates `error/404.html` or `error/5xx.html` | some errors need a page of their own; they take precedence over `error.html` |
| `@ExceptionHandler` in a `@ControllerAdvice` | one exception needs an answer of its own |
| an own `ErrorController` | the whole handling of errors is replaced, which is rarely needed |

## The language of the texts

By default the language of a request comes from its `Accept-Language` header, through `AcceptHeaderLocaleResolver`. The pages of 01 replace it, as the Spring PetClinic does: `SessionLocaleResolver` keeps the language in the session, and `LocaleChangeInterceptor` changes it with the parameter `lang`. The texts of the application and the texts of the libraries follow it differently:

| Text | Source of the translation |
|---|---|
| the texts of the pages and the errors of the domain | `messages.properties` and its variants, such as `messages_ru.properties` |
| the messages of the application's constraints | `messages.properties` and its variants; `ValidationMessages.properties`, the file of Jakarta Validation, is read by Hibernate Validator past the settings of Spring |
| the default messages of the constraints, such as that of `@NotBlank` | Hibernate Validator, which contains a Russian translation |
| a value of a wrong type, such as letters in a number field | none: a technical English text, until `messages.properties` has the key `typeMismatch` |
| the field `error` of the JSON | none: the English name of the status; a client relies on `status` |

## Watching it in the log

The trace log of the web layer shows the steps above:

```
./gradlew bootRun --args='--logging.level.web=trace'
```

At startup it lists the methods of every controller with their paths. For the rejected username `-bob` it then shows, among other lines and shortened here:

```
POST "/signup", parameters={masked}, headers={masked} in DispatcherServlet 'dispatcherServlet'
Mapped to com.example.notes.web.thymeleaf.user.SignUpController#processCreationForm(SignUpForm, BindingResult, RedirectAttributes)
Arguments: [com.example.notes.web.thymeleaf.user.SignUpForm@12a9a468, org.springframework.validation.BeanPropertyBindingResult: 1 errors ...
Rendering view [org.thymeleaf.spring6.view.ThymeleafView@5b9c88a9]
Completed 200 OK, headers={masked}
```
